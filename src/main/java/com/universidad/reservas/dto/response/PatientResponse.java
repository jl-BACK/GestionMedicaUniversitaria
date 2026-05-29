package com.universidad.reservas.dto.response;

import com.universidad.reservas.entity.enums.PatientStatus;
import lombok.Builder;
import lombok.Data;
import java.time.LocalDateTime;

@Data @Builder
public class PatientResponse {
    private Long id;
    private String documentNumber;
    private String fullName;
    private String email;
    private String phone;
    private PatientStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
