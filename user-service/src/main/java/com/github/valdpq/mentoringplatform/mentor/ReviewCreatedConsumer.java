package com.github.valdpq.mentoringplatform.mentor;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Map;
import java.util.concurrent.TimeUnit;

@Component
@RequiredArgsConstructor
public class ReviewCreatedConsumer {
    private final MentorRepository mentors;
    private final ProcessedReviewRepository processed;
    private final KafkaTemplate<String, String> kafka;
    private final JsonMapper jsonMapper;

    record ReviewCreated(Long reviewId, Long mentorId, int rating) {
    }

    @KafkaListener(topics = "review-created", groupId = "user-service")
    @Transactional
    public void handle(String json) throws Exception {
        ReviewCreated event = jsonMapper.readValue(json, ReviewCreated.class);

        boolean accepted = processed.existsById(event.reviewId()) || apply(event);

        kafka.send("rating-result", event.mentorId().toString(), jsonMapper.writeValueAsString(
                        Map.of("reviewId", event.reviewId(),
                                "accepted", accepted)))
                .get(5, TimeUnit.SECONDS);
    }

    private boolean apply(ReviewCreated event) {
        Mentor mentor = mentors.findByIdForUpdate(event.mentorId()).orElse(null);
        if (mentor == null) {
            return false;
        }

        int count = mentor.getReviewsCount() + 1;
        BigDecimal sum = mentor.getAvgRating()
                .multiply(BigDecimal.valueOf(mentor.getReviewsCount()))
                .add(BigDecimal.valueOf(event.rating()));
        mentor.setReviewsCount(count);
        mentor.setAvgRating(sum.divide(BigDecimal.valueOf(count), 2, RoundingMode.HALF_UP));

        processed.save(new ProcessedReview(event.reviewId()));
        return true;
    }
}
