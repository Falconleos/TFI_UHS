package com.proyectoGraduacionV20.backend.dto.response;

import com.proyectoGraduacionV20.backend.enums.AccountState;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AccountResponseDTO {

    private Long id;
    private Long bookingId;
    private String qrBooking;
    private Long userId;
    private Long appliedPlanId;
    private Long creditNoteId;
    private AccountState state;
    private Double nightlyRate;
    private Double baseAmount;
    private Double servicesTotal;
    private Integer adjustmentPercentage;
    private Double adjustmentAmount;
    private Double planDiscountSnapshot;
    private Double paidAmount;
    private Double remainingAmount;
    private Boolean isPaid;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}