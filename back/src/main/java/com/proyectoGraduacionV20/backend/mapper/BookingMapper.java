package com.proyectoGraduacionV20.backend.mapper;

import com.proyectoGraduacionV20.backend.dto.request.BookingCreateRequestDTO;
import com.proyectoGraduacionV20.backend.dto.response.BookingCancellationResponseDTO;
import com.proyectoGraduacionV20.backend.dto.response.BookingResponseDTO;
import com.proyectoGraduacionV20.backend.enums.BookingState;
import com.proyectoGraduacionV20.backend.model.BookingCancellationEntity;
import com.proyectoGraduacionV20.backend.model.BookingEntity;
import com.proyectoGraduacionV20.backend.model.RoomEntity;
import com.proyectoGraduacionV20.backend.model.UserEntity;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Component
public class BookingMapper {

    public BookingEntity toEntity(
            BookingCreateRequestDTO dto,
            UserEntity guestUser,
            UserEntity bookedByUser,
            RoomEntity room,
            BookingState initialState,
            Double totalPriceSnapshot,
            String roomTypeDescriptionSnapshot
    ) {
        if (dto == null) {
            return null;
        }
        return BookingEntity.builder()
                .checkIn(dto.getCheckIn())
                .checkOut(dto.getCheckOut())
                .guestCount(dto.getGuestCount())
                .state(initialState)
                .guestFirstName(dto.getGuestFirstName())
                .guestLastName(dto.getGuestLastName())
                .guestPhone(dto.getGuestPhone())
                .userEntity(guestUser)
                .userBookingEntity(bookedByUser)
                .roomEntity(room)
                .observation(dto.getObservation())
                .active(true)
                .totalPrice(totalPriceSnapshot)
                .roomTypeDescriptionSnapshot(roomTypeDescriptionSnapshot)
                .build();
    }

    public BookingResponseDTO toResponseDto(BookingEntity entity) {
        if (entity == null) {
            return null;
        }
        return BookingResponseDTO.builder()
                .id(entity.getId())
                .checkIn(entity.getCheckIn())
                .checkOut(entity.getCheckOut())
                .guestCount(entity.getGuestCount())
                .state(entity.getState())
                .guestFirstName(entity.getGuestFirstName())
                .guestLastName(entity.getGuestLastName())
                .guestPhone(entity.getGuestPhone())
                .userId(entity.getUserEntity() != null ? entity.getUserEntity().getId() : null)
                .qrBooking(entity.getQrBooking())
                .observation(entity.getObservation())
                .active(entity.getActive())
                .userBookingId(entity.getUserBookingEntity() != null ? entity.getUserBookingEntity().getId() : null)
                .userCheckInId(entity.getUserCheckInEntity() != null ? entity.getUserCheckInEntity().getId() : null)
                .roomId(entity.getRoomEntity() != null ? entity.getRoomEntity().getId() : null)
                .roomNumber(entity.getRoomEntity() != null ? entity.getRoomEntity().getNumber() : null)
                .totalPrice(entity.getTotalPrice())
                .roomTypeDescriptionSnapshot(entity.getRoomTypeDescriptionSnapshot())
                .cancellationId(entity.getCancellation() != null ? entity.getCancellation().getId() : null)
                .createdAt(entity.getCreatedAt())
                .build();
    }

    public BookingCancellationResponseDTO toCancellationResponseDto(
            BookingCancellationEntity cancellation,
            boolean creditNoteGenerated,
            BigDecimal creditNoteAmountSnapshot
    ) {
        if (cancellation == null) {
            return null;
        }
        BigDecimal amountSnapshot = creditNoteAmountSnapshot != null
                ? creditNoteAmountSnapshot.setScale(2, RoundingMode.HALF_UP)
                : cancellation.getCreditNoteAmountSnapshot() != null
                ? cancellation.getCreditNoteAmountSnapshot().setScale(2, RoundingMode.HALF_UP)
                : null;

        return BookingCancellationResponseDTO.builder()
                .id(cancellation.getId())
                .bookingId(cancellation.getBooking() != null ? cancellation.getBooking().getId() : null)
                .cancelledByUserId(cancellation.getUserEntity() != null ? cancellation.getUserEntity().getId() : null)
                .cancellationDate(cancellation.getCancellationDate())
                .reason(cancellation.getReason())
                .creditNoteGenerated(creditNoteGenerated)
                .creditNoteAmountSnapshot(amountSnapshot)
                .build();
    }

    public List<BookingResponseDTO> toResponseDtoList(List<BookingEntity> entities) {
        if (entities == null) {
            return List.of();
        }
        return entities.stream()
                .map(this::toResponseDto)
                .toList();
    }
}