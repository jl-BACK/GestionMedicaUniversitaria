package com.universidad.reservas.controller;

import com.universidad.reservas.dto.request.CreateSpecialtyRequest;
import com.universidad.reservas.dto.response.SpecialtyResponse;
import com.universidad.reservas.service.SpecialtyService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/specialties")
@RequiredArgsConstructor
public class SpecialtyController {

    private final SpecialtyService specialtyService;

    /**
     * Añade una nueva especialidad médica al catálogo de la universidad.
     */
    @PostMapping
    public ResponseEntity<SpecialtyResponse> create(@Valid @RequestBody CreateSpecialtyRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(specialtyService.create(request));
    }

    /**
     * Lista todas las especialidades médicas disponibles para consulta.
     */
    @GetMapping
    public ResponseEntity<List<SpecialtyResponse>> findAll() {
        return ResponseEntity.ok(specialtyService.findAll());
    }

    /**
     * Actualiza la información de una especialidad médica existente.
     */
    @PutMapping("/{id}")
    public ResponseEntity<SpecialtyResponse> update(@PathVariable Long id, @Valid @RequestBody CreateSpecialtyRequest request) {
        return ResponseEntity.ok(specialtyService.update(id, request));
    }

    /**
     * Elimina una especialidad médica del catálogo por su ID.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        specialtyService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
