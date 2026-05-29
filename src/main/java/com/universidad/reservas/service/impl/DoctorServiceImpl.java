package com.universidad.reservas.service.impl;

import com.universidad.reservas.dto.request.CreateDoctorRequest;
import com.universidad.reservas.dto.request.UpdateDoctorRequest;
import com.universidad.reservas.dto.response.DoctorResponse;
import com.universidad.reservas.entity.Doctor;
import com.universidad.reservas.entity.Specialty;
import com.universidad.reservas.exception.ConflictException;
import com.universidad.reservas.exception.ResourceNotFoundException;
import com.universidad.reservas.mapper.DoctorMapper;
import com.universidad.reservas.repository.DoctorRepository;
import com.universidad.reservas.repository.SpecialtyRepository;
import com.universidad.reservas.service.DoctorService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class DoctorServiceImpl implements DoctorService {

    private final DoctorRepository doctorRepository;
    private final SpecialtyRepository specialtyRepository;
    private final DoctorMapper doctorMapper;

    /**
     * Registra un nuevo doctor validando que la licencia y el email no estén duplicados.
     */
    @Override
    public DoctorResponse create(CreateDoctorRequest request) {
        if (doctorRepository.existsByLicenseNumber(request.getLicenseNumber())) {
            throw new ConflictException("Ya existe un doctor con la licencia: " + request.getLicenseNumber());
        }
        if (doctorRepository.existsByEmail(request.getEmail())) {
            throw new ConflictException("Ya existe un doctor con el email: " + request.getEmail());
        }
        Specialty specialty = specialtyRepository.findById(request.getSpecialtyId())
                .orElseThrow(() -> new ResourceNotFoundException("Especialidad", request.getSpecialtyId()));
        Doctor doctor = Doctor.builder()
                .licenseNumber(request.getLicenseNumber())
                .fullName(request.getFullName())
                .email(request.getEmail())
                .phone(request.getPhone())
                .specialty(specialty)
                .build();
        return doctorMapper.toResponse(doctorRepository.save(doctor));
    }

    /**
     * Busca un doctor por su ID y lo devuelve convertido a respuesta DTO.
     */
    @Override
    @Transactional(readOnly = true)
    public DoctorResponse findById(Long id) {
        return doctorMapper.toResponse(getOrThrow(id));
    }

    /**
     * Obtiene la lista de todos los especialistas registrados.
     */
    @Override
    @Transactional(readOnly = true)
    public List<DoctorResponse> findAll() {
        return doctorRepository.findAll().stream().map(doctorMapper::toResponse).toList();
    }

    /**
     * Actualiza selectivamente los campos de un doctor y valida unicidad de email.
     */
    @Override
    public DoctorResponse update(Long id, UpdateDoctorRequest request) {
        Doctor doctor = getOrThrow(id);
        if (request.getFullName() != null) doctor.setFullName(request.getFullName());
        if (request.getEmail() != null) {
            if (!doctor.getEmail().equals(request.getEmail()) && doctorRepository.existsByEmail(request.getEmail())) {
                throw new ConflictException("Ya existe un doctor con el email: " + request.getEmail());
            }
            doctor.setEmail(request.getEmail());
        }
        if (request.getPhone() != null) doctor.setPhone(request.getPhone());
        if (request.getSpecialtyId() != null) {
            Specialty specialty = specialtyRepository.findById(request.getSpecialtyId())
                    .orElseThrow(() -> new ResourceNotFoundException("Especialidad", request.getSpecialtyId()));
            doctor.setSpecialty(specialty);
        }
        if (request.getStatus() != null) doctor.setStatus(request.getStatus());
        return doctorMapper.toResponse(doctorRepository.save(doctor));
    }

    /**
     * Método auxiliar para obtener la entidad Doctor o lanzar excepción 404.
     */
    private Doctor getOrThrow(Long id) {
        return doctorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Doctor", id));
    }

    /**
     * Elimina un doctor del sistema por su ID, validando que no tenga citas asociadas.
     */
    @Override
    public void delete(Long id) {
        Doctor doctor = doctorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Doctor", id));

        // Prevent deleting if doctor has appointments
        if (doctor.getAppointments() != null && !doctor.getAppointments().isEmpty()) {
            throw new ConflictException("No se puede eliminar el doctor porque tiene citas asociadas.");
        }

        doctorRepository.delete(doctor);
    }
}
