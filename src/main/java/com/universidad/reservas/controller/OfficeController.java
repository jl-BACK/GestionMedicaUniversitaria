package com.universidad.reservas.controller;

import com.universidad.reservas.dto.request.CreateOfficeRequest;
import com.universidad.reservas.dto.request.UpdateOfficeRequest;
import com.universidad.reservas.dto.response.OfficeResponse;
import com.universidad.reservas.service.OfficeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controlador para gestionar los consultorios físicos.
 */
@RestController
@RequestMapping("/api/offices")
@RequiredArgsConstructor
public class OfficeController {

    private final OfficeService officeService;

    /**
     * Registra un nuevo consultorio físico en el sistema.
     *
     * @param request Datos del nuevo consultorio.
     * @return El consultorio registrado.
     */
    @PostMapping
    public ResponseEntity<OfficeResponse> create(@Valid @RequestBody CreateOfficeRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(officeService.create(request));
    }

    /**
     * Lista todos los consultorios disponibles en el sistema.
     *
     * @return Lista de todos los consultorios.
     */
    @GetMapping
    public ResponseEntity<List<OfficeResponse>> findAll() {
        return ResponseEntity.ok(officeService.findAll());
    }

    /**
     * Actualiza los datos de un consultorio existente.
     *
     * @param id Identificador del consultorio a actualizar.
     * @param request Nuevos datos del consultorio.
     * @return El consultorio actualizado.
     */
    @PutMapping("/{id}")
    public ResponseEntity<OfficeResponse> update(@PathVariable Long id,
                                                  @Valid @RequestBody UpdateOfficeRequest request) {
        return ResponseEntity.ok(officeService.update(id, request));
    }

    /**
     * Elimina un consultorio del sistema.
     *
     * @param id Identificador del consultorio a eliminar.
     * @return Respuesta vacía con estado 204 No Content.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        officeService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
