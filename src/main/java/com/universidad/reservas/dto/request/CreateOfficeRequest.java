package com.universidad.reservas.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class CreateOfficeRequest {
    @NotBlank(message = "El número de consultorio es obligatorio")
    private String number;
    @NotBlank(message = "La ubicación es obligatoria")
    private String location;
    private String description;
}
