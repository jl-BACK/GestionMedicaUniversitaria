package com.universidad.reservas.controller;

import com.universidad.reservas.dto.request.CreateDoctorRequest;
import com.universidad.reservas.dto.request.UpdateDoctorRequest;
import com.universidad.reservas.dto.response.DoctorResponse;
import com.universidad.reservas.service.DoctorService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controlador para gestionar la información de los doctores.
 */
@RestController
@RequestMapping("/api/doctors")
@RequiredArgsConstructor
public class DoctorController {

    private final DoctorService doctorService;

    /**
     * Registra un nuevo médico especialista en el sistema.
     *
     * @param request Datos del nuevo doctor.
     * @return El doctor registrado.
     */
    @PostMapping
    public ResponseEntity<DoctorResponse> create(@Valid @RequestBody CreateDoctorRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(doctorService.create(request));
    }

    /**
     * Obtiene los detalles de un doctor por su identificador único.
     *
     * @param id Identificador del doctor.
     * @return El doctor encontrado.
     */
    @GetMapping("/{id}")
    public ResponseEntity<DoctorResponse> findById(@PathVariable Long id) {
        return ResponseEntity.ok(doctorService.findById(id));
    }

    /**
     * Lista todos los doctores registrados en el sistema.
     *
     * @return Lista de todos los doctores.
     */
    @GetMapping
    public ResponseEntity<List<DoctorResponse>> findAll() {
        return ResponseEntity.ok(doctorService.findAll());
    }

    /**
     * Actualiza la información personal o profesional de un médico.
     *
     * @param id Identificador del doctor a actualizar.
     * @param request Nuevos datos del doctor.
     * @return El doctor actualizado.
     */
    @PutMapping("/{id}")
    public ResponseEntity<DoctorResponse> update(@PathVariable Long id,
                                                  @Valid @RequestBody UpdateDoctorRequest request) {
        return ResponseEntity.ok(doctorService.update(id, request));
    }

    /**
     * Elimina a un doctor del sistema.
     *
     * @param id Identificador del doctor a eliminar.
     * @return Respuesta vacía con estado 204 No Content.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        doctorService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
