package com.github.valdpq.mentoringplatform.lesson;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.FORBIDDEN)
public class InvalidSessionOwnerException extends RuntimeException {
    public InvalidSessionOwnerException(String message) {
        super(message);
    }
}
