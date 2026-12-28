package com.proyectoGraduacionV20.backend.dto.response;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ItemResponseDTO {

    private Long id;
    private String description;
    private Integer quantity;
    private Double unitPrice;
    private Boolean isService;
    private boolean active;
    private byte[] image;
}