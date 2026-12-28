package com.proyectoGraduacionV20.backend.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.*;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
public class RoomTypeRequestDTO {

    @NotBlank(message = "Name is required")
    @Size(max = 50, message = "Name must not exceed 50 characters")
    private String name;

    @NotNull(message = "Capacity is required")
    @Positive(message = "Capacity must be a positive number")
    private Integer capacity;

    @NotBlank(message = "Description is required")
    @Size(max = 250, message = "Description must not exceed 250 characters")
    private String description;

    @NotNull(message = "Price per night is required")
    @Positive(message = "Price per night must be a positive number")
    private Double pricePerNight;
}