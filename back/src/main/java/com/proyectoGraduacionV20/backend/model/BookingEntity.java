package com.proyectoGraduacionV20.backend.model;

import com.proyectoGraduacionV20.backend.enums.BookingState;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
@Entity
@Table(name = "bookings")
public class BookingEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private LocalDate checkIn;

    @Column(nullable = false)
    private LocalDate checkOut;

    @Column(nullable = false)
    private Integer guestCount; // Snapshot de cantidad de pax al momento de reservar

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private BookingState state;

    @Column(nullable = false, length = 100)
    private String guestFirstName;

    @Column(nullable = false, length = 100)
    private String guestLastName;

    @Column(nullable = false, length = 30)
    private String guestPhone;

    // Null en reserva telefónica inicial; se asigna al registrar usuario para seña o al hacer check-in
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = true)
    private UserEntity userEntity;

    @Column(length = 64)
    private String qrBooking;

    @Column(length = 250)
    private String observation;

    @Column(nullable = false)
    @Builder.Default
    private Boolean active = true;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "userBooking_id", nullable = false)
    private UserEntity userBookingEntity;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "userCheckIn_id", nullable = true)
    private UserEntity userCheckInEntity;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "room_id", nullable = false)
    private RoomEntity roomEntity;

    @Column(nullable = false)
    private Double totalPrice; // Snapshot congelado al momento de crear la reserva

    @Column(length = 250)
    private String roomTypeDescriptionSnapshot; // Snapshot de la descripción del tipo de habitación

    // Relación uno a uno con la cancelación
    @OneToOne(mappedBy = "booking", fetch = FetchType.LAZY)
    private BookingCancellationEntity cancellation;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    public void onCreate() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
    }
}