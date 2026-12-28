package com.proyectoGraduacionV20.backend.service.serviceImpl;

import com.proyectoGraduacionV20.backend.dto.request.RoomAttentionCreateRequestDTO;
import com.proyectoGraduacionV20.backend.dto.response.RoomAttentionResponseDTO;
import com.proyectoGraduacionV20.backend.enums.RoomAttentionStatus;
import com.proyectoGraduacionV20.backend.exception.BusinessRuleException;
import com.proyectoGraduacionV20.backend.exception.ResourceNotFoundException;
import com.proyectoGraduacionV20.backend.mapper.RoomAttentionMapper;
import com.proyectoGraduacionV20.backend.model.AccountEntity;
import com.proyectoGraduacionV20.backend.model.AccountServiceSnapshotEntity;
import com.proyectoGraduacionV20.backend.model.BookingEntity;
import com.proyectoGraduacionV20.backend.model.ItemEntity;
import com.proyectoGraduacionV20.backend.model.RoomAttentionEntity;
import com.proyectoGraduacionV20.backend.repository.AccountRepository;
import com.proyectoGraduacionV20.backend.repository.AccountServiceSnapshotRepository;
import com.proyectoGraduacionV20.backend.repository.BookingRepository;
import com.proyectoGraduacionV20.backend.repository.ItemRepository;
import com.proyectoGraduacionV20.backend.repository.RoomAttentionRepository;
import com.proyectoGraduacionV20.backend.service.AccountService;
import com.proyectoGraduacionV20.backend.service.RoomAttentionService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class RoomAttentionServiceImpl implements RoomAttentionService {

    private final RoomAttentionRepository roomAttentionRepository;
    private final BookingRepository bookingRepository;
    private final ItemRepository itemRepository;
    private final AccountRepository accountRepository;
    private final AccountServiceSnapshotRepository snapshotRepository;
    private final AccountService accountService;
    private final RoomAttentionMapper roomAttentionMapper;

    public RoomAttentionServiceImpl(
            RoomAttentionRepository roomAttentionRepository,
            BookingRepository bookingRepository,
            ItemRepository itemRepository,
            AccountRepository accountRepository,
            AccountServiceSnapshotRepository snapshotRepository,
            AccountService accountService,
            RoomAttentionMapper roomAttentionMapper
    ) {
        this.roomAttentionRepository = roomAttentionRepository;
        this.bookingRepository = bookingRepository;
        this.itemRepository = itemRepository;
        this.accountRepository = accountRepository;
        this.snapshotRepository = snapshotRepository;
        this.accountService = accountService;
        this.roomAttentionMapper = roomAttentionMapper;
    }

    @Override
    @Transactional
    public RoomAttentionResponseDTO createConsumption(RoomAttentionCreateRequestDTO request) {
        BookingEntity booking = bookingRepository.findByIdForUpdate(request.getBookingId())
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found with id: " + request.getBookingId()));

        AccountEntity account = accountRepository.findByBookingEntityIdForUpdate(booking.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Account not found for booking id: " + booking.getId()));

        ItemEntity item = itemRepository.findById(request.getItemId())
                .orElseThrow(() -> new ResourceNotFoundException("Item not found with id: " + request.getItemId()));

        if (!item.isActive()) {
            throw new BusinessRuleException("Item is inactive: " + item.getId());
        }

        boolean isService = Boolean.TRUE.equals(item.getIsService());
        if (!isService) {
            int currentStock = item.getQuantity() != null ? item.getQuantity() : 0;
            if (currentStock < request.getQuantity()) {
                throw new BusinessRuleException("Insufficient stock for item: " + item.getDescription());
            }
            item.setQuantity(currentStock - request.getQuantity());
            itemRepository.save(item);
        }

        BigDecimal unitPrice = BigDecimal.valueOf(item.getUnitPrice()).setScale(2, RoundingMode.HALF_UP);
        BigDecimal totalSnapshot = unitPrice
                .multiply(BigDecimal.valueOf(request.getQuantity()))
                .setScale(2, RoundingMode.HALF_UP);

        String roomNumber = (booking.getRoomEntity() != null && booking.getRoomEntity().getNumber() != null)
                ? String.valueOf(booking.getRoomEntity().getNumber())
                : "N/A";

        RoomAttentionEntity attention = RoomAttentionEntity.builder()
                .booking(booking)
                .item(item)
                .roomNumberSnapshot(roomNumber)
                .itemDescriptionSnapshot(item.getDescription())
                .quantity(request.getQuantity())
                .unitPriceSnapshot(unitPrice)
                .totalSnapshot(totalSnapshot)
                .requestedByUsername(request.getRequestedByUsername().trim())
                .status(RoomAttentionStatus.PENDING)
                .build();

        RoomAttentionEntity saved = roomAttentionRepository.save(attention);

        if (snapshotRepository.findByRoomAttentionId(saved.getId()).isEmpty()) {
            AccountServiceSnapshotEntity snapshot = AccountServiceSnapshotEntity.builder()
                    .account(account)
                    .roomAttention(saved)
                    .totalSnapshot(totalSnapshot)
                    .build();
            snapshotRepository.save(snapshot);
        }

        accountService.syncServiceSnapshots(account.getId());
        return roomAttentionMapper.toResponseDto(saved, account.getId());
    }

    @Override
    @Transactional
    public RoomAttentionResponseDTO markDelivered(Long attentionId, String deliveredByUsername) {
        RoomAttentionEntity attention = roomAttentionRepository.findByIdForUpdate(attentionId)
                .orElseThrow(() -> new ResourceNotFoundException("Room attention not found with id: " + attentionId));

        if (attention.getStatus() == RoomAttentionStatus.CANCELLED) {
            throw new BusinessRuleException("Cannot deliver a cancelled room attention");
        }

        attention.setStatus(RoomAttentionStatus.DELIVERED);
        attention.setDeliveredByUsername(deliveredByUsername != null ? deliveredByUsername.trim() : "SYSTEM");
        attention.setDeliveredAt(LocalDateTime.now());

        RoomAttentionEntity saved = roomAttentionRepository.save(attention);
        Long accountId = resolveAccountId(saved.getBooking().getId());
        return roomAttentionMapper.toResponseDto(saved, accountId);
    }

    @Override
    @Transactional
    public RoomAttentionResponseDTO cancelAttention(Long attentionId) {
        RoomAttentionEntity attention = roomAttentionRepository.findByIdForUpdate(attentionId)
                .orElseThrow(() -> new ResourceNotFoundException("Room attention not found with id: " + attentionId));

        if (attention.getStatus() == RoomAttentionStatus.CANCELLED) {
            Long accountId = resolveAccountId(attention.getBooking().getId());
            return roomAttentionMapper.toResponseDto(attention, accountId);
        }

        ItemEntity item = attention.getItem();
        if (item != null && !Boolean.TRUE.equals(item.getIsService())) {
            int currentStock = item.getQuantity() != null ? item.getQuantity() : 0;
            item.setQuantity(currentStock + attention.getQuantity());
            itemRepository.save(item);
        }

        attention.setStatus(RoomAttentionStatus.CANCELLED);
        RoomAttentionEntity saved = roomAttentionRepository.save(attention);

        AccountEntity account = accountRepository.findByBookingEntityIdForUpdate(saved.getBooking().getId())
                .orElseThrow(() -> new ResourceNotFoundException("Account not found for booking id: " + saved.getBooking().getId()));

        snapshotRepository.findByRoomAttentionIdForUpdate(saved.getId())
                .ifPresent(snapshotRepository::delete);

        accountService.syncServiceSnapshots(account.getId());
        return roomAttentionMapper.toResponseDto(saved, account.getId());
    }

    @Override
    public RoomAttentionResponseDTO findById(Long attentionId) {
        RoomAttentionEntity attention = roomAttentionRepository.findById(attentionId)
                .orElseThrow(() -> new ResourceNotFoundException("Room attention not found with id: " + attentionId));
        Long accountId = resolveAccountId(attention.getBooking().getId());
        return roomAttentionMapper.toResponseDto(attention, accountId);
    }

    @Override
    public List<RoomAttentionResponseDTO> findByBookingId(Long bookingId) {
        Long accountId = resolveAccountId(bookingId);
        return roomAttentionMapper.toResponseDtoList(
                roomAttentionRepository.findByBookingIdOrderByCreatedAtDesc(bookingId),
                accountId
        );
    }

    @Override
    public List<RoomAttentionResponseDTO> findByStatus(RoomAttentionStatus status) {
        return roomAttentionRepository.findByStatusOrderByCreatedAtAsc(status).stream()
                .map(att -> roomAttentionMapper.toResponseDto(att, resolveAccountIdOptional(att.getBooking().getId())))
                .toList();
    }

    private Long resolveAccountId(Long bookingId) {
        return accountRepository.findByBookingEntityId(bookingId)
                .map(AccountEntity::getId)
                .orElse(null);
    }

    private Long resolveAccountIdOptional(Long bookingId) {
        return bookingId != null ? resolveAccountId(bookingId) : null;
    }
}