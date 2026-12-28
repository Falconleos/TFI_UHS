package com.proyectoGraduacionV20.backend.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BookingConfirmationEmailRequestDTO {

    @NotNull(message = "Booking id is required")
    private Long bookingId;

    @NotBlank(message = "Recipient email is required")
    @Email(message = "Invalid recipient email format")
    private String recipientEmail;

    @NotBlank(message = "Guest name is required")
    private String guestName;

    @NotBlank(message = "Room type description is required")
    private String roomTypeDescription;

    @NotNull(message = "Check-in date is required")
    private LocalDate checkIn;

    @NotNull(message = "Check-out date is required")
    private LocalDate checkOut;

    @NotNull(message = "Guest count is required")
    private Integer guestCount;

    @NotNull(message = "Total price is required")
    private Double totalPrice;

    // Opcional: imagen del QR de la reserva (Base64) para mostrar en check-in
    private String qrImageBase64;
}