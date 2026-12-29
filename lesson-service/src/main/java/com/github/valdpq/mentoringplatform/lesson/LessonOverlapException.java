package com.github.valdpq.mentoringplatform.lesson;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.CONFLICT)
public class LessonOverlapException extends RuntimeException {
    public LessonOverlapException(String message) {
        super(message);
    }
}
