package com.proyectoGraduacionV20.backend.model;

import com.proyectoGraduacionV20.backend.enums.PaymentMethod;
import com.proyectoGraduacionV20.backend.enums.PaymentStatus;
import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "payments")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PaymentEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull(message = "Amount is required")
    @DecimalMin(value = "0.01", message = "Amount must be greater than zero")
    @Column(nullable = false)
    private Double amount;

    @Column(name = "payment_date", nullable = false, updatable = false)
    private LocalDateTime paymentDate;

    @NotNull(message = "Payment method is required")
    @Enumerated(EnumType.STRING)
    @Column(name = "payment_method", nullable = false, length = 20)
    private PaymentMethod paymentMethod;

    @NotNull(message = "Payment status is required")
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    @Builder.Default
    private PaymentStatus status = PaymentStatus.PENDING;

    @Column(name = "transaction_reference", length = 100)
    private String transactionReference;

    // Auditoría del pagador (independiente del huésped de la reserva)
    @Column(name = "payer_document", length = 30)
    private String payerDocument;

    @Column(name = "payer_full_name", length = 120)
    private String payerFullName;

    @Column(name = "payer_phone", length = 30)
    private String payerPhone;

    // Campos de integración/idempotencia externa (nullable)
    @Column(name = "external_payment_id", length = 100)
    private String externalPaymentId;

    @Column(name = "external_reference", length = 120)
    private String externalReference;

    @Column(name = "external_status", length = 50)
    private String externalStatus;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "account_id", nullable = false)
    private AccountEntity accountEntity;

    // Nullable por si el alta entra vía webhook sin usuario autenticado
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = true)
    private UserEntity userEntity;

    @PrePersist
    public void onCreate() {
        if (paymentDate == null) {
            paymentDate = LocalDateTime.now();
        }
        if (status == null) {
            status = PaymentStatus.PENDING;
        }
    }
}