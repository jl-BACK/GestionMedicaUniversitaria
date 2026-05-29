package com.universidad.reservas.dto.request;

import com.universidad.reservas.entity.enums.OfficeStatus;
import lombok.Data;

@Data
public class UpdateOfficeRequest {
    private String location;
    private String description;
    private OfficeStatus status;
}
