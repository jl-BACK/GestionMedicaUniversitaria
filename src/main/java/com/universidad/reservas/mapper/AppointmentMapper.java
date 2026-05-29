package com.universidad.reservas.mapper;

import com.universidad.reservas.dto.response.AppointmentResponse;
import com.universidad.reservas.entity.Appointment;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class AppointmentMapper {
    private final PatientMapper patientMapper;
    private final DoctorMapper doctorMapper;
    private final OfficeMapper officeMapper;
    private final AppointmentTypeMapper appointmentTypeMapper;

    public AppointmentResponse toResponse(Appointment a) {
        return AppointmentResponse.builder()
                .id(a.getId())
                .patient(patientMapper.toResponse(a.getPatient()))
                .doctor(doctorMapper.toResponse(a.getDoctor()))
                .office(officeMapper.toResponse(a.getOffice()))
                .appointmentType(appointmentTypeMapper.toResponse(a.getAppointmentType()))
                .startAt(a.getStartAt())
                .endAt(a.getEndAt())
                .status(a.getStatus())
                .cancellationReason(a.getCancellationReason())
                .observations(a.getObservations())
                .createdAt(a.getCreatedAt())
                .updatedAt(a.getUpdatedAt())
                .build();
    }
}
