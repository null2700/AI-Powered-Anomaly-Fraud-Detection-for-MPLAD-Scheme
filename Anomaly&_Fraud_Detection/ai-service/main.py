"""
main.py - FastAPI Microservice for MPLAD Anomaly Detection.

Run locally on port 8000:
    cd ai-service
    python -m uvicorn main:app --reload --port 8000
"""

from typing import List, Optional
from fastapi import FastAPI
from pydantic import BaseModel
from model import MpladAnomalyDetector

app = FastAPI(
    title="MPLAD Fraud & Anomaly AI Service",
    description="Lightweight Isolation Forest microservice called by Spring Boot",
    version="1.0.0"
)

# Load and train the Isolation Forest model once when the server starts
detector = MpladAnomalyDetector()


class WorkInput(BaseModel):
    work_id: Optional[int] = None
    bill_number: str
    allocated_amount: float
    actual_spend: float
    delay_days: int = 0
    vendor_work_count: int = 1


class PredictionOutput(BaseModel):
    work_id: Optional[int] = None
    bill_number: str
    is_anomaly: bool
    anomaly_score: float
    reason: str


@app.get("/health")
def health_check():
    mode = "Scikit-Learn IsolationForest" if detector.using_sklearn else "NumPy Statistical Fallback (install scikit-learn for IsolationForest)"
    return {"status": "UP", "model": mode}


@app.post("/predict", response_model=PredictionOutput)
def predict_single(item: WorkInput):
    result = detector.analyze_record(
        allocated_amount=item.allocated_amount,
        actual_spend=item.actual_spend,
        delay_days=item.delay_days,
        vendor_work_count=item.vendor_work_count
    )
    return PredictionOutput(
        work_id=item.work_id,
        bill_number=item.bill_number,
        is_anomaly=result["is_anomaly"],
        anomaly_score=result["anomaly_score"],
        reason=result["reason"]
    )


@app.post("/predict-batch", response_model=List[PredictionOutput])
def predict_batch(items: List[WorkInput]):
    results = []
    for item in items:
        result = detector.analyze_record(
            allocated_amount=item.allocated_amount,
            actual_spend=item.actual_spend,
            delay_days=item.delay_days,
            vendor_work_count=item.vendor_work_count
        )
        results.append(PredictionOutput(
            work_id=item.work_id,
            bill_number=item.bill_number,
            is_anomaly=result["is_anomaly"],
            anomaly_score=result["anomaly_score"],
            reason=result["reason"]
        ))
    return results
