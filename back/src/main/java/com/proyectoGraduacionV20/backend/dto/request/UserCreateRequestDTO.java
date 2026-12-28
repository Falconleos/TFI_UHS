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
public class UserCreateRequestDTO {

    @NotBlank(message = "El usuario es obligatorio")
    @Size(min = 3, max = 30, message = "El usuario debe tener entre 3 y 30 caracteres")
    @Pattern(
            regexp = "^[a-zA-Z0-9._-]+$",
            message = "El usuario solo puede contener letras, números, puntos, guiones o guiones bajos"
    )
    private String username;

    @NotBlank(message = "La contraseña es obligatoria")
    @Size(min = 6, max = 100, message = "La contraseña debe tener entre 6 y 100 caracteres")
    private String password;

    @NotBlank(message = "El nombre es obligatorio")
    @Size(min = 2, max = 80, message = "El nombre debe tener entre 2 y 80 caracteres")
    private String name;

    @NotBlank(message = "El apellido es obligatorio")
    @Size(min = 2, max = 80, message = "El apellido debe tener entre 2 y 80 caracteres")
    private String surname;

    @NotBlank(message = "El DNI es obligatorio")
    @Size(min = 7, max = 15, message = "El DNI debe tener entre 7 y 15 caracteres")
    @Pattern(regexp = "^[0-9]+$", message = "El DNI solo puede contener números")
    private String dni;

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