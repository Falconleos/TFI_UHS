package com.proyectoGraduacionV20.backend.mapper;

import com.proyectoGraduacionV20.backend.dto.request.ItemCreateRequestDTO;
import com.proyectoGraduacionV20.backend.dto.request.ItemUpdateRequestDTO;
import com.proyectoGraduacionV20.backend.dto.response.ItemResponseDTO;
import com.proyectoGraduacionV20.backend.model.ItemEntity;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class ItemMapper {

    public ItemEntity toEntity(ItemCreateRequestDTO dto) {
        if (dto == null) {
            return null;
        }
        ItemEntity entity = new ItemEntity();
        // Completar campos desde ItemCreateRequestDTO
        return entity;
    }

    public void updateEntityFromDto(ItemUpdateRequestDTO dto, ItemEntity entity) {
        if (dto == null || entity == null) {
            return;
        }
        // Actualizar campos no nulos desde ItemUpdateRequestDTO
    }

    public ItemResponseDTO toResponseDto(ItemEntity entity) {
        if (entity == null) {
            return null;
        }
        ItemResponseDTO dto = new ItemResponseDTO();
        // Mapear campos desde ItemEntity (incluyendo BigDecimal con escala si aplica)
        return dto;
    }

    public List<ItemResponseDTO> toResponseDtoList(List<ItemEntity> entities) {
        if (entities == null) {
            return List.of();
        }
        return entities.stream()
                .map(this::toResponseDto)
                .toList();
    }
}