package com.universidad.reservas.mapper;

import com.universidad.reservas.dto.response.DoctorScheduleResponse;
import com.universidad.reservas.entity.DoctorSchedule;
import org.springframework.stereotype.Component;

@Component
public class DoctorScheduleMapper {
    public DoctorScheduleResponse toResponse(DoctorSchedule ds) {
        return DoctorScheduleResponse.builder()
                .id(ds.getId())
                .doctorId(ds.getDoctor().getId())
                .doctorName(ds.getDoctor().getFullName())
                .dayOfWeek(ds.getDayOfWeek())
                .startTime(ds.getStartTime())
                .endTime(ds.getEndTime())
                .build();
    }
}
