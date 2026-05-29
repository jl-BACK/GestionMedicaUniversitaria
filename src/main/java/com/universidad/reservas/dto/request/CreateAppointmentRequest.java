package com.universidad.reservas.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.time.LocalDateTime;

@Data
public class CreateAppointmentRequest {
    @NotNull(message = "El paciente es obligatorio")
    private Long patientId;
    @NotNull(message = "El doctor es obligatorio")
    private Long doctorId;
    @NotNull(message = "El consultorio es obligatorio")
    private Long officeId;
    @NotNull(message = "El tipo de cita es obligatorio")
    private Long appointmentTypeId;
    @NotNull(message = "La fecha y hora de inicio es obligatoria")
    private LocalDateTime startAt;
}
