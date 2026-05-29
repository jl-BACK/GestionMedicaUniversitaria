package com.universidad.reservas.service.impl;

import com.universidad.reservas.dto.response.DoctorProductivityResponse;
import com.universidad.reservas.dto.response.NoShowPatientResponse;
import com.universidad.reservas.dto.response.OfficeOccupancyResponse;
import com.universidad.reservas.repository.AppointmentRepository;
import com.universidad.reservas.service.ReportService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ReportServiceImpl implements ReportService {

    private final AppointmentRepository appointmentRepository;

    /**
     * Calcula el número de citas atendidas por cada consultorio en el periodo indicado.
     */
    @Override
    public List<OfficeOccupancyResponse> getOfficeOccupancy(LocalDateTime from, LocalDateTime to) {
        return appointmentRepository.calculateOfficeOccupancy(from, to).stream()
                .map(row -> OfficeOccupancyResponse.builder()
                        .officeId((Long) row[0])
                        .officeNumber((String) row[1])
                        .totalAppointments((Long) row[2])
                        .build())
                .toList();
    }

    /**
     * Calcula el total de citas completadas exitosamente por cada médico especialista.
     */
    @Override
    public List<DoctorProductivityResponse> getDoctorProductivity(LocalDateTime from, LocalDateTime to) {
        return appointmentRepository.findDoctorProductivity(from, to).stream()
                .map(row -> DoctorProductivityResponse.builder()
                        .doctorId((Long) row[0])
                        .doctorName((String) row[1])
                        .completedAppointments((Long) row[2])
                        .build())
                .toList();
    }

    /**
     * Obtiene el listado de pacientes con mayor índice de inasistencia (No-Show).
     */
    @Override
    public List<NoShowPatientResponse> getNoShowPatients(LocalDateTime from, LocalDateTime to) {
        return appointmentRepository.findNoShowPatients(from, to).stream()
                .map(row -> NoShowPatientResponse.builder()
                        .patientId((Long) row[0])
                        .patientName((String) row[1])
                        .noShowCount((Long) row[2])
                        .build())
                .toList();
    }
}
