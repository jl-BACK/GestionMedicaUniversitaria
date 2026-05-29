package com.universidad.reservas.dto.response;

import lombok.Builder;
import lombok.Data;

@Data @Builder
public class DoctorProductivityResponse {
    private Long doctorId;
    private String doctorName;
    private Long completedAppointments;
}
