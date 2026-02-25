package com.fitness.activityservice.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
@Service
@Slf4j
@RequiredArgsConstructor
public class UserValidationService {

    private final WebClient userServiceWebClient;

    public boolean validateUser(String userId) {

        log.info("Validating userId: {}", userId);

        try {
            Boolean response = userServiceWebClient.get()
                    .uri("/api/users/{userId}/validate", userId)
                    .retrieve()
                    .bodyToMono(Boolean.class)
                    .block();

            log.info("User validation response: {}", response);

            return Boolean.TRUE.equals(response);
        }
        catch (WebClientResponseException e) {
            log.error("User validation failed: status={}, body={}",
                    e.getStatusCode(), e.getResponseBodyAsString());

            if (e.getStatusCode() == HttpStatus.NOT_FOUND) {
                throw new RuntimeException("User not found");
            }
            throw new RuntimeException("User validation service error");
        }
        catch (Exception e) {
            log.error("User validation failed due to network/error", e);
            throw new RuntimeException("User validation failed");
        }
    }
}
