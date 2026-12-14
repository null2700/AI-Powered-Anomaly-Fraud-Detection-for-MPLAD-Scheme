"""
model.py - Simple Isolation Forest Anomaly Detector for MPLAD Works.

How it works (easy explanation):
1. Each MPLAD work is converted into 3 simple numbers (features):
   - cost_ratio        = actual_spend / allocated_amount (e.g., 1.0 is normal, 1.8 is a cost spike)
   - delay_days        = how many days past expected_end_date (0 is on time, 120 is heavily delayed)
   - vendor_work_count = how many projects the same vendor holds (high concentration can look suspicious)
2. Scikit-Learn's IsolationForest learns what "normal" MPLAD records look like.
3. For any new project record, it predicts whether the record is normal (1) or an anomaly (-1),
   and gives a clear, human-readable reason so auditors know why it was flagged.
"""

import numpy as np

try:
    from sklearn.ensemble import IsolationForest
    SKLEARN_AVAILABLE = True
except ImportError:
    SKLEARN_AVAILABLE = False


class MpladAnomalyDetector:
    def __init__(self):
        self.using_sklearn = SKLEARN_AVAILABLE
        if self.using_sklearn:
            # contamination=0.10 tells IsolationForest roughly 10% of training examples are outliers.
            self.model = IsolationForest(
                n_estimators=100,
                contamination=0.10,
                random_state=42
            )
            self._train_baseline_model()
        else:
            self.model = None
            print("Note: scikit-learn is not installed; using NumPy statistical fallback scoring.")

    def _train_baseline_model(self):
        """
        Train the model on clean synthetic baseline MPLAD projects so it works
        immediately on local startup without needing external dataset files.
        """
        rng = np.random.default_rng(42)

        # 200 normal MPLAD projects
        normal_cost_ratio = rng.normal(loc=0.98, scale=0.07, size=200).clip(0.5, 1.15)
        normal_delay_days = rng.integers(low=0, high=22, size=200)
        normal_vendor_count = rng.integers(low=1, high=4, size=200)

        normal_data = np.column_stack([
            normal_cost_ratio,
            normal_delay_days,
            normal_vendor_count
        ])

        # 20 anomalous MPLAD projects (cost spikes, delays, vendor clustering)
        anomaly_data = np.array([
            [1.65, 10, 2],
            [1.90, 95, 4],
            [2.20, 150, 6],
            [1.45, 120, 5],
            [1.80, 30, 8],
            [0.95, 180, 3],
            [1.55, 85, 7],
            [2.40, 60, 2],
            [1.10, 210, 6],
            [1.70, 110, 9],
            [1.50, 15, 7],
            [2.05, 45, 3],
            [1.38, 130, 4],
            [0.40, 160, 8],
            [1.75, 75, 5],
            [2.50, 200, 10],
            [1.60, 90, 3],
            [1.05, 140, 8],
            [1.85, 50, 6],
            [1.95, 125, 7],
        ])

        training_data = np.vstack([normal_data, anomaly_data])
        self.model.fit(training_data)

    def analyze_record(self, allocated_amount: float, actual_spend: float,
                       delay_days: int, vendor_work_count: int) -> dict:
        """
        Evaluate a single MPLAD work record and return:
        - is_anomaly (bool)
        - anomaly_score (float between 0.0 and 1.0, higher = more suspicious)
        - reason (str)
        """
        safe_allocated = allocated_amount if allocated_amount > 0 else 1.0
        cost_ratio = actual_spend / safe_allocated
        safe_delay = max(0, delay_days)
        safe_vendor_count = max(1, vendor_work_count)

        if self.using_sklearn:
            features = np.array([[cost_ratio, safe_delay, safe_vendor_count]])
            prediction = int(self.model.predict(features)[0])
            raw_decision = float(self.model.decision_function(features)[0])
            anomaly_score = round(min(1.0, max(0.0, 0.5 - raw_decision)), 3)
            model_flagged = (prediction == -1)
        else:
            # Simple normalized distance score if scikit-learn is not yet installed
            cost_risk = max(0.0, (cost_ratio - 1.05) * 1.2)
            delay_risk = min(1.0, safe_delay / 120.0) * 0.45
            vendor_risk = max(0.0, (safe_vendor_count - 3) * 0.12)
            anomaly_score = round(min(1.0, max(0.05, cost_risk + delay_risk + vendor_risk)), 3)
            model_flagged = anomaly_score >= 0.50

        reasons = []
        if cost_ratio > 1.25:
            reasons.append(f"Unusual cost spike ({cost_ratio:.2f}x of allocated budget)")
        if safe_delay > 45:
            reasons.append(f"Delayed milestone ({safe_delay} days overdue)")
        if safe_vendor_count >= 5:
            reasons.append(f"Suspicious vendor concentration ({safe_vendor_count} works assigned)")

        is_anomaly = model_flagged or (len(reasons) > 0)

        if not reasons and is_anomaly:
            reasons.append("Multivariate outlier detected by Isolation Forest")
        elif not reasons:
            reasons.append("Normal financial & timeline pattern")

        return {
            "is_anomaly": is_anomaly,
            "anomaly_score": anomaly_score,
            "reason": "; ".join(reasons)
        }
