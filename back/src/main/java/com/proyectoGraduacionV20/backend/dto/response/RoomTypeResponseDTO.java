package com.proyectoGraduacionV20.backend.dto.response;

import lombok.*;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
public class RoomTypeResponseDTO {

    private Long id;
    private String name;
    private Integer capacity;
    private String description;
    private Double pricePerNight;
    private boolean active;
}