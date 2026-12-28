package com.proyectoGraduacionV20.backend.mapper;

import com.proyectoGraduacionV20.backend.dto.request.UserCreateRequestDTO;
import com.proyectoGraduacionV20.backend.dto.response.UserResponseDTO;
import com.proyectoGraduacionV20.backend.enums.Role;
import com.proyectoGraduacionV20.backend.model.RoleEntity;
import com.proyectoGraduacionV20.backend.model.UserEntity;
import org.springframework.stereotype.Component;

import java.util.Set;
import java.util.stream.Collectors;

@Component
public class UserMapper {

    public UserEntity toEntity(UserCreateRequestDTO dto, String encodedPassword, Set<RoleEntity> initialRoles) {
        return UserEntity.builder()
                .username(dto.getUsername())
                .password(encodedPassword)
                .name(dto.getName())
                .surname(dto.getSurname())
                .dni(dto.getDni())
                .gender(dto.getGender())
                .email(dto.getEmail())
                .phoneNumber(dto.getPhoneNumber())
                .address(dto.getAddress())
                .birthDay(dto.getBirthDay())
                .roles(initialRoles)
                .build();
    }

    public UserResponseDTO toResponseDTO(UserEntity entity) {
        Set<Role> roleEnums = entity.getRoles() == null
                ? Set.of()
                : entity.getRoles().stream()
                .map(RoleEntity::getRole)
                .collect(Collectors.toSet());

        return UserResponseDTO.builder()
                .id(entity.getId())
                .username(entity.getUsername())
                .name(entity.getName())
                .surname(entity.getSurname())
                .dni(entity.getDni())
                .gender(entity.getGender())
                .email(entity.getEmail())
                .phoneNumber(entity.getPhoneNumber())
                .address(entity.getAddress())
                .birthDay(entity.getBirthDay())
                .createAt(entity.getCreateAt())
                .enabled(entity.getEnabled())
                .roles(roleEnums)
                .build();
    }
}