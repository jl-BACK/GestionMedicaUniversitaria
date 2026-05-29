package com.universidad.reservas.service.impl;

import com.universidad.reservas.dto.request.CreatePatientRequest;
import com.universidad.reservas.dto.request.UpdatePatientRequest;
import com.universidad.reservas.dto.response.PatientResponse;
import com.universidad.reservas.entity.Patient;
import com.universidad.reservas.exception.ConflictException;
import com.universidad.reservas.exception.ResourceNotFoundException;
import com.universidad.reservas.mapper.PatientMapper;
import com.universidad.reservas.repository.PatientRepository;
import com.universidad.reservas.service.PatientService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class PatientServiceImpl implements PatientService {

    private final PatientRepository patientRepository;
    private final PatientMapper patientMapper;

    /**
     * Crea un nuevo paciente validando la unicidad del documento y email.
     */
    @Override
    public PatientResponse create(CreatePatientRequest request) {
        if (patientRepository.existsByDocumentNumber(request.getDocumentNumber())) {
            throw new ConflictException("Ya existe un paciente con el documento: " + request.getDocumentNumber());
        }
        if (patientRepository.existsByEmail(request.getEmail())) {
            throw new ConflictException("Ya existe un paciente con el email: " + request.getEmail());
        }
        Patient patient = Patient.builder()
                .documentNumber(request.getDocumentNumber())
                .fullName(request.getFullName())
                .email(request.getEmail())
                .phone(request.getPhone())
                .build();
        return patientMapper.toResponse(patientRepository.save(patient));
    }

    /**
     * Busca un paciente específico por su identificador único.
     */
    @Override
    @Transactional(readOnly = true)
    public PatientResponse findById(Long id) {
        return patientMapper.toResponse(getOrThrow(id));
    }

    /**
     * Obtiene el listado completo de pacientes registrados.
     */
    @Override
    @Transactional(readOnly = true)
    public List<PatientResponse> findAll() {
        return patientRepository.findAll().stream().map(patientMapper::toResponse).toList();
    }

    /**
     * Actualiza los datos de un paciente y valida que el nuevo email no esté en uso.
     */
    @Override
    public PatientResponse update(Long id, UpdatePatientRequest request) {
        Patient patient = getOrThrow(id);
        if (request.getFullName() != null) patient.setFullName(request.getFullName());
        if (request.getEmail() != null) {
            if (!patient.getEmail().equals(request.getEmail()) && patientRepository.existsByEmail(request.getEmail())) {
                throw new ConflictException("Ya existe un paciente con el email: " + request.getEmail());
            }
            patient.setEmail(request.getEmail());
        }
        if (request.getPhone() != null) patient.setPhone(request.getPhone());
        if (request.getStatus() != null) patient.setStatus(request.getStatus());
        return patientMapper.toResponse(patientRepository.save(patient));
    }

    /**
     * Método auxiliar para buscar paciente o lanzar excepción de no encontrado.
     */
    private Patient getOrThrow(Long id) {
        return patientRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Paciente", id));
    }

    /**
     * Elimina un paciente del sistema por su ID, validando que no tenga citas asociadas.
     */
    @Override
    public void delete(Long id) {
        Patient patient = patientRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Paciente", id));

        if (patient.getAppointments() != null && !patient.getAppointments().isEmpty()) {
            throw new ConflictException("No se puede eliminar el paciente porque tiene citas asociadas.");
        }

        patientRepository.delete(patient);
    }
}
