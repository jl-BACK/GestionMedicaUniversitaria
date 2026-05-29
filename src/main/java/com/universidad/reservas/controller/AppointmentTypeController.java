package com.universidad.reservas.controller;

import com.universidad.reservas.dto.request.CreateAppointmentTypeRequest;
import com.universidad.reservas.dto.response.AppointmentTypeResponse;
import com.universidad.reservas.service.AppointmentTypeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controlador para gestionar los tipos de citas médicas.
 */
@RestController
@RequestMapping("/api/appointment-types")
@RequiredArgsConstructor
public class AppointmentTypeController {

    private final AppointmentTypeService appointmentTypeService;

    /**
     * Registra un nuevo tipo de cita médica (ej. Medicina General, Odontología).
     *
     * @param request Datos del nuevo tipo de cita.
     * @return El tipo de cita médica creado.
     */
    @PostMapping
    public ResponseEntity<AppointmentTypeResponse> create(@Valid @RequestBody CreateAppointmentTypeRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(appointmentTypeService.create(request));
    }

    /**
     * Devuelve el listado de todos los tipos de citas disponibles.
     *
     * @return Lista de tipos de citas médicas.
     */
    @GetMapping
    public ResponseEntity<List<AppointmentTypeResponse>> findAll() {
        return ResponseEntity.ok(appointmentTypeService.findAll());
    }
}
