package com.universidad.reservas.dto.response;

import com.universidad.reservas.entity.enums.OfficeStatus;
import lombok.Builder;
import lombok.Data;

@Data @Builder
public class OfficeResponse {
    private Long id;
    private String number;
    private String location;
    private String description;
    private OfficeStatus status;
}
