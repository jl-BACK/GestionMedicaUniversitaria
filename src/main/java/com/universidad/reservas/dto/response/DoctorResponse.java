package com.universidad.reservas.dto.response;

import com.universidad.reservas.entity.enums.PatientStatus;
import lombok.Builder;
import lombok.Data;
import java.time.LocalDateTime;

@Data @Builder
public class DoctorResponse {
    private Long id;
    private String licenseNumber;
    private String fullName;
    private String email;
    private String phone;
    private SpecialtyResponse specialty;
    private PatientStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
