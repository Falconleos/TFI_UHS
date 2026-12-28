package com.proyectoGraduacionV20.backend.model;

import com.proyectoGraduacionV20.backend.enums.PlanDiscountType;
import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "plans")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PlanEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Plan name is required")
    @Column(nullable = false, length = 120)
    private String name;

    @Column(length = 250)
    private String description;

    @NotNull(message = "Discount type is required")
    @Enumerated(EnumType.STRING)
    @Column(name = "discount_type", nullable = false, length = 20)
    private PlanDiscountType discountType;

    @NotNull(message = "Discount value is required")
    @DecimalMin(value = "0.0", inclusive = false, message = "Discount value must be greater than zero")
    @Column(name = "discount_value", nullable = false)
    private Double discountValue;

    // Tope máximo opcional para descuentos porcentuales o reglas acotadas
    @Column(name = "max_discount_cap")
    private Double maxDiscountCap;

    // Ventana de vigencia promocional (intersección con [checkIn, checkOut])
    @NotNull(message = "Valid from date is required")
    @Column(name = "valid_from", nullable = false)
    private LocalDate validFrom;

    @NotNull(message = "Valid to date is required")
    @Column(name = "valid_to", nullable = false)
    private LocalDate validTo;

    // Alcance opcional por tipo de habitación o habitación específica
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "room_type_id", nullable = true)
    private RoomTypeEntity roomType;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "room_id", nullable = true)
    private RoomEntity room;

    // Imagen promocional para mostrar en cards/carrusel del front
    @Column(name = "image_data", columnDefinition = "LONGBLOB")
    private byte[] image;

    @Column(name = "image_content_type", length = 50)
    private String imageContentType;

    @Column(nullable = false)
    @Builder.Default
    private Boolean active = true;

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
        if (active == null) {
            active = true;
        }
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}