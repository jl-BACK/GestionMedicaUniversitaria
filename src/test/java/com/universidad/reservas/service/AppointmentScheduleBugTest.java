package com.universidad.reservas.service;

import com.universidad.reservas.dto.request.CreateAppointmentRequest;
import com.universidad.reservas.entity.*;
import com.universidad.reservas.entity.enums.OfficeStatus;
import com.universidad.reservas.entity.enums.PatientStatus;
import com.universidad.reservas.exception.BusinessException;
import com.universidad.reservas.mapper.AppointmentMapper;
import com.universidad.reservas.repository.*;
import com.universidad.reservas.service.impl.AppointmentServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AppointmentScheduleBugTest {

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

    @BeforeEach
    void setup() {
        patient = Patient.builder().id(1L).status(PatientStatus.ACTIVE).build();
        doctor = Doctor.builder().id(1L).status(PatientStatus.ACTIVE).build();
        office = Office.builder().id(1L).status(OfficeStatus.ACTIVE).build();
        type = AppointmentType.builder().id(1L).durationMinutes(60).build();

        request = new CreateAppointmentRequest();
        request.setPatientId(1L);
        request.setDoctorId(1L);
        request.setOfficeId(1L);
        request.setAppointmentTypeId(1L);
    }

    @Test
    void shouldFailWhenAppointmentEndsNextDay() {
        // Start at 23:30, duration 60 -> ends at 00:30 next day
        LocalDateTime start = LocalDateTime.now().plusDays(1).withHour(23).withMinute(30);
        request.setStartAt(start);

        DoctorSchedule schedule = DoctorSchedule.builder()
                .dayOfWeek(start.getDayOfWeek())
                .startTime(LocalTime.of(8, 0))
                .endTime(LocalTime.of(23, 59))
                .build();

        when(patientRepository.findById(1L)).thenReturn(Optional.of(patient));
        when(doctorRepository.findById(1L)).thenReturn(Optional.of(doctor));
        when(officeRepository.findById(1L)).thenReturn(Optional.of(office));
        when(appointmentTypeRepository.findById(1L)).thenReturn(Optional.of(type));
        when(doctorScheduleRepository.findByDoctorIdAndDayOfWeek(anyLong(), any())).thenReturn(List.of(schedule));

        // This should fail because it ends on a different day/outside schedule
        // But currently it might pass if my theory is correct
        assertThatThrownBy(() -> appointmentService.create(request))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("horario laboral");
    }

    @Test
    void shouldFailWhenCompletelyOutsideSchedule() {
        // Schedule 08:00 - 12:00, App at 14:00
        LocalDateTime start = LocalDateTime.now().plusDays(1).withHour(14).withMinute(0);
        request.setStartAt(start);

        DoctorSchedule schedule = DoctorSchedule.builder()
                .dayOfWeek(start.getDayOfWeek())
                .startTime(LocalTime.of(8, 0))
                .endTime(LocalTime.of(12, 0))
                .build();

        when(patientRepository.findById(1L)).thenReturn(Optional.of(patient));
        when(doctorRepository.findById(1L)).thenReturn(Optional.of(doctor));
        when(officeRepository.findById(1L)).thenReturn(Optional.of(office));
        when(appointmentTypeRepository.findById(1L)).thenReturn(Optional.of(type));
        when(doctorScheduleRepository.findByDoctorIdAndDayOfWeek(anyLong(), any())).thenReturn(List.of(schedule));

        assertThatThrownBy(() -> appointmentService.create(request))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("horario laboral");
    }
}
