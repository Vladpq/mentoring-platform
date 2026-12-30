package com.github.valdpq.mentoringplatform.review;

import com.github.valdpq.mentoringplatform.review.dto.CreateReviewRequest;
import com.github.valdpq.mentoringplatform.review.dto.ReviewResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
public class ReviewController {

    private final ReviewService reviewService;

    @PostMapping("/api/lessons/{lessonId}/review")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<ReviewResponse> create(@PathVariable Long lessonId,
                                                 @Valid @RequestBody CreateReviewRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(reviewService.createReview(lessonId, request));
    }

    @GetMapping("/api/mentors/{mentorId}/reviews")
    public Page<ReviewResponse> list(@PathVariable Long mentorId, Pageable pageable) {
        return reviewService.getMentorReviews(mentorId, pageable);
    }
}
