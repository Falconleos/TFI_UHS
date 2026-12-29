package com.proyectoGraduacionV20.backend.service.serviceImpl;

import com.proyectoGraduacionV20.backend.dto.request.RoomTypeRequestDTO;
import com.proyectoGraduacionV20.backend.dto.response.RoomTypeResponseDTO;
import com.proyectoGraduacionV20.backend.exception.ResourceNotFoundException;
import com.proyectoGraduacionV20.backend.mapper.RoomTypeMapper;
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
    private final RoomTypeMapper roomTypeMapper;

    public RoomTypeServiceImpl(
            RoomTypeRepository roomTypeRepository,
            RoomTypeMapper roomTypeMapper
    ) {
        this.roomTypeRepository = roomTypeRepository;
        this.roomTypeMapper = roomTypeMapper;
    }

    @Override
    public List<RoomTypeResponseDTO> findAll() {
        return roomTypeMapper.toResponseDtoList(roomTypeRepository.findAll());
    }

    @Override
    public RoomTypeResponseDTO findById(Long id) {
        return roomTypeMapper.toResponseDto(getEntityOrThrow(id));
    }

    @Override
    @Transactional
    public RoomTypeResponseDTO create(RoomTypeRequestDTO request) {
        RoomTypeEntity entity = roomTypeMapper.toEntity(request);
        RoomTypeEntity saved = roomTypeRepository.save(entity);
        return roomTypeMapper.toResponseDto(saved);
    }

    @Override
    @Transactional
    public RoomTypeResponseDTO update(Long id, RoomTypeRequestDTO request) {
        RoomTypeEntity entity = getEntityOrThrow(id);
        roomTypeMapper.updateEntityFromDto(request, entity);
        RoomTypeEntity saved = roomTypeRepository.save(entity);
        return roomTypeMapper.toResponseDto(saved);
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
}