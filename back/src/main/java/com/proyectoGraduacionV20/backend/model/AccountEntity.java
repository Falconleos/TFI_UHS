package com.proyectoGraduacionV20.backend.model;

import com.proyectoGraduacionV20.backend.enums.AccountState;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "accounts")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AccountEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "booking_id", nullable = false, unique = true)
    private BookingEntity bookingEntity;

    @Builder.Default
    @OneToMany(mappedBy = "accountEntity", cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    private List<PaymentEntity> payments = new ArrayList<>();

    @Builder.Default
    @OneToMany(
            mappedBy = "account",
            cascade = {CascadeType.PERSIST, CascadeType.MERGE},
            orphanRemoval = false
    )
    private List<AccountAdjustmentEntity> adjustments = new ArrayList<>();

    @Builder.Default
    @OneToMany(
            mappedBy = "account",
            cascade = {CascadeType.PERSIST, CascadeType.MERGE},
            orphanRemoval = false
    )
    private List<AccountServiceSnapshotEntity> serviceSnapshots = new ArrayList<>();

    // Relación con la Nota de Crédito en caso de reembolso/cancelación
    @OneToOne(mappedBy = "account", cascade = {CascadeType.PERSIST, CascadeType.MERGE}, fetch = FetchType.LAZY)
    private CreditNoteEntity creditNote;

    // Estado actual de la cuenta (OPEN, PAID, CANCELLED, REFUNDED)
    @NotNull
    @Enumerated(EnumType.STRING)
    @Builder.Default
    @Column(nullable = false, length = 20)
    private AccountState state = AccountState.OPEN;

    // Tarifa por noche congelada al crear la cuenta
    @Column(name = "nightly_rate", nullable = false)
    private Double nightlyRate;

    // Estadía base fija (snapshot congelado para ajustes manuales)
    @NotNull
    @Column(name = "base_amount", nullable = false)
    private Double baseAmount;

    // Subtotal aislado para consumos/servicios extra (RoomAttentionEntity activas)
    @NotNull
    @Builder.Default
    @Column(name = "services_total", nullable = false)
    private Double servicesTotal = 0.0;

    // Ajustes manuales sobre baseAmount (separados de servicesTotal y PlanEntity)
    @Builder.Default
    @Column(name = "adjustment_percentage", nullable = false)
    private Integer adjustmentPercentage = 0;

    @Builder.Default
    @Column(name = "adjustment_amount", nullable = false)
    private Double adjustmentAmount = 0.0;

    // Referencia y snapshot congelado del PlanEntity aplicado (el de mayor beneficio)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "applied_plan_id", nullable = true)
    private PlanEntity appliedPlan;

    @Builder.Default
    @Column(name = "plan_discount_snapshot", nullable = false)
    private Double planDiscountSnapshot = 0.0;

    // Suma acumulada de pagos APPROVED
    @NotNull
    @Builder.Default
    @Column(name = "paid_amount", nullable = false)
    private Double paidAmount = 0.0;

    // Saldo pendiente coherente con el total vigente y paidAmount
    @NotNull
    @Builder.Default
    @Column(name = "remaining_amount", nullable = false)
    private Double remainingAmount = 0.0;

    // Se sincroniza en el servicio según remainingAmount <= 0 (y reapertura si entra saldo en CHECKED_IN)
    @NotNull
    @Builder.Default
    @Column(name = "is_paid", nullable = false)
    private Boolean isPaid = false;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        LocalDateTime now = LocalDateTime.now();
        if (createdAt == null) {
            createdAt = now;
        }
        updatedAt = now;
        if (adjustments == null) {
            adjustments = new ArrayList<>();
        }
        if (state == null) {
            state = AccountState.OPEN;
        }
        if (servicesTotal == null) {
            servicesTotal = 0.0;
        }
        if (adjustmentPercentage == null) {
            adjustmentPercentage = 0;
        }
        if (adjustmentAmount == null) {
            adjustmentAmount = 0.0;
        }
        if (planDiscountSnapshot == null) {
            planDiscountSnapshot = 0.0;
        }
        if (paidAmount == null) {
            paidAmount = 0.0;
        }
        if (remainingAmount == null) {
            remainingAmount = baseAmount != null ? baseAmount : 0.0;
        }
        if (isPaid == null) {
            isPaid = false;
        }
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}