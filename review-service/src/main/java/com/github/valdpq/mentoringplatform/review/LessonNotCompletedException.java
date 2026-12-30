package com.github.valdpq.mentoringplatform.review;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.CONFLICT)
public class LessonNotCompletedException extends RuntimeException {
    public LessonNotCompletedException(String message) {
        super(message);
    }
}
