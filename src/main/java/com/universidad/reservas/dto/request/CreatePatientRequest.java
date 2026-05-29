package com.universidad.reservas.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class CreatePatientRequest {
    @NotBlank(message = "El número de documento es obligatorio")
    private String documentNumber;
    @NotBlank(message = "El nombre completo es obligatorio")
    private String fullName;
    @NotBlank(message = "El email es obligatorio")
    @Email(message = "El email no es válido")
    private String email;
    private String phone;
}
