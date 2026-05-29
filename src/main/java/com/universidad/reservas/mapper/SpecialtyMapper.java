package com.universidad.reservas.mapper;

import com.universidad.reservas.dto.response.SpecialtyResponse;
import com.universidad.reservas.entity.Specialty;
import org.springframework.stereotype.Component;

@Component
public class SpecialtyMapper {
    public SpecialtyResponse toResponse(Specialty s) {
        return SpecialtyResponse.builder()
                .id(s.getId())
                .name(s.getName())
                .description(s.getDescription())
                .build();
    }
}
