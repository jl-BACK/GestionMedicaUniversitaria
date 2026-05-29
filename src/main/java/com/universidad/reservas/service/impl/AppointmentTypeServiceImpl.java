package com.universidad.reservas.service.impl;

import com.universidad.reservas.dto.request.CreateAppointmentTypeRequest;
import com.universidad.reservas.dto.response.AppointmentTypeResponse;
import com.universidad.reservas.entity.AppointmentType;
import com.universidad.reservas.exception.ConflictException;
import com.universidad.reservas.mapper.AppointmentTypeMapper;
import com.universidad.reservas.repository.AppointmentTypeRepository;
import com.universidad.reservas.service.AppointmentTypeService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class AppointmentTypeServiceImpl implements AppointmentTypeService {

    private final AppointmentTypeRepository appointmentTypeRepository;
    private final AppointmentTypeMapper appointmentTypeMapper;

    /**
     * Crea un nuevo tipo de cita asegurando que el nombre sea único en el sistema.
     */
    @Override
    public AppointmentTypeResponse create(CreateAppointmentTypeRequest request) {
        if (appointmentTypeRepository.existsByName(request.getName())) {
            throw new ConflictException("Ya existe un tipo de cita con el nombre: " + request.getName());
        }
        AppointmentType type = AppointmentType.builder()
                .name(request.getName())
                .durationMinutes(request.getDurationMinutes())
                .description(request.getDescription())
                .build();
        return appointmentTypeMapper.toResponse(appointmentTypeRepository.save(type));
    }

    /**
     * Retorna todos los tipos de citas registrados actualmente.
     */
    @Override
    @Transactional(readOnly = true)
    public List<AppointmentTypeResponse> findAll() {
        return appointmentTypeRepository.findAll().stream().map(appointmentTypeMapper::toResponse).toList();
    }
}
