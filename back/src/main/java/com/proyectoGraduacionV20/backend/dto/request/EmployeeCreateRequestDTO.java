package com.proyectoGraduacionV20.backend.dto.request;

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
public class EmployeeCreateRequestDTO {
    private Long userId;
    private String emergencyPhoneNumber;
    private String employeeNumber;
    private LocalDate hireDate;
    private Shift shift;
    private Double salary;
    @Builder.Default
    private Set<Role> roles = new HashSet<>();
}