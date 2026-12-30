package com.github.valdpq.mentoringplatform.review;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;

@Repository
public interface ReviewRepository extends JpaRepository<Review, Long> {
    boolean existsByLessonId(Long lessonId);
    Page<Review> findAllByMentorId(Long mentorId, Pageable pageable);
}
