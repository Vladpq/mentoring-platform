package com.github.valdpq.mentoringplatform.review;

import com.github.valdpq.mentoringplatform.common.security.TokenUser;
import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerConfig;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.server.ResponseStatusException;

import java.time.Duration;

@Component
public class ServiceClients {

    public record LessonInfo(Long id, Long mentorId, Long studentId, String studentName, String status) {
    }

    private final RestClient lessons;

    private final CircuitBreaker breaker = CircuitBreaker.of("lessonService",
            CircuitBreakerConfig.custom()
                    .slidingWindowSize(20)
                    .minimumNumberOfCalls(5)
                    .failureRateThreshold(50)
                    .waitDurationInOpenState(Duration.ofSeconds(10))
                    .ignoreExceptions(ResponseStatusException.class, HttpClientErrorException.class)
                    .build());

    public ServiceClients(@Value("${lesson-service.url}") String lessonUrl) {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(Duration.ofSeconds(1));
        factory.setReadTimeout(Duration.ofSeconds(2));
        this.lessons = RestClient.builder().baseUrl(lessonUrl).requestFactory(factory).build();
    }

    public LessonInfo lesson(Long id) {
        try {
            return breaker.executeSupplier(() -> callLesson(id));
        } catch (CallNotPermittedException | ResourceAccessException | HttpServerErrorException e) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Lesson service unavailable");
        }
    }

    private LessonInfo callLesson(Long id) {
        return lessons.get().uri("/internal/lessons/{id}", id)
                .header("Authorization", "Bearer " + TokenUser.current().token())
                .header("X-Correlation-Id", MDC.get("cid"))
                .retrieve()
                .onStatus(status -> status.value() == 404, (req, res) -> {
                    throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Lesson not found");
                })
                .body(LessonInfo.class);
    }
}
