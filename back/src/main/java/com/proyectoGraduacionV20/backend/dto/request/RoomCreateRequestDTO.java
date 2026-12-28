package com.proyectoGraduacionV20.backend.dto.request;

import com.proyectoGraduacionV20.backend.enums.RoomState;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.*;

import java.util.List;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
public class RoomCreateRequestDTO {

    @NotNull(message = "Room number is required")
    @Positive(message = "Room number must be a positive number")
    private Integer number;

    private RoomState state;

    @NotNull(message = "Room type ID is required")
    private Long roomTypeId;

    private List<byte[]> images;
}