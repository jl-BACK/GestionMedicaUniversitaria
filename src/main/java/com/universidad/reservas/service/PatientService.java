package com.universidad.reservas.service;

import com.universidad.reservas.dto.request.CreatePatientRequest;
import com.universidad.reservas.dto.request.UpdatePatientRequest;
import com.universidad.reservas.dto.response.PatientResponse;
import java.util.List;

public interface PatientService {
    PatientResponse create(CreatePatientRequest request);
    PatientResponse findById(Long id);
    List<PatientResponse> findAll();
    PatientResponse update(Long id, UpdatePatientRequest request);
    void delete(Long id);
}
