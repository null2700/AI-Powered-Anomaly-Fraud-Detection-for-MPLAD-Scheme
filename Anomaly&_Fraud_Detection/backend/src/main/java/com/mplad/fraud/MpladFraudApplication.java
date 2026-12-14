package com.mplad.fraud;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.web.client.RestTemplate;

/**
 * Main entry point for the MPLAD Anomaly & Fraud Detection Spring Boot backend.
 * @EnableScheduling turns on automatic periodic audit runs (@Scheduled methods).
 */
@SpringBootApplication
@EnableScheduling
public class MpladFraudApplication {

    public static void main(String[] args) {
        SpringApplication.run(MpladFraudApplication.class, args);
    }

    /**
     * RestTemplate is Spring's simple HTTP client used to call
     * the Python FastAPI AI service running on http://localhost:8000.
     */
    @Bean
    public RestTemplate restTemplate() {
        return new RestTemplate();
    }
}
