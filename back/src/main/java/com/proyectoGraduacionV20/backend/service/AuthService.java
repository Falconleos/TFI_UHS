package com.proyectoGraduacionV20.backend.service;

import com.proyectoGraduacionV20.backend.dto.request.LoginRequest;
import com.proyectoGraduacionV20.backend.dto.request.UserCreateRequestDTO;
import com.proyectoGraduacionV20.backend.dto.response.AuthUserResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public interface AuthService {

    AuthUserResponse register(UserCreateRequestDTO request, HttpServletResponse response);

    AuthUserResponse login(LoginRequest request, HttpServletResponse response);

    AuthUserResponse refresh(HttpServletRequest request, HttpServletResponse response);

    void logout(HttpServletRequest request, HttpServletResponse response);

    AuthUserResponse me(String username);
}