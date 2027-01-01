package com.github.valdpq.mentoringplatform.review;

import com.github.valdpq.mentoringplatform.common.security.TokenUser;
import com.github.valdpq.mentoringplatform.outbox.OutboxEvent;
import com.github.valdpq.mentoringplatform.outbox.OutboxRepository;
import com.github.valdpq.mentoringplatform.review.dto.CreateReviewRequest;
import com.github.valdpq.mentoringplatform.review.dto.ReviewResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import tools.jackson.databind.json.JsonMapper;

import java.util.Map;


@Service
@RequiredArgsConstructor
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final ServiceClients serviceClients;
    private final OutboxRepository outboxRepository;
    private final JsonMapper jsonMapper;

    @Transactional
    public ReviewResponse createReview(Long lessonId, CreateReviewRequest request) {

        ServiceClients.LessonInfo lesson = serviceClients.lesson(lessonId);

        if (!lesson.studentId().equals(TokenUser.current().profileId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Not your lesson");
        }
        if (!lesson.status().equals("COMPLETED")) {
            throw new LessonNotCompletedException("Lesson should be completed");
        }
        if (reviewRepository.existsByLessonId(lessonId)) {
            throw new ReviewAlreadyExistsException("Review for lesson " + lessonId + " already exists");
        }

        Review review = Review.builder()
                .lessonId(lessonId)
                .mentorId(lesson.mentorId())
                .studentName(lesson.studentName())
                .comment(request.comment())
                .rating(request.rating())
                .build();

        reviewRepository.save(review);
        outboxRepository.save(new OutboxEvent("review-created", lesson.mentorId().toString(),
                jsonMapper.writeValueAsString(Map.of(
                        "reviewId", review.getId(),
                        "mentorId", lesson.mentorId(),
                        "rating", request.rating()))));

        return ReviewResponse.fromEntity(review);
    }

    public Page<ReviewResponse> getMentorReviews(Long mentorId, Pageable pageable) {
        return reviewRepository.findAllByMentorIdAndStatus(mentorId, "PUBLISHED", pageable)
                .map(ReviewResponse::fromEntity);
    }
}
