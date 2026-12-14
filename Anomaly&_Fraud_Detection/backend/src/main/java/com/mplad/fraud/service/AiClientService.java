package com.mplad.fraud.service;

import com.mplad.fraud.dto.AiPredictionResponseDto;
import com.mplad.fraud.dto.AiWorkRequestDto;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Connects Spring Boot to the Python FastAPI Isolation Forest microservice.
 */
@Service
public class AiClientService {

    private final RestTemplate restTemplate;

    @Value("${app.ai-service.url}")
    private String aiServiceUrl;

    public AiClientService(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    /**
     * Checks if the Python AI service is reachable.
     */
    public boolean isAiServiceUp() {
        try {
            ResponseEntity<String> response = restTemplate.getForEntity(aiServiceUrl + "/health", String.class);
            return response.getStatusCode().is2xxSuccessful();
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Sends a list of MPLAD works to FastAPI /predict-batch and receives anomaly scores.
     * Returns an empty list if the Python service is offline so the Java app keeps working.
     */
    public List<AiPredictionResponseDto> predictBatch(List<AiWorkRequestDto> requests) {
        if (requests == null || requests.isEmpty()) {
            return Collections.emptyList();
        }
        try {
            AiPredictionResponseDto[] response = restTemplate.postForObject(
                    aiServiceUrl + "/predict-batch",
                    requests,
                    AiPredictionResponseDto[].class
            );
            return response != null ? Arrays.asList(response) : Collections.emptyList();
        } catch (Exception e) {
            System.out.println("Warning: Python AI service not reachable at " + aiServiceUrl + " (" + e.getMessage() + ")");
            return Collections.emptyList();
        }
    }
}
