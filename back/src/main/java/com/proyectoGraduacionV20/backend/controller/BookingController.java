package com.proyectoGraduacionV20.backend.controller;

import com.proyectoGraduacionV20.backend.dto.request.BookingCancellationRequestDTO;
import com.proyectoGraduacionV20.backend.dto.request.BookingConfirmationEmailRequestDTO;
import com.proyectoGraduacionV20.backend.dto.request.BookingCreateRequestDTO;
import com.proyectoGraduacionV20.backend.dto.response.BookingCancellationResponseDTO;
import com.proyectoGraduacionV20.backend.dto.response.BookingConfirmationEmailResponseDTO;
import com.proyectoGraduacionV20.backend.dto.response.BookingResponseDTO;
import com.proyectoGraduacionV20.backend.service.BookingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/bookings")
@Tag(name = "Bookings", description = "Gestión de reservas, estados, check-in y cancelaciones")
public class BookingController {

    private final BookingService bookingService;

    public BookingController(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    @GetMapping
    @Operation(summary = "Listar todas las reservas")
    public ResponseEntity<List<BookingResponseDTO>> findAll() {
        return ResponseEntity.ok(bookingService.findAll());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener una reserva por ID")
    public ResponseEntity<BookingResponseDTO> findById(@PathVariable Long id) {
        return ResponseEntity.ok(bookingService.findById(id));
    }

    @GetMapping("/qr/{qrBooking}")
    @Operation(summary = "Buscar una reserva por código QR")
    public ResponseEntity<BookingResponseDTO> findByQr(@PathVariable String qrBooking) {
        return ResponseEntity.ok(bookingService.findByQr(qrBooking));
    }

    @PostMapping
    @Operation(summary = "Crear una reserva (con usuario o telefónica)")
    public ResponseEntity<BookingResponseDTO> create(@Valid @RequestBody BookingCreateRequestDTO request) {
        BookingResponseDTO created = bookingService.create(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PatchMapping("/{id}/confirm-manually")
    @Operation(summary = "Confirmar manualmente una reserva en estado PENDING")
    public ResponseEntity<BookingResponseDTO> confirmManually(@PathVariable Long id) {
        return ResponseEntity.ok(bookingService.confirmManually(id));
    }

    @PatchMapping("/{id}/link-user")
    @Operation(summary = "Vincular un usuario habilitado a una reserva PENDING o CONFIRMED")
    public ResponseEntity<BookingResponseDTO> linkUser(
            @PathVariable Long id,
            @RequestParam Long userId
    ) {
        return ResponseEntity.ok(bookingService.linkUser(id, userId));
    }

    @PostMapping("/{id}/check-in")
    @Operation(summary = "Realizar check-in presencial (vinculando usuario si era reserva telefónica)")
    public ResponseEntity<BookingResponseDTO> checkIn(
            @PathVariable Long id,
            @RequestParam(required = false) Long userId
    ) {
        return ResponseEntity.ok(bookingService.checkIn(id, userId));
    }

    @PostMapping("/{id}/interrupt")
    @Operation(summary = "Marcar una estadía en CHECKED_IN como INTERRUPTED")
    public ResponseEntity<BookingResponseDTO> interrupt(@PathVariable Long id) {
        return ResponseEntity.ok(bookingService.interrupt(id));
    }

    @PostMapping("/{id}/cancel")
    @Operation(summary = "Cancelar una reserva en PENDING o CONFIRMED y registrar auditoría")
    public ResponseEntity<BookingCancellationResponseDTO> cancel(
            @PathVariable Long id,
            @Valid @RequestBody(required = false) BookingCancellationRequestDTO request
    ) {
        return ResponseEntity.ok(bookingService.cancel(id, request));
    }

    @PostMapping("/{id}/confirmation-email")
    @Operation(summary = "Evaluar/disparar confirmación por correo para reserva con usuario")
    public ResponseEntity<BookingConfirmationEmailResponseDTO> sendConfirmationEmail(
            @PathVariable Long id,
            @RequestBody(required = false) BookingConfirmationEmailRequestDTO request
    ) {
        return ResponseEntity.ok(bookingService.sendConfirmationEmail(id, request));
    }
}