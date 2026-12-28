package com.proyectoGraduacionV20.backend.service;

import com.proyectoGraduacionV20.backend.dto.request.RoomAttentionCreateRequestDTO;
import com.proyectoGraduacionV20.backend.dto.response.RoomAttentionResponseDTO;
import com.proyectoGraduacionV20.backend.enums.RoomAttentionStatus;

import java.util.List;

public interface RoomAttentionService {

    RoomAttentionResponseDTO createConsumption(RoomAttentionCreateRequestDTO request);

    RoomAttentionResponseDTO markDelivered(Long attentionId, String deliveredByUsername);

    RoomAttentionResponseDTO cancelAttention(Long attentionId);

    RoomAttentionResponseDTO findById(Long attentionId);

    List<RoomAttentionResponseDTO> findByBookingId(Long bookingId);

    List<RoomAttentionResponseDTO> findByStatus(RoomAttentionStatus status);
}