package com.proyectoGraduacionV20.backend.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BookingCancellationRequestDTO {

    @NotNull(message = "Booking id is required")
    private Long bookingId;

    @Size(max = 250, message = "Reason must not exceed 250 characters")
    private String reason;
}