package com.proyectoGraduacionV20.backend.dto.request;

import jakarta.validation.constraints.*;
import lombok.*;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BookingCreateRequestDTO {

    @NotNull(message = "Check-in date is required")
    private LocalDate checkIn;

    @NotNull(message = "Check-out date is required")
    private LocalDate checkOut;

    @NotNull(message = "Guest count is required")
    @Min(value = 1, message = "Guest count must be at least 1")
    private Integer guestCount;

    @NotBlank(message = "Guest first name is required")
    @Size(max = 100, message = "Guest first name must not exceed 100 characters")
    private String guestFirstName;

    @NotBlank(message = "Guest last name is required")
    @Size(max = 100, message = "Guest last name must not exceed 100 characters")
    private String guestLastName;

    @NotBlank(message = "Guest phone is required")
    @Size(max = 30, message = "Guest phone must not exceed 30 characters")
    private String guestPhone;

    // Opcional en reserva telefónica inicial
    private Long userId;

    @NotNull(message = "Room id is required")
    private Long roomId;

    @Size(max = 250, message = "Observation must not exceed 250 characters")
    private String observation;
}