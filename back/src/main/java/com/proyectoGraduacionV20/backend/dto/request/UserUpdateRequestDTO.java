package com.proyectoGraduacionV20.backend.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserUpdateRequestDTO {

    @NotBlank(message = "El nombre es obligatorio")
    @Size(min = 2, max = 80, message = "El nombre debe tener entre 2 y 80 caracteres")
    private String name;

    @NotBlank(message = "El apellido es obligatorio")
    @Size(min = 2, max = 80, message = "El apellido debe tener entre 2 y 80 caracteres")
    private String surname;

    @Size(max = 20, message = "El género no puede superar los 20 caracteres")
    private String gender;

    @NotBlank(message = "El correo electrónico es obligatorio")
    @Email(message = "El correo electrónico no tiene un formato válido")
    @Size(max = 120, message = "El correo electrónico no puede superar los 120 caracteres")
    private String email;

    @Size(min = 6, max = 25, message = "El teléfono debe tener entre 6 y 25 caracteres")
    @Pattern(
            regexp = "^[0-9+()\\s-]*$",
            message = "El teléfono contiene caracteres no válidos"
    )
    private String phoneNumber;

    @Size(max = 160, message = "La dirección no puede superar los 160 caracteres")
    private String address;

    @Past(message = "La fecha de nacimiento debe ser anterior a hoy")
    private LocalDate birthDay;
}