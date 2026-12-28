package com.proyectoGraduacionV20.backend.mapper;
import com.proyectoGraduacionV20.backend.dto.request.RoomTypeRequestDTO;
import com.proyectoGraduacionV20.backend.dto.response.RoomTypeResponseDTO;
import com.proyectoGraduacionV20.backend.model.RoomTypeEntity;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class RoomTypeMapper {

    public RoomTypeEntity toEntity(RoomTypeRequestDTO dto) {
        if (dto == null) {
            return null;
        }
        return RoomTypeEntity.builder()
                .name(dto.getName())
                .capacity(dto.getCapacity())
                .description(dto.getDescription())
                .pricePerNight(dto.getPricePerNight())
                .active(true)
                .build();
    }

    public void updateEntityFromDto(RoomTypeRequestDTO dto, RoomTypeEntity entity) {
        if (dto == null || entity == null) {
            return;
        }
        if (dto.getName() != null) {
            entity.setName(dto.getName());
        }
        if (dto.getCapacity() != null) {
            entity.setCapacity(dto.getCapacity());
        }
        if (dto.getDescription() != null) {
            entity.setDescription(dto.getDescription());
        }
        if (dto.getPricePerNight() != null) {
            entity.setPricePerNight(dto.getPricePerNight());
        }
    }

    public RoomTypeResponseDTO toResponseDto(RoomTypeEntity entity) {
        if (entity == null) {
            return null;
        }
        return RoomTypeResponseDTO.builder()
                .id(entity.getId())
                .name(entity.getName())
                .capacity(entity.getCapacity())
                .description(entity.getDescription())
                .pricePerNight(entity.getPricePerNight())
                .active(entity.isActive())
                .build();
    }

    public List<RoomTypeResponseDTO> toResponseDtoList(List<RoomTypeEntity> entities) {
        if (entities == null) {
            return List.of();
        }
        return entities.stream()
                .map(this::toResponseDto)
                .toList();
    }
}