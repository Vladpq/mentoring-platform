package com.github.valdpq.mentoringplatform.lesson;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;

@Repository
public interface LessonRepository extends JpaRepository<Lesson, Long> {

    Page<Lesson> findAllByMentorId(Long mentorId, Pageable pageable);

    Page<Lesson> findAllByStudentId(Long studentId, Pageable pageable);

    boolean existsByMentorIdAndStatusAndStartTimeLessThanAndEndTimeGreaterThan(
            Long mentorId, LessonStatus status, LocalDateTime end, LocalDateTime start);

    @Modifying
    @Query("UPDATE Lesson l SET l.reviewReminderSent = true WHERE l.id = :lessonId")
    void markReviewReminderSent(@Param("lessonId") Long lessonId);
}
