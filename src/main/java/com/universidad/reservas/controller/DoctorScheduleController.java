package com.universidad.reservas.controller;

import com.universidad.reservas.dto.request.CreateDoctorScheduleRequest;
import com.universidad.reservas.dto.response.DoctorScheduleResponse;
import com.universidad.reservas.service.DoctorScheduleService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controlador para gestionar los horarios de atención de los doctores.
 */
@RestController
@RequestMapping("/api/doctors/{doctorId}/schedules")
@RequiredArgsConstructor
public class DoctorScheduleController {

    private final DoctorScheduleService doctorScheduleService;

    /**
     * Define el horario de atención para un médico específico.
     *
     * @param doctorId Identificador del doctor.
     * @param request Datos del nuevo horario (día, hora inicio, hora fin).
     * @return El horario de atención creado.
     */
    @PostMapping
    public ResponseEntity<DoctorScheduleResponse> create(@PathVariable Long doctorId,
                                                          @Valid @RequestBody CreateDoctorScheduleRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(doctorScheduleService.create(doctorId, request));
    }

    /**
     * Consulta los horarios configurados para un doctor en particular.
     *
     * @param doctorId Identificador del doctor.
     * @return Lista de horarios de atención configurados para el doctor.
     */
    @GetMapping
    public ResponseEntity<List<DoctorScheduleResponse>> findByDoctorId(@PathVariable Long doctorId) {
        return ResponseEntity.ok(doctorScheduleService.findByDoctorId(doctorId));
    }
}
