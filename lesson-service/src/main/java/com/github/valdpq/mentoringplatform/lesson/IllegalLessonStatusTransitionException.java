package com.github.valdpq.mentoringplatform.lesson;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.CONFLICT)
public class IllegalLessonStatusTransitionException extends RuntimeException {
    public IllegalLessonStatusTransitionException(String message) {
        super(message);
    }
}
