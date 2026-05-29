package com.universidad.reservas.service;

import com.universidad.reservas.dto.request.CreateDoctorScheduleRequest;
import com.universidad.reservas.dto.response.DoctorScheduleResponse;
import java.util.List;

public interface DoctorScheduleService {
    DoctorScheduleResponse create(Long doctorId, CreateDoctorScheduleRequest request);
    List<DoctorScheduleResponse> findByDoctorId(Long doctorId);
}
