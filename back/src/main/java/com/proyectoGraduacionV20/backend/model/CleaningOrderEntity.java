package com.proyectoGraduacionV20.backend.model;

import com.proyectoGraduacionV20.backend.enums.CleaningOrderStatus;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "cleaning_orders")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CleaningOrderEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Día programado para la limpieza
    @NotNull(message = "Scheduled date is required")
    @Column(name = "scheduled_date", nullable = false)
    private LocalDate scheduledDate;

    // Habitación a limpiar (el servicio valida room.getState() == RoomState.TO_CLEAN al crear)
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "room_id", nullable = false)
    private RoomEntity room;

    // Usuario que creó la orden (ej. ADMIN / recepción)
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "created_by_user_id", nullable = false)
    private UserEntity createdByUser;

    // Usuario de limpieza asignado
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assigned_cleaner_id", nullable = true)
    private UserEntity assignedCleaner;

    // Usuario que cerró/completó la orden (por si difiere o para auditoría explícita)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "completed_by_user_id", nullable = true)
    private UserEntity completedByUser;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Builder.Default
    @Column(nullable = false, length = 20)
    private CleaningOrderStatus status = CleaningOrderStatus.PENDING;

    @Column(nullable = false)
    @Builder.Default
    private boolean completed = false;

    @Column(name = "started_at")
    private LocalDateTime startedAt;

    @Column(name = "completed_at")
    private LocalDateTime completedAt;

    @Size(max = 500)
    @Column(name = "findings_observation", length = 500)
    private String findingsObservation;

    // Bandera rápida para avisar si al limpiar se detectó una falla
    @Column(name = "requires_maintenance", nullable = false)
    @Builder.Default
    private boolean requiresMaintenance = false;

    // Evidencia fotográfica opcional de lo encontrado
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
            status = CleaningOrderStatus.PENDING;
        }
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}