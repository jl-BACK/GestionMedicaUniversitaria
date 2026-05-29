package com.universidad.reservas.dto.request;

import com.universidad.reservas.entity.enums.PatientStatus;
import jakarta.validation.constraints.Email;
import lombok.Data;

@Data
public class UpdatePatientRequest {
    private String fullName;
    @Email(message = "El email no es válido")
    private String email;
    private String phone;
    private PatientStatus status;
}
