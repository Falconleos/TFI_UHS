package com.proyectoGraduacionV20.backend.dto.response;
import com.proyectoGraduacionV20.backend.enums.Role;
import lombok.*;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserResponseDTO {
    private Long id;
    private String username;
    private String name;
    private String surname;
    private String dni;
    private String gender;
    private String email;
    private String phoneNumber;
    private String address;
    private LocalDate birthDay;
    private LocalDate createAt;
    private Boolean enabled;
    @Builder.Default
    private Set<Role> roles = new HashSet<>();
}