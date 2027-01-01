package com.github.valdpq.mentoringplatform.lesson;

import com.github.valdpq.mentoringplatform.common.security.TokenUser;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.server.ResponseStatusException;

@Component
public class UserClient {

    public record ProfileDto(Long id, String fullName) {}

    private final RestClient client;

    public UserClient(@Value("${user-service.url}") String url) {
        this.client = RestClient.create(url);
    }

    public ProfileDto mentor(Long id) {
        return get("/internal/mentors/{id}", id);
    }

    public ProfileDto student(Long id) {
        return get("/internal/students/{id}", id);
    }

    private ProfileDto get(String path, Long id) {
        return client.get().uri(path, id)
                .header("Authorization", "Bearer " + TokenUser.current().token())
                .header("X-Correlation-Id", MDC.get("cid"))
                .retrieve()
                .onStatus(status -> status.value() == 404, (req, res) -> {
                    throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Profile not found");
                })
                .body(ProfileDto.class);
    }
}
