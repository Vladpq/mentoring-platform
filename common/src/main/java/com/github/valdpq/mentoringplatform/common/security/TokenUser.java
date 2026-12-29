package com.github.valdpq.mentoringplatform.common.security;

public record TokenUser(Long userId, Long profileId, String role, String token) {

    public static TokenUser current() {
        return (TokenUser) org.springframework.security.core.context.SecurityContextHolder
                .getContext().getAuthentication().getPrincipal();
    }
}
