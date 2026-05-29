package com.universidad.reservas.mapper;

import com.universidad.reservas.dto.response.AppointmentTypeResponse;
import com.universidad.reservas.entity.AppointmentType;
import org.springframework.stereotype.Component;

@Component
public class AppointmentTypeMapper {
    public AppointmentTypeResponse toResponse(AppointmentType at) {
        return AppointmentTypeResponse.builder()
                .id(at.getId())
                .name(at.getName())
                .durationMinutes(at.getDurationMinutes())
                .description(at.getDescription())
                .build();
    }
}
