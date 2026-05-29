package com.universidad.reservas.service;

import com.universidad.reservas.dto.response.AvailabilitySlotResponse;
import com.universidad.reservas.entity.AppointmentType;
import com.universidad.reservas.entity.DoctorSchedule;
import com.universidad.reservas.exception.ResourceNotFoundException;
import com.universidad.reservas.repository.AppointmentRepository;
import com.universidad.reservas.repository.AppointmentTypeRepository;
import com.universidad.reservas.repository.DoctorRepository;
import com.universidad.reservas.repository.DoctorScheduleRepository;
import com.universidad.reservas.service.impl.AvailabilityServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AvailabilityServiceImplTest {

    @Mock DoctorRepository doctorRepository;
    @Mock DoctorScheduleRepository doctorScheduleRepository;
    @Mock AppointmentRepository appointmentRepository;
    @Mock AppointmentTypeRepository appointmentTypeRepository;

    @InjectMocks AvailabilityServiceImpl availabilityService;

    @Test
    void shouldThrowWhenDoctorNotFound() {
        when(doctorRepository.existsById(1L)).thenReturn(false);
        assertThatThrownBy(() -> availabilityService.getAvailableSlots(1L, LocalDate.now().plusDays(1), 1L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void shouldReturnEmptySlotsWhenNoSchedule() {
        when(doctorRepository.existsById(1L)).thenReturn(true);
        when(appointmentTypeRepository.findById(1L)).thenReturn(
                Optional.of(AppointmentType.builder().id(1L).durationMinutes(30).build()));
        when(doctorScheduleRepository.findByDoctorIdAndDayOfWeek(anyLong(), any())).thenReturn(List.of());

        List<AvailabilitySlotResponse> slots = availabilityService.getAvailableSlots(1L, LocalDate.now().plusDays(1), 1L);
        assertThat(slots).isEmpty();
    }

    @Test
    void shouldReturnAvailableSlotsWhenNoAppointments() {
        LocalDate tomorrow = LocalDate.now().plusDays(1);
        AppointmentType type = AppointmentType.builder().id(1L).durationMinutes(30).build();
        DoctorSchedule schedule = DoctorSchedule.builder()
                .dayOfWeek(tomorrow.getDayOfWeek())
                .startTime(LocalTime.of(8, 0))
                .endTime(LocalTime.of(10, 0))
                .build();

        when(doctorRepository.existsById(1L)).thenReturn(true);
        when(appointmentTypeRepository.findById(1L)).thenReturn(Optional.of(type));
        when(doctorScheduleRepository.findByDoctorIdAndDayOfWeek(anyLong(), any())).thenReturn(List.of(schedule));
        when(appointmentRepository.findDoctorAppointmentsInDay(anyLong(), any(), any())).thenReturn(List.of());

        List<AvailabilitySlotResponse> slots = availabilityService.getAvailableSlots(1L, tomorrow, 1L);
        // 8:00-8:30, 8:30-9:00, 9:00-9:30, 9:30-10:00 = 4 slots
        assertThat(slots).hasSize(4);
    }
}
