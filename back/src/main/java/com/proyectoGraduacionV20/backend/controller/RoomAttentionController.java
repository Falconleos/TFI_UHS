package com.proyectoGraduacionV20.backend.controller;

import com.proyectoGraduacionV20.backend.dto.request.RoomAttentionCreateRequestDTO;
import com.proyectoGraduacionV20.backend.dto.response.RoomAttentionResponseDTO;
import com.proyectoGraduacionV20.backend.enums.RoomAttentionStatus;
import com.proyectoGraduacionV20.backend.service.RoomAttentionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/room-attentions")
@Tag(name = "Room Attentions", description = "Consumo de ítems/servicios en habitación y sincronización con cuenta")
public class RoomAttentionController {

    private final RoomAttentionService roomAttentionService;

    public RoomAttentionController(RoomAttentionService roomAttentionService) {
        this.roomAttentionService = roomAttentionService;
    }

    @PostMapping
    @Operation(summary = "Registrar consumo de ítem o servicio y generar snapshot en cuenta")
    public ResponseEntity<RoomAttentionResponseDTO> createConsumption(
            @Valid @RequestBody RoomAttentionCreateRequestDTO request
    ) {
        RoomAttentionResponseDTO created = roomAttentionService.createConsumption(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PatchMapping("/{attentionId}/deliver")
    @Operation(summary = "Marcar atención como entregada")
    public ResponseEntity<RoomAttentionResponseDTO> markDelivered(
            @PathVariable Long attentionId,
            @RequestParam(required = false) String deliveredByUsername
    ) {
        return ResponseEntity.ok(roomAttentionService.markDelivered(attentionId, deliveredByUsername));
    }

    @PatchMapping("/{attentionId}/cancel")
    @Operation(summary = "Anular atención, reintegrar stock si aplica y recalcular cuenta")
    public ResponseEntity<RoomAttentionResponseDTO> cancelAttention(@PathVariable Long attentionId) {
        return ResponseEntity.ok(roomAttentionService.cancelAttention(attentionId));
    }

    @GetMapping("/{attentionId}")
    @Operation(summary = "Obtener atención por ID")
    public ResponseEntity<RoomAttentionResponseDTO> findById(@PathVariable Long attentionId) {
        return ResponseEntity.ok(roomAttentionService.findById(attentionId));
    }

    @GetMapping("/booking/{bookingId}")
    @Operation(summary = "Listar atenciones por reserva")
    public ResponseEntity<List<RoomAttentionResponseDTO>> findByBookingId(@PathVariable Long bookingId) {
        return ResponseEntity.ok(roomAttentionService.findByBookingId(bookingId));
    }

    @GetMapping
    @Operation(summary = "Listar atenciones por estado")
    public ResponseEntity<List<RoomAttentionResponseDTO>> findByStatus(@RequestParam RoomAttentionStatus status) {
        return ResponseEntity.ok(roomAttentionService.findByStatus(status));
    }
}