package com.proyectoGraduacionV20.backend.service;

import com.proyectoGraduacionV20.backend.dto.request.RoomCreateRequestDTO;
import com.proyectoGraduacionV20.backend.dto.request.RoomUpdateRequestDTO;
import com.proyectoGraduacionV20.backend.dto.response.RoomResponseDTO;

import java.util.List;

public interface RoomService {

    List<RoomResponseDTO> findAll();

    RoomResponseDTO findById(Long id);

    RoomResponseDTO create(RoomCreateRequestDTO request);

    RoomResponseDTO update(Long id, RoomUpdateRequestDTO request);

    void delete(Long id);
}