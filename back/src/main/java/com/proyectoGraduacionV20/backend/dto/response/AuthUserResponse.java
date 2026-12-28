package com.proyectoGraduacionV20.backend.dto.response;

import java.util.Set;

public record AuthUserResponse(
        Long id,
        String username,
        String name,
        String surname,
        String email,
        Set<String> roles
) {}