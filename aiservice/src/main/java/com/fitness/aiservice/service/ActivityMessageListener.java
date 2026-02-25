package com.fitness.aiservice.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fitness.aiservice.model.Activity;
import com.fitness.aiservice.model.Recommendation;
import com.fitness.aiservice.repository.RecommendationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@RequiredArgsConstructor
public class ActivityMessageListener {

    private final ObjectMapper objectMapper;
    private final ActivityAIService aiService;
    private final RecommendationRepository recommendationRepository;

    @RabbitListener(queues = "activity.queue")
    public void processActivity(String payload) {
        try {
            Activity activity = objectMapper.readValue(payload, Activity.class);

            log.info("Received activity for processing: {}", activity.getId());

            Recommendation recommendation = aiService.generateRecommendation(activity);

            log.info("Generated Recommendation: {}", recommendation);

            Recommendation saved = recommendationRepository.save(recommendation);

            if (saved != null) {
                log.info("SUCCESS: Saved recommendation with ID: {}", saved.getActivityId());
            }
        } catch (Exception e) {
            log.error("Failed to process activity message", e);
        }
    }
}
