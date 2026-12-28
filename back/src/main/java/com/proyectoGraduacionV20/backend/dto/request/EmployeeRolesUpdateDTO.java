package com.proyectoGraduacionV20.backend.dto.request;

import com.proyectoGraduacionV20.backend.enums.Role;
import lombok.*;

import java.util.HashSet;
import java.util.Set;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EmployeeRolesUpdateDTO {
    @Builder.Default
    private Set<Role> roles = new HashSet<>();
}