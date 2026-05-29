package com.universidad.reservas.controller;

import com.universidad.reservas.dto.response.DoctorProductivityResponse;
import com.universidad.reservas.dto.response.NoShowPatientResponse;
import com.universidad.reservas.dto.response.OfficeOccupancyResponse;
import com.universidad.reservas.service.ReportService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/reports")
@RequiredArgsConstructor
public class ReportController {

    private final ReportService reportService;

    /**
     * Genera un reporte de ocupación de consultorios en un rango de fechas.
     */
    @GetMapping("/office-occupancy")
    public ResponseEntity<List<OfficeOccupancyResponse>> officeOccupancy(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime to) {
        return ResponseEntity.ok(reportService.getOfficeOccupancy(from, to));
    }

    /**
     * Genera un reporte de cuántas citas ha atendido cada doctor.
     */
    @GetMapping("/doctor-productivity")
    public ResponseEntity<List<DoctorProductivityResponse>> doctorProductivity(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime to) {
        return ResponseEntity.ok(reportService.getDoctorProductivity(from, to));
    }

    /**
     * Identifica a los pacientes que han faltado a sus citas programadas.
     */
    @GetMapping("/no-show-patients")
    public ResponseEntity<List<NoShowPatientResponse>> noShowPatients(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime to) {
        return ResponseEntity.ok(reportService.getNoShowPatients(from, to));
    }
}
