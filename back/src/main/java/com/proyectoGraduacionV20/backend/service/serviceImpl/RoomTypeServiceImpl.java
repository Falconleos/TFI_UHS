package com.proyectoGraduacionV20.backend.service.serviceImpl;

import com.proyectoGraduacionV20.backend.dto.request.RoomTypeRequestDTO;
import com.proyectoGraduacionV20.backend.dto.response.RoomTypeResponseDTO;
import com.proyectoGraduacionV20.backend.exception.ResourceNotFoundException;
import com.proyectoGraduacionV20.backend.model.RoomTypeEntity;
import com.proyectoGraduacionV20.backend.repository.RoomTypeRepository;
import com.proyectoGraduacionV20.backend.service.RoomTypeService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class RoomTypeServiceImpl implements RoomTypeService {

    private final RoomTypeRepository roomTypeRepository;

    public RoomTypeServiceImpl(RoomTypeRepository roomTypeRepository) {
        this.roomTypeRepository = roomTypeRepository;
    }

    @Override
    public List<RoomTypeResponseDTO> findAll() {
        return roomTypeRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    public RoomTypeResponseDTO findById(Long id) {
        return toResponse(getEntityOrThrow(id));
    }

    @Override
    @Transactional
    public RoomTypeResponseDTO create(RoomTypeRequestDTO request) {
        RoomTypeEntity entity = new RoomTypeEntity();
        // Aplicar campos de RoomTypeRequestDTO a entity (o usar tu mapper)
        RoomTypeEntity saved = roomTypeRepository.save(entity);
        return toResponse(saved);
    }

    @Override
    @Transactional
    public RoomTypeResponseDTO update(Long id, RoomTypeRequestDTO request) {
        RoomTypeEntity entity = getEntityOrThrow(id);
        // Actualizar campos de RoomTypeRequestDTO sobre entity
        RoomTypeEntity saved = roomTypeRepository.save(entity);
        return toResponse(saved);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        RoomTypeEntity entity = getEntityOrThrow(id);
        roomTypeRepository.delete(entity);
    }

    private RoomTypeEntity getEntityOrThrow(Long id) {
        return roomTypeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("RoomType not found with id: " + id));
    }

    private RoomTypeResponseDTO toResponse(RoomTypeEntity entity) {
        // Reemplazar por tu mapper/constructor de RoomTypeResponseDTO
        throw new UnsupportedOperationException("Map RoomTypeEntity to RoomTypeResponseDTO");
    }
}