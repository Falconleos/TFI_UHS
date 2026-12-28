package com.proyectoGraduacionV20.backend.dto.response;

import com.proyectoGraduacionV20.backend.enums.NotificationEventType;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class NotificationDispatchResponseDTO {

    private Long logId;
    private NotificationEventType eventType;
    private String recipientEmail;
    private String status;
    private boolean hasImage;
    private boolean inlineImage;
    private LocalDateTime processedAt;
}