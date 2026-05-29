package com.universidad.reservas.dto.response;

import com.universidad.reservas.entity.enums.AppointmentStatus;
import lombok.Builder;
import lombok.Data;
import java.time.LocalDateTime;

@Data @Builder
public class AppointmentResponse {
    private Long id;
    private PatientResponse patient;
    private DoctorResponse doctor;
    private OfficeResponse office;
    private AppointmentTypeResponse appointmentType;
    private LocalDateTime startAt;
    private LocalDateTime endAt;
    private AppointmentStatus status;
    private String cancellationReason;
    private String observations;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
