package com.proyectoGraduacionV20.backend.dto.response;

import com.proyectoGraduacionV20.backend.enums.EmailDeliveryStatus;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BookingConfirmationEmailResponseDTO {

    private Long bookingId;
    private String recipientEmail;
    private EmailDeliveryStatus status;
    private boolean qrIncluded;
    private LocalDateTime processedAt;
}