package com.proyectoGraduacionV20.backend.dto.response;

import com.proyectoGraduacionV20.backend.enums.BookingState;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BookingResponseDTO {

    private Long id;
    private LocalDate checkIn;
    private LocalDate checkOut;
    private Integer guestCount;
    private BookingState state;
    private String guestFirstName;
    private String guestLastName;
    private String guestPhone;
    private Long userId;
    private String qrBooking;
    private String observation;
    private Boolean active;
    private Long userBookingId;
    private Long userCheckInId;
    private Long roomId;
    private Integer roomNumber;
    private Double totalPrice;
    private String roomTypeDescriptionSnapshot;
    private Long cancellationId;
    private LocalDateTime createdAt;
}