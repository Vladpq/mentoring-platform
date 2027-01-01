package com.github.valdpq.mentoringplatform.review;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "reviews")
public class Review {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "lesson_id", nullable = false)
    private Long lessonId;

    @Column(name = "mentor_id")
    private Long mentorId;

    @Column(name = "student_name", nullable = false)
    private String studentName;

    private String comment;

    @Column(nullable = false)
    private Integer rating;

    @Column(name = "created_at", nullable = false, insertable = false, updatable = false)
    private LocalDateTime createdAt;

    @Builder.Default
    private String status = "PENDING";
}
