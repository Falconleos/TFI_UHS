package com.proyectoGraduacionV20.backend.dto.request;

import com.proyectoGraduacionV20.backend.enums.NotificationEventType;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.util.Map;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class NotificationDispatchRequestDTO {

    @NotNull(message = "Event type is required")
    private NotificationEventType eventType;

    @NotBlank(message = "Recipient email is required")
    @Email(message = "Invalid recipient email format")
    private String recipientEmail;

    private String recipientName;

    // Clave para evitar duplicados (ej. "BOOKING_CREATED:42")
    private String idempotencyKey;

    // Datos variables para la plantilla (bookingId, amount, reason, etc.)
    private Map<String, Object> variables;

    // Imagen opcional (Base64 sin prefijo "data:image/...;base64,")
    private String imageBase64;

    // Ej: "promo.jpg", "qr-reserva.png"
    private String imageFileName;

    // Ej: "image/jpeg", "image/png", "image/webp"
    private String imageContentType;

    // true = embebida en el cuerpo HTML (cid:promoImage); false = adjunto clásico
    @Builder.Default
    private boolean inlineImage = false;

    // Content-ID opcional si inlineImage = true (default: "notificationImage")
    private String imageContentId;
}