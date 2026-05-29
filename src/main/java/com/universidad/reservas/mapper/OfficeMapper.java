package com.universidad.reservas.mapper;

import com.universidad.reservas.dto.response.OfficeResponse;
import com.universidad.reservas.entity.Office;
import org.springframework.stereotype.Component;

@Component
public class OfficeMapper {
    public OfficeResponse toResponse(Office o) {
        return OfficeResponse.builder()
                .id(o.getId())
                .number(o.getNumber())
                .location(o.getLocation())
                .description(o.getDescription())
                .status(o.getStatus())
                .build();
    }
}
