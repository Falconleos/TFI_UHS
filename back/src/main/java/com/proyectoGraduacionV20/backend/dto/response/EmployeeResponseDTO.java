package com.proyectoGraduacionV20.backend.dto.response;

import com.proyectoGraduacionV20.backend.enums.Role;
import com.proyectoGraduacionV20.backend.enums.Shift;
import lombok.*;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EmployeeResponseDTO {
    private Long id;
    private Long userId;
    private String username;
    private String emergencyPhoneNumber;
    private String employeeNumber;
    private LocalDate hireDate;
    private Shift shift;
    private Double salary;
    private boolean active;
    @Builder.Default
    private Set<Role> roles = new HashSet<>();
}