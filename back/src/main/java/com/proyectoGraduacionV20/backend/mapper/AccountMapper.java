package com.proyectoGraduacionV20.backend.mapper;

import com.proyectoGraduacionV20.backend.dto.response.AccountResponseDTO;
import com.proyectoGraduacionV20.backend.model.AccountEntity;
import com.proyectoGraduacionV20.backend.model.BookingEntity;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class AccountMapper {

    public AccountResponseDTO toResponseDto(AccountEntity entity) {
        if (entity == null) {
            return null;
        }

        BookingEntity booking = entity.getBookingEntity();
        Long bookingId = booking != null ? booking.getId() : null;
        String qrBooking = booking != null ? booking.getQrBooking() : null;
        Long userId = (booking != null && booking.getUserEntity() != null)
                ? booking.getUserEntity().getId()
                : null;
        Long appliedPlanId = entity.getAppliedPlan() != null
                ? entity.getAppliedPlan().getId()
                : null;
        Long creditNoteId = entity.getCreditNote() != null
                ? entity.getCreditNote().getId()
                : null;

        return AccountResponseDTO.builder()
                .id(entity.getId())
                .bookingId(bookingId)
                .qrBooking(qrBooking)
                .userId(userId)
                .appliedPlanId(appliedPlanId)
                .creditNoteId(creditNoteId)
                .state(entity.getState())
                .nightlyRate(entity.getNightlyRate())
                .baseAmount(entity.getBaseAmount())
                .servicesTotal(entity.getServicesTotal())
                .adjustmentPercentage(entity.getAdjustmentPercentage())
                .adjustmentAmount(entity.getAdjustmentAmount())
                .planDiscountSnapshot(entity.getPlanDiscountSnapshot())
                .paidAmount(entity.getPaidAmount())
                .remainingAmount(entity.getRemainingAmount())
                .isPaid(entity.getIsPaid())
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .build();
    }

    public List<AccountResponseDTO> toResponseDtoList(List<AccountEntity> entities) {
        if (entities == null) {
            return List.of();
        }
        return entities.stream()
                .map(this::toResponseDto)
                .toList();
    }
}