package com.universidad.reservas.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class CreateSpecialtyRequest {
    @NotBlank(message = "El nombre es obligatorio")
    private String name;
    private String description;
}
