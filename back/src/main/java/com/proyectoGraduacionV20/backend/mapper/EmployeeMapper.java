package com.proyectoGraduacionV20.backend.mapper;

import com.proyectoGraduacionV20.backend.dto.request.EmployeeCreateRequestDTO;
import com.proyectoGraduacionV20.backend.dto.response.EmployeeResponseDTO;
import com.proyectoGraduacionV20.backend.enums.Role;
import com.proyectoGraduacionV20.backend.model.EmployeeEntity;
import com.proyectoGraduacionV20.backend.model.RoleEntity;
import com.proyectoGraduacionV20.backend.model.UserEntity;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Component
public class EmployeeMapper {

    public EmployeeEntity toEntity(
            EmployeeCreateRequestDTO dto,
            UserEntity userEntity,
            Set<RoleEntity> roles
    ) {
        if (dto == null) {
            return null;
        }
        return EmployeeEntity.builder()
                .emergencyPhoneNumber(dto.getEmergencyPhoneNumber())
                .employeeNumber(dto.getEmployeeNumber())
                .hireDate(dto.getHireDate())
                .shift(dto.getShift())
                .salary(dto.getSalary())
                .active(true)
                .userEntity(userEntity)
                .roles(roles)
                .build();
    }

    public EmployeeResponseDTO toResponseDto(EmployeeEntity entity) {
        if (entity == null) {
            return null;
        }
        Set<Role> roleEnums = entity.getRoles() == null
                ? Set.of()
                : entity.getRoles().stream()
                .map(RoleEntity::getRole)
                .collect(Collectors.toSet());

        Long userId = entity.getUserEntity() != null ? entity.getUserEntity().getId() : null;
        String username = entity.getUserEntity() != null ? entity.getUserEntity().getUsername() : null;

        return EmployeeResponseDTO.builder()
                .id(entity.getId())
                .userId(userId)
                .username(username)
                .emergencyPhoneNumber(entity.getEmergencyPhoneNumber())
                .employeeNumber(entity.getEmployeeNumber())
                .hireDate(entity.getHireDate())
                .shift(entity.getShift())
                .salary(entity.getSalary())
                .active(entity.isActive())
                .roles(roleEnums)
                .build();
    }

    public List<EmployeeResponseDTO> toResponseDtoList(List<EmployeeEntity> entities) {
        if (entities == null) {
            return List.of();
        }
        return entities.stream()
                .map(this::toResponseDto)
                .toList();
    }
}