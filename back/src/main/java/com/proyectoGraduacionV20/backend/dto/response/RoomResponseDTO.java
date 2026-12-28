package com.proyectoGraduacionV20.backend.dto.response;

import com.proyectoGraduacionV20.backend.enums.RoomState;
import lombok.*;

import java.util.List;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
public class RoomResponseDTO {

    private Long id;
    private Integer number;
    private RoomState state;
    private boolean active;
    private RoomTypeResponseDTO type;
    private List<byte[]> images;
}