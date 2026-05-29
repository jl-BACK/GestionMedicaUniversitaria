package com.universidad.reservas.service.impl;

import com.universidad.reservas.dto.request.CreateOfficeRequest;
import com.universidad.reservas.dto.request.UpdateOfficeRequest;
import com.universidad.reservas.dto.response.OfficeResponse;
import com.universidad.reservas.entity.Office;
import com.universidad.reservas.exception.ConflictException;
import com.universidad.reservas.exception.ResourceNotFoundException;
import com.universidad.reservas.mapper.OfficeMapper;
import com.universidad.reservas.repository.OfficeRepository;
import com.universidad.reservas.service.OfficeService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class OfficeServiceImpl implements OfficeService {

    private final OfficeRepository officeRepository;
    private final OfficeMapper officeMapper;

    /**
     * Crea un consultorio nuevo verificando que el número identificador no exista.
     */
    @Override
    public OfficeResponse create(CreateOfficeRequest request) {
        if (officeRepository.existsByNumber(request.getNumber())) {
            throw new ConflictException("Ya existe un consultorio con el número: " + request.getNumber());
        }
        Office office = Office.builder()
                .number(request.getNumber())
                .location(request.getLocation())
                .description(request.getDescription())
                .build();
        return officeMapper.toResponse(officeRepository.save(office));
    }

    /**
     * Retorna todos los consultorios físicos mapeados a DTO.
     */
    @Override
    @Transactional(readOnly = true)
    public List<OfficeResponse> findAll() {
        return officeRepository.findAll().stream().map(officeMapper::toResponse).toList();
    }

    /**
     * Modifica los datos o el estado (Activo/Inactivo) de un consultorio.
     */
    @Override
    public OfficeResponse update(Long id, UpdateOfficeRequest request) {
        Office office = officeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Consultorio", id));
        if (request.getLocation() != null) office.setLocation(request.getLocation());
        if (request.getDescription() != null) office.setDescription(request.getDescription());
        if (request.getStatus() != null) office.setStatus(request.getStatus());
        return officeMapper.toResponse(officeRepository.save(office));
    }

    /**
     * Elimina un consultorio del sistema por su ID, validando que no tenga citas asociadas.
     */
    @Override
    public void delete(Long id) {
        Office office = officeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Consultorio", id));

        if (office.getAppointments() != null && !office.getAppointments().isEmpty()) {
            throw new ConflictException("No se puede eliminar el consultorio porque tiene citas asociadas.");
        }

        officeRepository.delete(office);
    }
}
