package com.proyectoGraduacionV20.backend.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Builder
@Entity
@Table(name = "booking_cancellations")
public class BookingCancellationEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "booking_id", referencedColumnName = "id", nullable = false, unique = true)
    private BookingEntity booking;

    @ManyToOne(fetch = FetchType.LAZY, optional = true)
    @JoinColumn(name = "user_id", nullable = true)
    private UserEntity userEntity;

    @Column(nullable = false)
    private LocalDateTime cancellationDate;

    @Column(nullable = false, length = 250)
    private String reason;

    @Column(nullable = false)
    @Builder.Default
    private boolean creditNoteGenerated = false;

    @Column(precision = 12, scale = 2)
    private java.math.BigDecimal creditNoteAmountSnapshot;

    @PrePersist
    public void onCreate() {
        if (reason == null || reason.trim().isBlank()) {
            reason = "not specified";
        }
        if (cancellationDate == null) {
            cancellationDate = LocalDateTime.now();
        }
    }
}