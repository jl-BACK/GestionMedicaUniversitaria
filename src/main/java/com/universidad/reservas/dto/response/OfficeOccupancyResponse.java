package com.universidad.reservas.dto.response;

import lombok.Builder;
import lombok.Data;

@Data @Builder
public class OfficeOccupancyResponse {
    private Long officeId;
    private String officeNumber;
    private Long totalAppointments;
}
