package com.github.valdpq.mentoringplatform.auth;

import lombok.Getter;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import java.util.List;

@Getter
public class AppUserDetails extends org.springframework.security.core.userdetails.User {

    private final Long userId;
    private final Long profileId;

    public AppUserDetails(com.github.valdpq.mentoringplatform.user.User user, Long profileId) {
        super(user.getEmail(), user.getPassword(),
                List.of(new SimpleGrantedAuthority("ROLE_" + user.getRole())));
        this.userId = user.getId();
        this.profileId = profileId;
    }
}
