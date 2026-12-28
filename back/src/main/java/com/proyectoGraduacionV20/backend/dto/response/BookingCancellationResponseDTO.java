package com.proyectoGraduacionV20.backend.dto.response;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BookingCancellationResponseDTO {

    private Long id;
    private Long bookingId;
    private Long cancelledByUserId;
    private LocalDateTime cancellationDate;
    private String reason;
    private boolean creditNoteGenerated;
    private BigDecimal creditNoteAmountSnapshot;
}