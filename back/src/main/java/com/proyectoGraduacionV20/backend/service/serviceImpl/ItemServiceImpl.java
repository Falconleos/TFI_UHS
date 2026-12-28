package com.proyectoGraduacionV20.backend.service.serviceImpl;

import com.proyectoGraduacionV20.backend.dto.request.ItemCreateRequestDTO;
import com.proyectoGraduacionV20.backend.dto.request.ItemUpdateRequestDTO;
import com.proyectoGraduacionV20.backend.dto.response.ItemResponseDTO;
import com.proyectoGraduacionV20.backend.exception.ResourceNotFoundException;
import com.proyectoGraduacionV20.backend.mapper.ItemMapper;
import com.proyectoGraduacionV20.backend.model.ItemEntity;
import com.proyectoGraduacionV20.backend.repository.ItemRepository;
import com.proyectoGraduacionV20.backend.service.ItemService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class ItemServiceImpl implements ItemService {

    private final ItemRepository itemRepository;
    private final ItemMapper itemMapper;

    public ItemServiceImpl(ItemRepository itemRepository, ItemMapper itemMapper) {
        this.itemRepository = itemRepository;
        this.itemMapper = itemMapper;
    }

    @Override
    public List<ItemResponseDTO> findAll() {
        return itemMapper.toResponseDtoList(itemRepository.findAll());
    }

    @Override
    public ItemResponseDTO findById(Long id) {
        return itemMapper.toResponseDto(getEntityOrThrow(id));
    }

    @Override
    @Transactional
    public ItemResponseDTO create(ItemCreateRequestDTO request) {
        ItemEntity entity = itemMapper.toEntity(request);
        return itemMapper.toResponseDto(itemRepository.save(entity));
    }

    @Override
    @Transactional
    public ItemResponseDTO update(Long id, ItemUpdateRequestDTO request) {
        ItemEntity entity = getEntityOrThrow(id);
        itemMapper.updateEntityFromDto(request, entity);
        return itemMapper.toResponseDto(itemRepository.save(entity));
    }

    @Override
    @Transactional
    public void delete(Long id) {
        ItemEntity entity = getEntityOrThrow(id);
        itemRepository.delete(entity);
    }

    private ItemEntity getEntityOrThrow(Long id) {
        return itemRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Item not found with id: " + id));
    }
}