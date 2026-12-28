package com.proyectoGraduacionV20.backend.dto.response;

import com.proyectoGraduacionV20.backend.enums.RoomAttentionStatus;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RoomAttentionResponseDTO {

    private Long id;
    private Long bookingId;
    private Long accountId;
    private Long itemId;
    private String roomNumberSnapshot;
    private String itemDescriptionSnapshot;
    private Integer quantity;
    private BigDecimal unitPriceSnapshot;
    private BigDecimal totalSnapshot;
    private String requestedByUsername;
    private String deliveredByUsername;
    private RoomAttentionStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime deliveredAt;
}