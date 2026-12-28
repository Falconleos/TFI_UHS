package com.proyectoGraduacionV20.backend.controller;

import com.proyectoGraduacionV20.backend.dto.request.AccountAdjustmentRequestDTO;
import com.proyectoGraduacionV20.backend.dto.response.AccountResponseDTO;
import com.proyectoGraduacionV20.backend.enums.AccountState;
import com.proyectoGraduacionV20.backend.mapper.AccountMapper;
import com.proyectoGraduacionV20.backend.service.AccountService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/accounts")
@Tag(name = "Accounts", description = "Gestión de cuentas corrientes, ajustes, snapshots y estados")
public class AccountController {

    private final AccountService accountService;
    private final AccountMapper accountMapper;

    public AccountController(AccountService accountService, AccountMapper accountMapper) {
        this.accountService = accountService;
        this.accountMapper = accountMapper;
    }

    @PostMapping("/booking/{bookingId}")
    @Operation(summary = "Crear cuenta corriente para una reserva con usuario vinculado")
    public ResponseEntity<AccountResponseDTO> createForBooking(@PathVariable Long bookingId) {
        AccountResponseDTO created = accountMapper.toResponseDto(accountService.createForBooking(bookingId));
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @GetMapping("/{accountId}")
    @Operation(summary = "Obtener cuenta detallada por ID")
    public ResponseEntity<AccountResponseDTO> findById(@PathVariable Long accountId) {
        return ResponseEntity.ok(accountMapper.toResponseDto(accountService.findById(accountId)));
    }

    @GetMapping("/booking/{bookingId}")
    @Operation(summary = "Obtener cuenta por ID de reserva")
    public ResponseEntity<AccountResponseDTO> findByBookingId(@PathVariable Long bookingId) {
        return ResponseEntity.ok(accountMapper.toResponseDto(accountService.findByBookingId(bookingId)));
    }

    @GetMapping("/qr/{qrBooking}")
    @Operation(summary = "Obtener cuenta por código QR de reserva")
    public ResponseEntity<AccountResponseDTO> findByQrBooking(@PathVariable String qrBooking) {
        return ResponseEntity.ok(accountMapper.toResponseDto(accountService.findByQrBooking(qrBooking)));
    }

    @GetMapping("/user/{userId}")
    @Operation(summary = "Listar cuentas de un huésped")
    public ResponseEntity<List<AccountResponseDTO>> findByUserId(@PathVariable Long userId) {
        return ResponseEntity.ok(accountMapper.toResponseDtoList(accountService.findByUserId(userId)));
    }

    @GetMapping
    @Operation(summary = "Listar cuentas filtradas por estado")
    public ResponseEntity<List<AccountResponseDTO>> findByState(@RequestParam AccountState state) {
        return ResponseEntity.ok(accountMapper.toResponseDtoList(accountService.findByState(state)));
    }

    @PostMapping("/{accountId}/recalculate")
    @Operation(summary = "Recalcular saldos y estado de la cuenta")
    public ResponseEntity<AccountResponseDTO> recalculate(@PathVariable Long accountId) {
        return ResponseEntity.ok(accountMapper.toResponseDto(accountService.recalculate(accountId)));
    }

    @PostMapping("/{accountId}/adjustments")
    @Operation(summary = "Aplicar un ajuste manual (porcentaje y/o monto fijo)")
    public ResponseEntity<AccountResponseDTO> applyManualAdjustment(
            @PathVariable Long accountId,
            @Valid @RequestBody AccountAdjustmentRequestDTO request
    ) {
        AccountResponseDTO updated = accountMapper.toResponseDto(
                accountService.applyManualAdjustment(
                        accountId,
                        request.getTaxOrDiscountId(),
                        request.getCode(),
                        request.getDescription(),
                        request.getPercentage(),
                        request.getFixedAmount()
                )
        );
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{accountId}/adjustments/{adjustmentId}")
    @Operation(summary = "Eliminar un ajuste manual y recalcular cuenta")
    public ResponseEntity<AccountResponseDTO> removeManualAdjustment(
            @PathVariable Long accountId,
            @PathVariable Long adjustmentId
    ) {
        return ResponseEntity.ok(accountMapper.toResponseDto(
                accountService.removeManualAdjustment(accountId, adjustmentId)
        ));
    }

    @PostMapping("/{accountId}/sync-services")
    @Operation(summary = "Sincronizar snapshots de servicios/consumos con la cuenta")
    public ResponseEntity<AccountResponseDTO> syncServiceSnapshots(@PathVariable Long accountId) {
        return ResponseEntity.ok(accountMapper.toResponseDto(accountService.syncServiceSnapshots(accountId)));
    }

    @PatchMapping("/{accountId}/state")
    @Operation(summary = "Transicionar estado de la cuenta (OPEN, PAID, CANCELLED, REFUNDED)")
    public ResponseEntity<AccountResponseDTO> transitionState(
            @PathVariable Long accountId,
            @RequestParam AccountState targetState
    ) {
        return ResponseEntity.ok(accountMapper.toResponseDto(
                accountService.transitionState(accountId, targetState)
        ));
    }
}