package com.proyectoGraduacionV20.backend.service;

import com.proyectoGraduacionV20.backend.dto.request.UserCreateRequestDTO;
import com.proyectoGraduacionV20.backend.dto.request.UserPasswordChangeRequestDTO;
import com.proyectoGraduacionV20.backend.dto.request.UserUpdateRequestDTO;
import com.proyectoGraduacionV20.backend.dto.response.UserResponseDTO;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface UserService {

    List<UserResponseDTO> findAll();

    UserResponseDTO findById(Long id);

    UserResponseDTO findByUsername(String username);

    UserResponseDTO create(UserCreateRequestDTO request);

    void disable(Long id);

    UserResponseDTO updateProfile(Long id, UserUpdateRequestDTO request);

    void changePassword(Long id, UserPasswordChangeRequestDTO request);

    void updateProfilePicture(Long id, MultipartFile file);

    byte[] getProfilePicture(Long id);
}