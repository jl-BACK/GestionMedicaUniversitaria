package com.universidad.reservas.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CreateDoctorRequest {
    @NotBlank(message = "El número de licencia es obligatorio")
    private String licenseNumber;
    @NotBlank(message = "El nombre completo es obligatorio")
    private String fullName;
    @NotBlank(message = "El email es obligatorio")
    @Email(message = "El email no es válido")
    private String email;
    private String phone;
    @NotNull(message = "La especialidad es obligatoria")
    private Long specialtyId;
}
