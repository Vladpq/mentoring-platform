package com.github.valdpq.mentoringplatform.mentor;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "processed_reviews")
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class ProcessedReview {

    @Id
    private Long reviewId;
}
