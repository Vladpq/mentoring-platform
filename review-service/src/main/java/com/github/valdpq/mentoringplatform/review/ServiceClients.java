package com.github.valdpq.mentoringplatform.review;

import com.github.valdpq.mentoringplatform.common.security.TokenUser;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;

@Component
public class ServiceClients {

    public record LessonInfo(Long id, Long mentorId, Long studentId, String studentName, String status) {

    }

    private final RestClient lessons;
    private final RestClient users;

    public ServiceClients(@Value("${lesson-service.url}") String lessonUrl,
                          @Value("${user-service.url}") String userUrl) {
        this.lessons = RestClient.create(lessonUrl);
        this.users = RestClient.create(userUrl);
    }

    public LessonInfo lesson(Long id) {
        return lessons.get().uri("/internal/lessons/{id}", id)
                .header("Authorization", "Bearer " + TokenUser.current().token())
                .retrieve()
                .onStatus(status -> status.value() == 404, (req, res) -> {
                    throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Lesson not found");
                })
                .body(LessonInfo.class);
    }

    public void addRating(Long mentorId, int rating) {
        users.post().uri("/internal/mentors/{id}/rating", mentorId)
                .header("Authorization", "Bearer " + TokenUser.current().token())
                .body(Map.of("rating", rating))
                .retrieve()
                .toBodilessEntity();
    }
}
