package com.universidad.reservas.service;

import com.universidad.reservas.dto.request.CreateDoctorRequest;
import com.universidad.reservas.dto.request.UpdateDoctorRequest;
import com.universidad.reservas.dto.response.DoctorResponse;
import java.util.List;

public interface DoctorService {
    DoctorResponse create(CreateDoctorRequest request);
    DoctorResponse findById(Long id);
    List<DoctorResponse> findAll();
    DoctorResponse update(Long id, UpdateDoctorRequest request);
    void delete(Long id);
}
