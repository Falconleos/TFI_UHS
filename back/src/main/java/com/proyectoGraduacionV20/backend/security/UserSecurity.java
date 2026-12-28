package com.proyectoGraduacionV20.backend.security;

import com.proyectoGraduacionV20.backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

@Component("userSecurity")
@RequiredArgsConstructor
public class UserSecurity {

    private final UserRepository userRepository;

    public boolean isOwner(Long userId, Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated() || userId == null) {
            return false;
        }
        return userRepository.findById(userId)
                .map(user -> user.getUsername().equals(authentication.getName()))
                .orElse(false);
    }
}