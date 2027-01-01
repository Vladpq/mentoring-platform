package com.github.valdpq.mentoringplatform.mentor;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ProcessedReviewRepository extends JpaRepository<ProcessedReview, Long> {
}
