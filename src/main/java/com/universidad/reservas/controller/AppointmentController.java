package com.universidad.reservas.controller;

import com.universidad.reservas.dto.request.CancelAppointmentRequest;
import com.universidad.reservas.dto.request.CreateAppointmentRequest;
import com.universidad.reservas.dto.response.AppointmentResponse;
import com.universidad.reservas.service.AppointmentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * Controlador para gestionar las citas médicas.
 */
@RestController
@RequestMapping("/api/appointments")
@RequiredArgsConstructor
public class AppointmentController {

    private final AppointmentService appointmentService;

    /**
     * Crea una nueva cita médica en el sistema.
     *
     * @param request Datos necesarios para la creación de la cita.
     * @return La cita médica creada.
     */
    @PostMapping
    public ResponseEntity<AppointmentResponse> create(@Valid @RequestBody CreateAppointmentRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(appointmentService.create(request));
    }

    /**
     * Busca una cita específica por su identificador único.
     *
     * @param id Identificador de la cita.
     * @return La cita médica encontrada.
     */
    @GetMapping("/{id}")
    public ResponseEntity<AppointmentResponse> findById(@PathVariable Long id) {
        return ResponseEntity.ok(appointmentService.findById(id));
    }

    /**
     * Obtiene el listado completo de todas las citas registradas.
     *
     * @return Lista de todas las citas médicas.
     */
    @GetMapping
    public ResponseEntity<List<AppointmentResponse>> findAll() {
        return ResponseEntity.ok(appointmentService.findAll());
    }

    /**
     * Cambia el estado de una cita a CONFIRMADA.
     *
     * @param id Identificador de la cita a confirmar.
     * @return La cita médica actualizada.
     */
    @PutMapping("/{id}/confirm")
    public ResponseEntity<AppointmentResponse> confirm(@PathVariable Long id) {
        return ResponseEntity.ok(appointmentService.confirm(id));
    }

    /**
     * Cancela una cita médica indicando el motivo de la cancelación.
     *
     * @param id Identificador de la cita a cancelar.
     * @param request Contiene el motivo de la cancelación.
     * @return La cita médica actualizada con estado cancelado.
     */
    @PutMapping("/{id}/cancel")
    public ResponseEntity<AppointmentResponse> cancel(@PathVariable Long id,
                                                       @Valid @RequestBody CancelAppointmentRequest request) {
        return ResponseEntity.ok(appointmentService.cancel(id, request));
    }

    /**
     * Marca una cita como completada y registra observaciones del médico.
     *
     * @param id Identificador de la cita a completar.
     * @param body Mapa opcional que contiene las observaciones.
     * @return La cita médica actualizada con estado completado.
     */
    @PutMapping("/{id}/complete")
    public ResponseEntity<AppointmentResponse> complete(@PathVariable Long id,
                                                         @RequestBody(required = false) Map<String, String> body) {
        String observations = body != null ? body.get("observations") : null;
        return ResponseEntity.ok(appointmentService.complete(id, observations));
    }

    /**
     * Registra que el paciente no se presentó a la cita (No-Show).
     *
     * @param id Identificador de la cita.
     * @return La cita médica actualizada con estado NO_SHOW.
     */
    @PutMapping("/{id}/no-show")
    public ResponseEntity<AppointmentResponse> noShow(@PathVariable Long id) {
        return ResponseEntity.ok(appointmentService.markNoShow(id));
    }

    /**
     * Elimina permanentemente una cita del sistema.
     *
     * @param id Identificador de la cita a eliminar.
     * @return Respuesta vacía con estado 204 No Content.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        appointmentService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
