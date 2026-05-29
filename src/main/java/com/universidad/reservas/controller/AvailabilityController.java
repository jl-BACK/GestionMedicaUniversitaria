package com.universidad.reservas.controller;

import com.universidad.reservas.dto.response.AvailabilitySlotResponse;
import com.universidad.reservas.service.AvailabilityService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

/**
 * Controlador para consultar la disponibilidad de los doctores.
 */
@RestController
@RequestMapping("/api/availability")
@RequiredArgsConstructor
public class AvailabilityController {

    private final AvailabilityService availabilityService;

    /**
     * Consulta los horarios disponibles de un doctor para una fecha y tipo de cita específicos.
     *
     * @param doctorId Identificador del doctor.
     * @param date Fecha para la cual se consulta la disponibilidad.
     * @param appointmentTypeId Identificador del tipo de cita para calcular la duración.
     * @return Lista de intervalos de tiempo disponibles.
     */
    @GetMapping("/doctors/{doctorId}")
    public ResponseEntity<List<AvailabilitySlotResponse>> getAvailableSlots(
            @PathVariable Long doctorId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam Long appointmentTypeId) {
        return ResponseEntity.ok(availabilityService.getAvailableSlots(doctorId, date, appointmentTypeId));
    }
}
