package com.proyectoGraduacionV20.backend.model;

import com.proyectoGraduacionV20.backend.enums.MaintenanceOrderStatus;
import com.proyectoGraduacionV20.backend.enums.MaintenancePriority;
import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "maintenance_orders")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MaintenanceOrderEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Día programado para intervenir la habitación
    @NotNull(message = "Scheduled date is required")
    @Column(name = "scheduled_date", nullable = false)
    private LocalDate scheduledDate;

    // Habitación afectada (el servicio coordina RoomState.TO_MAINTENANCE y transferencias)
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "room_id", nullable = false)
    private RoomEntity room;

    // Opcional: orden de limpieza desde la cual se reportó la falla
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "origin_cleaning_order_id", nullable = true)
    private CleaningOrderEntity originCleaningOrder;

    // Usuario que reportó/creó la orden (ADMIN, recepción o housekeeping)
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "created_by_user_id", nullable = false)
    private UserEntity createdByUser;

    // Técnico o usuario de mantenimiento asignado
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assigned_technician_id", nullable = true)
    private UserEntity assignedTechnician;

    // Usuario que cerró/resolvió la orden
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "completed_by_user_id", nullable = true)
    private UserEntity completedByUser;

    @NotBlank(message = "Issue description is required")
    @Size(max = 200)
    @Column(name = "issue_title", nullable = false, length = 200)
    private String issueTitle;

    @Size(max = 500)
    @Column(name = "work_observation", length = 500)
    private String workObservation;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Builder.Default
    @Column(nullable = false, length = 20)
    private MaintenancePriority priority = MaintenancePriority.MEDIUM;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Builder.Default
    @Column(nullable = false, length = 20)
    private MaintenanceOrderStatus status = MaintenanceOrderStatus.PENDING;

    @Column(nullable = false)
    @Builder.Default
    private boolean resolved = false;

    //al terminar conviene dejar la habitación en TOCLEAN antes de habilitarla
    @Column(name = "requires_cleaning_after", nullable = false)
    @Builder.Default
    private boolean requiresCleaningAfter = true;

    // Costo opcional de repuestos/terceros (separado de la cuenta del huésped)
    @DecimalMin(value = "0.0", inclusive = true, message = "Estimated cost cannot be negative")
    @Column(name = "repair_cost")
    private Double repairCost;

    @Column(name = "started_at")
    private LocalDateTime startedAt;

    @Column(name = "resolved_at")
    private LocalDateTime resolvedAt;

    // Evidencia fotográfica opcional de la falla o reparación
    @Column(name = "evidence_image", columnDefinition = "LONGBLOB")
    private byte[] evidenceImage;

    @Column(name = "evidence_image_content_type", length = 50)
    private String evidenceImageContentType;

    @Column(nullable = false)
    @Builder.Default
    private boolean active = true;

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
        if (status == null) {
            status = MaintenanceOrderStatus.PENDING;
        }
        if (priority == null) {
            priority = MaintenancePriority.MEDIUM;
        }
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}