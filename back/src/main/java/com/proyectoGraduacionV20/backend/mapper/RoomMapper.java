package com.proyectoGraduacionV20.backend.mapper;

import com.proyectoGraduacionV20.backend.dto.request.RoomCreateRequestDTO;
import com.proyectoGraduacionV20.backend.dto.request.RoomUpdateRequestDTO;
import com.proyectoGraduacionV20.backend.dto.response.RoomResponseDTO;
import com.proyectoGraduacionV20.backend.enums.RoomState;
import com.proyectoGraduacionV20.backend.model.RoomEntity;
import com.proyectoGraduacionV20.backend.model.RoomTypeEntity;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class RoomMapper {

    private final RoomTypeMapper roomTypeMapper;

    public RoomMapper(RoomTypeMapper roomTypeMapper) {
        this.roomTypeMapper = roomTypeMapper;
    }

    public RoomEntity toEntity(RoomCreateRequestDTO dto, RoomTypeEntity roomType) {
        if (dto == null) {
            return null;
        }
        RoomState initialState = dto.getState() != null ? dto.getState() : RoomState.AVAILABLE;
        return RoomEntity.builder()
                .number(dto.getNumber())
                .state(initialState)
                .active(true)
                .type(roomType)
                .build();
    }

    public void updateEntityFromDto(RoomUpdateRequestDTO dto, RoomEntity entity, RoomTypeEntity newRoomType) {
        if (dto == null || entity == null) {
            return;
        }
        if (dto.getNumber() != null) {
            entity.setNumber(dto.getNumber());
        }
        if (dto.getState() != null) {
            entity.setState(dto.getState());
        }
        if (newRoomType != null) {
            entity.setType(newRoomType);
        }
    }

    public RoomResponseDTO toResponseDto(RoomEntity entity) {
        if (entity == null) {
            return null;
        }
        return RoomResponseDTO.builder()
                .id(entity.getId())
                .number(entity.getNumber())
                .state(entity.getState())
                .active(entity.isActive())
                .type(roomTypeMapper.toResponseDto(entity.getType()))
                .images(entity.getImages())
                .build();
    }

    public List<RoomResponseDTO> toResponseDtoList(List<RoomEntity> entities) {
        if (entities == null) {
            return List.of();
        }
        return entities.stream()
                .map(this::toResponseDto)
                .toList();
    }
}