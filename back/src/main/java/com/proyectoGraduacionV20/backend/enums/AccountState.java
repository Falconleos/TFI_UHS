package com.proyectoGraduacionV20.backend.enums;

public enum AccountState {
    OPEN,      // Cuenta abierta con pagos pendientes o parciales
    PAID,      // Cuenta totalmente pagada
    CANCELLED, // Reserva cancelada sin devolución (ej. penalización total)
    REFUNDED   // Reserva cancelada y se emitió Nota de Crédito
}