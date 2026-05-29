package com.universidad.reservas.service;

import com.universidad.reservas.dto.response.DoctorProductivityResponse;
import com.universidad.reservas.dto.response.NoShowPatientResponse;
import com.universidad.reservas.dto.response.OfficeOccupancyResponse;
import java.time.LocalDateTime;
import java.util.List;

public interface ReportService {
    List<OfficeOccupancyResponse> getOfficeOccupancy(LocalDateTime from, LocalDateTime to);
    List<DoctorProductivityResponse> getDoctorProductivity(LocalDateTime from, LocalDateTime to);
    List<NoShowPatientResponse> getNoShowPatients(LocalDateTime from, LocalDateTime to);
}
