package com.proyectoGraduacionV20.backend.dto.request;

import com.proyectoGraduacionV20.backend.enums.RoomState;
import jakarta.validation.constraints.Positive;
import lombok.*;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
public class RoomUpdateRequestDTO {

    @Positive(message = "Room number must be a positive number")
    private Integer number;

    private RoomState state;

    private Long roomTypeId;
}