package com.proyectoGraduacionV20.backend.model;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
@Entity
@Table(name = "account_adjustments")
public class AccountAdjustmentEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "account_id", nullable = false)
    private AccountEntity account;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tax_or_discount_id")
    private TaxOrDiscountEntity taxOrDiscount;

    @Column(name = "code_snapshot", nullable = false, length = 40)
    private String codeSnapshot;

    @Column(name = "description_snapshot", nullable = false, length = 150)
    private String descriptionSnapshot;

    @Column(name = "percentage_snapshot", nullable = false, precision = 6, scale = 2)
    private BigDecimal percentageSnapshot;

    @Column(name = "base_amount_snapshot", nullable = false, precision = 12, scale = 2)
    private BigDecimal baseAmountSnapshot;

    @Column(name = "calculated_amount", nullable = false, precision = 12, scale = 2)
    private BigDecimal calculatedAmount;

    @Column(name = "applied_at", nullable = false, updatable = false)
    private LocalDateTime appliedAt;

    @PrePersist
    protected void onCreate() {
        if (this.appliedAt == null) {
            this.appliedAt = LocalDateTime.now();
        }
    }
}