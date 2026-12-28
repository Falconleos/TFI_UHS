package com.proyectoGraduacionV20.backend.service.serviceImpl;

import com.proyectoGraduacionV20.backend.dto.request.RoomCreateRequestDTO;
import com.proyectoGraduacionV20.backend.dto.request.RoomUpdateRequestDTO;
import com.proyectoGraduacionV20.backend.dto.response.RoomResponseDTO;
import com.proyectoGraduacionV20.backend.exception.DuplicateResourceException;
import com.proyectoGraduacionV20.backend.exception.ResourceNotFoundException;
import com.proyectoGraduacionV20.backend.mapper.RoomMapper;
import com.proyectoGraduacionV20.backend.model.RoomEntity;
import com.proyectoGraduacionV20.backend.model.RoomTypeEntity;
import com.proyectoGraduacionV20.backend.repository.RoomRepository;
import com.proyectoGraduacionV20.backend.repository.RoomTypeRepository;
import com.proyectoGraduacionV20.backend.service.RoomService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class RoomServiceImpl implements RoomService {

    private final RoomRepository roomRepository;
    private final RoomTypeRepository roomTypeRepository;
    private final RoomMapper roomMapper;

    public RoomServiceImpl(
            RoomRepository roomRepository,
            RoomTypeRepository roomTypeRepository,
            RoomMapper roomMapper
    ) {
        this.roomRepository = roomRepository;
        this.roomTypeRepository = roomTypeRepository;
        this.roomMapper = roomMapper;
    }

    @Override
    public List<RoomResponseDTO> findAll() {
        return roomMapper.toResponseDtoList(roomRepository.findAll());
    }

    @Override
    public RoomResponseDTO findById(Long id) {
        return roomMapper.toResponseDto(getRoomOrThrow(id));
    }

    @Override
    @Transactional
    public RoomResponseDTO create(RoomCreateRequestDTO request) {
        if (roomRepository.existsByNumber(request.getNumber())) {
            throw new DuplicateResourceException("Room already exists with number: " + request.getNumber());
        }

        RoomTypeEntity roomType = getRoomTypeOrThrow(request.getRoomTypeId());
        RoomEntity entity = roomMapper.toEntity(request, roomType);
        if (request.getImages() != null) {
            entity.setImages(new ArrayList<>(request.getImages()));
        }

        return roomMapper.toResponseDto(roomRepository.save(entity));
    }

    @Override
    @Transactional
    public RoomResponseDTO update(Long id, RoomUpdateRequestDTO request) {
        RoomEntity entity = getRoomOrThrow(id);

        if (request.getNumber() != null && !request.getNumber().equals(entity.getNumber())) {
            if (roomRepository.existsByNumber(request.getNumber())) {
                throw new DuplicateResourceException("Room already exists with number: " + request.getNumber());
            }
        }

        RoomTypeEntity newRoomType = null;
        if (request.getRoomTypeId() != null) {
            newRoomType = getRoomTypeOrThrow(request.getRoomTypeId());
        }

        roomMapper.updateEntityFromDto(request, entity, newRoomType);
        return roomMapper.toResponseDto(roomRepository.save(entity));
    }

    @Override
    @Transactional
    public void delete(Long id) {
        RoomEntity entity = getRoomOrThrow(id);
        roomRepository.delete(entity);
    }

    private RoomEntity getRoomOrThrow(Long id) {
        return roomRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Room not found with id: " + id));
    }

    private RoomTypeEntity getRoomTypeOrThrow(Long roomTypeId) {
        return roomTypeRepository.findById(roomTypeId)
                .orElseThrow(() -> new ResourceNotFoundException("RoomType not found with id: " + roomTypeId));
    }
}