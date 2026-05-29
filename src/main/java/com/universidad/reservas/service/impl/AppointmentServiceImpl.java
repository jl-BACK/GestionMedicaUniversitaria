package com.universidad.reservas.service.impl;

import com.universidad.reservas.dto.request.CancelAppointmentRequest;
import com.universidad.reservas.dto.request.CreateAppointmentRequest;
import com.universidad.reservas.dto.response.AppointmentResponse;
import com.universidad.reservas.entity.*;
import com.universidad.reservas.entity.enums.AppointmentStatus;
import com.universidad.reservas.entity.enums.OfficeStatus;
import com.universidad.reservas.entity.enums.PatientStatus;
import com.universidad.reservas.exception.BusinessException;
import com.universidad.reservas.exception.ConflictException;
import com.universidad.reservas.exception.ResourceNotFoundException;
import com.universidad.reservas.mapper.AppointmentMapper;
import com.universidad.reservas.repository.*;
import com.universidad.reservas.service.AppointmentService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

/**
 * Implementación de los servicios de gestión de citas médicas.
 */
@Service
@RequiredArgsConstructor
@Transactional
public class AppointmentServiceImpl implements AppointmentService {

    private final AppointmentRepository appointmentRepository;
    private final PatientRepository patientRepository;
    private final DoctorRepository doctorRepository;
    private final OfficeRepository officeRepository;
    private final AppointmentTypeRepository appointmentTypeRepository;
    private final DoctorScheduleRepository doctorScheduleRepository;
    private final AppointmentMapper appointmentMapper;

    /**
     * Implementa la lógica de negocio para agendar una nueva cita, validando traslapes y horarios del doctor.
     */
    @Override
    public AppointmentResponse create(CreateAppointmentRequest request) {
        // Validar paciente
        Patient patient = patientRepository.findById(request.getPatientId())
                .orElseThrow(() -> new ResourceNotFoundException("Paciente", request.getPatientId()));
        if (patient.getStatus() != PatientStatus.ACTIVE) {
            throw new BusinessException("El paciente no está activo");
        }

        // Validar doctor
        Doctor doctor = doctorRepository.findById(request.getDoctorId())
                .orElseThrow(() -> new ResourceNotFoundException("Doctor", request.getDoctorId()));
        if (doctor.getStatus() != PatientStatus.ACTIVE) {
            throw new BusinessException("El doctor no está activo");
        }

        // Validar consultorio
        Office office = officeRepository.findById(request.getOfficeId())
                .orElseThrow(() -> new ResourceNotFoundException("Consultorio", request.getOfficeId()));
        if (office.getStatus() != OfficeStatus.ACTIVE) {
            throw new BusinessException("El consultorio no está activo");
        }

        // Validar tipo de cita
        AppointmentType appointmentType = appointmentTypeRepository.findById(request.getAppointmentTypeId())
                .orElseThrow(() -> new ResourceNotFoundException("Tipo de cita", request.getAppointmentTypeId()));

        // Validar fecha no en el pasado
        LocalDateTime startAt = request.getStartAt();
        if (startAt.isBefore(LocalDateTime.now())) {
            throw new BusinessException("No se puede crear una cita en una fecha y hora pasada");
        }

        // Calcular endAt desde la duración del tipo de cita
        LocalDateTime endAt = startAt.plusMinutes(appointmentType.getDurationMinutes());

        // Validar dentro del horario laboral del doctor
        var schedules = doctorScheduleRepository.findByDoctorIdAndDayOfWeek(
                doctor.getId(), startAt.getDayOfWeek());
        
        if (schedules.isEmpty()) {
            throw new BusinessException("El doctor no tiene horarios configurados para el día " + startAt.getDayOfWeek());
        }

        boolean withinSchedule = schedules.stream().anyMatch(s -> {
            LocalTime appointmentStart = startAt.toLocalTime();
            LocalTime appointmentEnd = endAt.toLocalTime();
            
            // La cita debe ser en el mismo día que inicia
            if (!endAt.toLocalDate().equals(startAt.toLocalDate())) {
                return false;
            }
            
            boolean startsAfterOrAt = !appointmentStart.isBefore(s.getStartTime());
            boolean endsBeforeOrAt = !appointmentEnd.isAfter(s.getEndTime());
            
            return startsAfterOrAt && endsBeforeOrAt;
        });

        if (!withinSchedule) {
            throw new BusinessException("La cita está fuera del horario laboral del doctor (" + startAt.getDayOfWeek() + ")");
        }

        // Validar traslape doctor
        if (appointmentRepository.existsDoctorOverlap(doctor.getId(), startAt, endAt, null)) {
            throw new ConflictException("El doctor ya tiene una cita en ese horario");
        }

        // Validar traslape consultorio
        if (appointmentRepository.existsOfficeOverlap(office.getId(), startAt, endAt, null)) {
            throw new ConflictException("El consultorio ya está ocupado en ese horario");
        }

        // Validar traslape paciente
        if (appointmentRepository.existsPatientOverlap(patient.getId(), startAt, endAt, null)) {
            throw new ConflictException("El paciente ya tiene una cita en ese horario");
        }

        Appointment appointment = Appointment.builder()
                .patient(patient)
                .doctor(doctor)
                .office(office)
                .appointmentType(appointmentType)
                .startAt(startAt)
                .endAt(endAt)
                .status(AppointmentStatus.SCHEDULED)
                .build();

        return appointmentMapper.toResponse(appointmentRepository.save(appointment));
    }

    /**
     * Busca y devuelve los detalles de una cita por su identificador único.
     */
    @Override
    @Transactional(readOnly = true)
    public AppointmentResponse findById(Long id) {
        return appointmentMapper.toResponse(getOrThrow(id));
    }

    /**
     * Obtiene la lista completa de todas las citas registradas en el sistema.
     */
    @Override
    @Transactional(readOnly = true)
    public List<AppointmentResponse> findAll() {
        return appointmentRepository.findAll().stream().map(appointmentMapper::toResponse).toList();
    }

    /**
     * Cambia el estado de una cita a CONFIRMADA.
     */
    @Override
    public AppointmentResponse confirm(Long id) {
        Appointment appointment = getOrThrow(id);
        if (appointment.getStatus() != AppointmentStatus.SCHEDULED) {
            throw new BusinessException("Solo una cita en estado SCHEDULED puede confirmarse. Estado actual: " + appointment.getStatus());
        }
        appointment.setStatus(AppointmentStatus.CONFIRMED);
        return appointmentMapper.toResponse(appointmentRepository.save(appointment));
    }

    /**
     * Cancela una cita médica registrando el motivo de la cancelación.
     */
    @Override
    public AppointmentResponse cancel(Long id, CancelAppointmentRequest request) {
        Appointment appointment = getOrThrow(id);
        if (appointment.getStatus() != AppointmentStatus.SCHEDULED && appointment.getStatus() != AppointmentStatus.CONFIRMED) {
            throw new BusinessException("Solo se pueden cancelar citas en estado SCHEDULED o CONFIRMED. Estado actual: " + appointment.getStatus());
        }
        appointment.setStatus(AppointmentStatus.CANCELLED);
        appointment.setCancellationReason(request.getCancellationReason());
        return appointmentMapper.toResponse(appointmentRepository.save(appointment));
    }

    /**
     * Finaliza una cita médica y guarda las observaciones clínicas del doctor.
     */
    @Override
    public AppointmentResponse complete(Long id, String observations) {
        Appointment appointment = getOrThrow(id);
        if (appointment.getStatus() != AppointmentStatus.CONFIRMED) {
            throw new BusinessException("Solo una cita CONFIRMED puede completarse. Estado actual: " + appointment.getStatus());
        }
        if (LocalDateTime.now().isBefore(appointment.getStartAt())) {
            throw new BusinessException("No se puede completar una cita antes de su hora de inicio");
        }
        appointment.setStatus(AppointmentStatus.COMPLETED);
        if (observations != null) appointment.setObservations(observations);
        return appointmentMapper.toResponse(appointmentRepository.save(appointment));
    }

    /**
     * Marca una cita como NO ASISTIDA si el paciente no se presentó.
     */
    @Override
    public AppointmentResponse markNoShow(Long id) {
        Appointment appointment = getOrThrow(id);
        if (appointment.getStatus() != AppointmentStatus.CONFIRMED) {
            throw new BusinessException("Solo una cita CONFIRMED puede marcarse como NO_SHOW. Estado actual: " + appointment.getStatus());
        }
        if (LocalDateTime.now().isBefore(appointment.getStartAt())) {
            throw new BusinessException("No se puede marcar una cita como NO_SHOW antes de su hora de inicio");
        }
        appointment.setStatus(AppointmentStatus.NO_SHOW);
        return appointmentMapper.toResponse(appointmentRepository.save(appointment));
    }

    /**
     * Elimina permanentemente una cita del sistema.
     */
    @Override
    public void delete(Long id) {
        if (!appointmentRepository.existsById(id)) {
            throw new ResourceNotFoundException("Cita", id);
        }
        try {
            appointmentRepository.deleteById(id);
        } catch (Exception e) {
            throw new BusinessException("No se puede eliminar la cita: " + e.getMessage());
        }
    }

    /**
     * Método auxiliar para buscar una cita o lanzar excepción si no existe.
     */
    private Appointment getOrThrow(Long id) {
        return appointmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Cita", id));
    }
}
