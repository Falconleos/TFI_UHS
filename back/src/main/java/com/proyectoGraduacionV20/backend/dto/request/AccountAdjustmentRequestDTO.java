package com.proyectoGraduacionV20.backend.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AccountAdjustmentRequestDTO {

    private Long taxOrDiscountId;

    @Size(max = 40)
    private String code;

    @Size(max = 150)
    private String description;

    @DecimalMin(value = "-100.00", message = "Percentage cannot be less than -100")
    private BigDecimal percentage;

    private BigDecimal fixedAmount;
}