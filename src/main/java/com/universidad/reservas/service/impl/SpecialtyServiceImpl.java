package com.universidad.reservas.service.impl;

import com.universidad.reservas.dto.request.CreateSpecialtyRequest;
import com.universidad.reservas.dto.response.SpecialtyResponse;
import com.universidad.reservas.entity.Specialty;
import com.universidad.reservas.exception.ConflictException;
import com.universidad.reservas.exception.ResourceNotFoundException;
import com.universidad.reservas.mapper.SpecialtyMapper;
import com.universidad.reservas.repository.SpecialtyRepository;
import com.universidad.reservas.service.SpecialtyService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class SpecialtyServiceImpl implements SpecialtyService {

    private final SpecialtyRepository specialtyRepository;
    private final SpecialtyMapper specialtyMapper;

    /**
     * Registra una nueva rama médica (especialidad) validando que el nombre sea único.
     */
    @Override
    public SpecialtyResponse create(CreateSpecialtyRequest request) {
        if (specialtyRepository.existsByName(request.getName())) {
            throw new ConflictException("Ya existe una especialidad con el nombre: " + request.getName());
        }
        Specialty specialty = Specialty.builder()
                .name(request.getName())
                .description(request.getDescription())
                .build();
        return specialtyMapper.toResponse(specialtyRepository.save(specialty));
    }

    /**
     * Recupera todas las especialidades disponibles en el catálogo universitario.
     */
    @Override
    @Transactional(readOnly = true)
    public List<SpecialtyResponse> findAll() {
        return specialtyRepository.findAll().stream().map(specialtyMapper::toResponse).toList();
    }

    /**
     * Actualiza la información de una especialidad médica existente.
     */
    @Override
    public SpecialtyResponse update(Long id, CreateSpecialtyRequest request) {
        Specialty specialty = specialtyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Especialidad", id));
        
        if (request.getName() != null) {
            if (!specialty.getName().equals(request.getName()) && specialtyRepository.existsByName(request.getName())) {
                throw new ConflictException("Ya existe una especialidad con el nombre: " + request.getName());
            }
            specialty.setName(request.getName());
        }
        if (request.getDescription() != null) specialty.setDescription(request.getDescription());
        
        return specialtyMapper.toResponse(specialtyRepository.save(specialty));
    }

    /**
     * Elimina una especialidad médica del catálogo por su ID, validando que no tenga doctores asociados.
     */
    @Override
    public void delete(Long id) {
        Specialty specialty = specialtyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Especialidad", id));

        // Prevent deleting specialties that have associated doctors
        if (specialty.getDoctors() != null && !specialty.getDoctors().isEmpty()) {
            throw new ConflictException("No se puede eliminar la especialidad porque tiene doctores asociados.");
        }

        specialtyRepository.delete(specialty);
    }
}
