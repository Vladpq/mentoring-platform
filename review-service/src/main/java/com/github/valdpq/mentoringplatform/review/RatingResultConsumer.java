package com.github.valdpq.mentoringplatform.review;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

@Component
@RequiredArgsConstructor
public class RatingResultConsumer {
    private final ReviewRepository reviewRepository;
    private final JsonMapper jsonMapper;

    record RatingResult(Long reviewId, boolean accepted) {
    }

    @KafkaListener(topics = "rating-result", groupId = "review-service")
    @Transactional
    public void handle(String json) {
        RatingResult result = jsonMapper.readValue(json, RatingResult.class);
        reviewRepository.findById(result.reviewId()).ifPresent(review ->
                review.setStatus(result.accepted() ? "PUBLISHED" : "REJECTED"));
    }
}
