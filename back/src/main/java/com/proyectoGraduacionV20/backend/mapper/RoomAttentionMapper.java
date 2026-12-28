package com.proyectoGraduacionV20.backend.mapper;

import com.proyectoGraduacionV20.backend.dto.response.RoomAttentionResponseDTO;
import com.proyectoGraduacionV20.backend.model.RoomAttentionEntity;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class RoomAttentionMapper {

    public RoomAttentionResponseDTO toResponseDto(RoomAttentionEntity entity, Long accountId) {
        if (entity == null) {
            return null;
        }
        return RoomAttentionResponseDTO.builder()
                .id(entity.getId())
                .bookingId(entity.getBooking() != null ? entity.getBooking().getId() : null)
                .accountId(accountId)
                .itemId(entity.getItem() != null ? entity.getItem().getId() : null)
                .roomNumberSnapshot(entity.getRoomNumberSnapshot())
                .itemDescriptionSnapshot(entity.getItemDescriptionSnapshot())
                .quantity(entity.getQuantity())
                .unitPriceSnapshot(entity.getUnitPriceSnapshot())
                .totalSnapshot(entity.getTotalSnapshot())
                .requestedByUsername(entity.getRequestedByUsername())
                .deliveredByUsername(entity.getDeliveredByUsername())
                .status(entity.getStatus())
                .createdAt(entity.getCreatedAt())
                .deliveredAt(entity.getDeliveredAt())
                .build();
    }

    public List<RoomAttentionResponseDTO> toResponseDtoList(List<RoomAttentionEntity> entities, Long accountId) {
        if (entities == null) {
            return List.of();
        }
        return entities.stream()
                .map(entity -> toResponseDto(entity, accountId))
                .toList();
    }
}