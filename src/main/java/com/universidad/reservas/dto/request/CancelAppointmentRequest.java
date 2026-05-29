package com.universidad.reservas.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class CancelAppointmentRequest {
    @NotBlank(message = "El motivo de cancelación es obligatorio")
    private String cancellationReason;
}
