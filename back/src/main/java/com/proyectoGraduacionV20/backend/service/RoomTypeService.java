package com.proyectoGraduacionV20.backend.service;

import com.proyectoGraduacionV20.backend.dto.request.RoomTypeRequestDTO;
import com.proyectoGraduacionV20.backend.dto.response.RoomTypeResponseDTO;

import java.util.List;

public interface RoomTypeService {

    List<RoomTypeResponseDTO> findAll();

    RoomTypeResponseDTO findById(Long id);

    RoomTypeResponseDTO create(RoomTypeRequestDTO request);

    RoomTypeResponseDTO update(Long id, RoomTypeRequestDTO request);

    void delete(Long id);
}