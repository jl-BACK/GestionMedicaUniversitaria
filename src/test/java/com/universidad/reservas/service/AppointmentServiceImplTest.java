package com.universidad.reservas.service;

import com.universidad.reservas.dto.request.CancelAppointmentRequest;
import com.universidad.reservas.dto.request.CreateAppointmentRequest;
import com.universidad.reservas.entity.*;
import com.universidad.reservas.entity.enums.AppointmentStatus;
import com.universidad.reservas.entity.enums.OfficeStatus;
import com.universidad.reservas.entity.enums.PatientStatus;
import com.universidad.reservas.exception.BusinessException;
import com.universidad.reservas.exception.ConflictException;
import com.universidad.reservas.exception.ResourceNotFoundException;
import com.universidad.reservas.mapper.AppointmentMapper;
import com.universidad.reservas.repository.*;
import com.universidad.reservas.service.impl.AppointmentServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.*;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AppointmentServiceImplTest {

    @Mock AppointmentRepository appointmentRepository;
    @Mock PatientRepository patientRepository;
    @Mock DoctorRepository doctorRepository;
    @Mock OfficeRepository officeRepository;
    @Mock AppointmentTypeRepository appointmentTypeRepository;
    @Mock DoctorScheduleRepository doctorScheduleRepository;
    @Mock AppointmentMapper appointmentMapper;

    @InjectMocks AppointmentServiceImpl appointmentService;

    private Patient patient;
    private Doctor doctor;
    private Office office;
    private AppointmentType type;
    private CreateAppointmentRequest request;
    private LocalDateTime futureStart;

    @BeforeEach
    void setup() {
        Specialty specialty = Specialty.builder().id(1L).name("General").build();
        patient = Patient.builder().id(1L).fullName("Juan").status(PatientStatus.ACTIVE).build();
        doctor = Doctor.builder().id(1L).fullName("Dr. X").status(PatientStatus.ACTIVE).specialty(specialty).build();
        office = Office.builder().id(1L).number("C1").status(OfficeStatus.ACTIVE).build();
        type = AppointmentType.builder().id(1L).name("Consulta").durationMinutes(30).build();

        futureStart = LocalDateTime.now().plusDays(1).withHour(9).withMinute(0).withSecond(0).withNano(0);

        request = new CreateAppointmentRequest();
        request.setPatientId(1L);
        request.setDoctorId(1L);
        request.setOfficeId(1L);
        request.setAppointmentTypeId(1L);
        request.setStartAt(futureStart);
    }

    @Test
    void shouldThrowWhenPatientNotFound() {
        when(patientRepository.findById(1L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> appointmentService.create(request))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void shouldThrowWhenPatientInactive() {
        patient.setStatus(PatientStatus.INACTIVE);
        when(patientRepository.findById(1L)).thenReturn(Optional.of(patient));
        assertThatThrownBy(() -> appointmentService.create(request))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("paciente no está activo");
    }

    @Test
    void shouldThrowWhenDoctorInactive() {
        doctor.setStatus(PatientStatus.INACTIVE);
        when(patientRepository.findById(1L)).thenReturn(Optional.of(patient));
        when(doctorRepository.findById(1L)).thenReturn(Optional.of(doctor));
        assertThatThrownBy(() -> appointmentService.create(request))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("doctor no está activo");
    }

    @Test
    void shouldThrowWhenOfficeInactive() {
        office.setStatus(OfficeStatus.INACTIVE);
        when(patientRepository.findById(1L)).thenReturn(Optional.of(patient));
        when(doctorRepository.findById(1L)).thenReturn(Optional.of(doctor));
        when(officeRepository.findById(1L)).thenReturn(Optional.of(office));
        assertThatThrownBy(() -> appointmentService.create(request))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("consultorio no está activo");
    }

    @Test
    void shouldThrowWhenDateIsInPast() {
        request.setStartAt(LocalDateTime.now().minusHours(1));
        when(patientRepository.findById(1L)).thenReturn(Optional.of(patient));
        when(doctorRepository.findById(1L)).thenReturn(Optional.of(doctor));
        when(officeRepository.findById(1L)).thenReturn(Optional.of(office));
        when(appointmentTypeRepository.findById(1L)).thenReturn(Optional.of(type));
        assertThatThrownBy(() -> appointmentService.create(request))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("pasada");
    }

    @Test
    void shouldThrowWhenOutsideDoctorSchedule() {
        when(patientRepository.findById(1L)).thenReturn(Optional.of(patient));
        when(doctorRepository.findById(1L)).thenReturn(Optional.of(doctor));
        when(officeRepository.findById(1L)).thenReturn(Optional.of(office));
        when(appointmentTypeRepository.findById(1L)).thenReturn(Optional.of(type));
        when(doctorScheduleRepository.findByDoctorIdAndDayOfWeek(anyLong(), any())).thenReturn(List.of());

        assertThatThrownBy(() -> appointmentService.create(request))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("no tiene horarios configurados");
    }

    @Test
    void shouldThrowWhenDoctorHasOverlap() {
        DoctorSchedule schedule = DoctorSchedule.builder()
                .dayOfWeek(futureStart.getDayOfWeek())
                .startTime(LocalTime.of(7, 0))
                .endTime(LocalTime.of(18, 0))
                .build();
        when(patientRepository.findById(1L)).thenReturn(Optional.of(patient));
        when(doctorRepository.findById(1L)).thenReturn(Optional.of(doctor));
        when(officeRepository.findById(1L)).thenReturn(Optional.of(office));
        when(appointmentTypeRepository.findById(1L)).thenReturn(Optional.of(type));
        when(doctorScheduleRepository.findByDoctorIdAndDayOfWeek(anyLong(), any())).thenReturn(List.of(schedule));
        when(appointmentRepository.existsDoctorOverlap(anyLong(), any(), any(), any())).thenReturn(true);

        assertThatThrownBy(() -> appointmentService.create(request))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("doctor");
    }

    @Test
    void shouldThrowWhenOfficeHasOverlap() {
        DoctorSchedule schedule = DoctorSchedule.builder()
                .dayOfWeek(futureStart.getDayOfWeek())
                .startTime(LocalTime.of(7, 0))
                .endTime(LocalTime.of(18, 0))
                .build();
        when(patientRepository.findById(1L)).thenReturn(Optional.of(patient));
        when(doctorRepository.findById(1L)).thenReturn(Optional.of(doctor));
        when(officeRepository.findById(1L)).thenReturn(Optional.of(office));
        when(appointmentTypeRepository.findById(1L)).thenReturn(Optional.of(type));
        when(doctorScheduleRepository.findByDoctorIdAndDayOfWeek(anyLong(), any())).thenReturn(List.of(schedule));
        when(appointmentRepository.existsDoctorOverlap(anyLong(), any(), any(), any())).thenReturn(false);
        when(appointmentRepository.existsOfficeOverlap(anyLong(), any(), any(), any())).thenReturn(true);

        assertThatThrownBy(() -> appointmentService.create(request))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("consultorio");
    }

    @Test
    void shouldThrowWhenCancellingCompletedAppointment() {
        Appointment appointment = Appointment.builder()
                .id(1L).status(AppointmentStatus.COMPLETED).build();
        when(appointmentRepository.findById(1L)).thenReturn(Optional.of(appointment));

        CancelAppointmentRequest cancelRequest = new CancelAppointmentRequest();
        cancelRequest.setCancellationReason("Motivo");

        assertThatThrownBy(() -> appointmentService.cancel(1L, cancelRequest))
                .isInstanceOf(BusinessException.class);
    }

    @Test
    void shouldThrowWhenCompletingScheduledAppointment() {
        Appointment appointment = Appointment.builder()
                .id(1L).status(AppointmentStatus.SCHEDULED).build();
        when(appointmentRepository.findById(1L)).thenReturn(Optional.of(appointment));

        assertThatThrownBy(() -> appointmentService.complete(1L, null))
                .isInstanceOf(BusinessException.class);
    }

    @Test
    void shouldThrowWhenMarkingNoShowBeforeStart() {
        Appointment appointment = Appointment.builder()
                .id(1L)
                .status(AppointmentStatus.CONFIRMED)
                .startAt(LocalDateTime.now().plusHours(2))
                .build();
        when(appointmentRepository.findById(1L)).thenReturn(Optional.of(appointment));

        assertThatThrownBy(() -> appointmentService.markNoShow(1L))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("antes de su hora de inicio");
    }

    @Test
    void shouldThrowWhenConfirmingCancelledAppointment() {
        Appointment appointment = Appointment.builder()
                .id(1L).status(AppointmentStatus.CANCELLED).build();
        when(appointmentRepository.findById(1L)).thenReturn(Optional.of(appointment));

        assertThatThrownBy(() -> appointmentService.confirm(1L))
                .isInstanceOf(BusinessException.class);
    }
}
