CREATE TABLE reviews
(
    id           BIGSERIAL PRIMARY KEY,
    lesson_id    BIGINT       NOT NULL,
    mentor_id    BIGINT       NOT NULL,
    student_name VARCHAR(255) NOT NULL,
    comment      TEXT,
    rating       INT          NOT NULL,
    created_at   TIMESTAMP    NOT NULL DEFAULT now(),

    CONSTRAINT uq_reviews_lesson_id UNIQUE (lesson_id),
    CONSTRAINT chk_reviews_rating CHECK (rating BETWEEN 1 AND 5)
);