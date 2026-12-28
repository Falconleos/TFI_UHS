package com.proyectoGraduacionV20.backend.service;

import com.proyectoGraduacionV20.backend.dto.request.ItemCreateRequestDTO;
import com.proyectoGraduacionV20.backend.dto.request.ItemUpdateRequestDTO;
import com.proyectoGraduacionV20.backend.dto.response.ItemResponseDTO;

import java.util.List;

public interface ItemService {

    List<ItemResponseDTO> findAll();

    ItemResponseDTO findById(Long id);

    ItemResponseDTO create(ItemCreateRequestDTO request);

    ItemResponseDTO update(Long id, ItemUpdateRequestDTO request);

    void delete(Long id);
}