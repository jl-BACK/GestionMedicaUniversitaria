package com.universidad.reservas.service;

import com.universidad.reservas.dto.request.CreateDoctorScheduleRequest;
import com.universidad.reservas.dto.response.DoctorScheduleResponse;
import com.universidad.reservas.entity.Doctor;
import com.universidad.reservas.entity.DoctorSchedule;
import com.universidad.reservas.entity.Specialty;
import com.universidad.reservas.entity.enums.PatientStatus;
import com.universidad.reservas.exception.BusinessException;
import com.universidad.reservas.exception.ResourceNotFoundException;
import com.universidad.reservas.mapper.DoctorScheduleMapper;
import com.universidad.reservas.repository.DoctorRepository;
import com.universidad.reservas.repository.DoctorScheduleRepository;
import com.universidad.reservas.service.impl.DoctorScheduleServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DoctorScheduleServiceImplTest {

    @Mock DoctorRepository doctorRepository;
    @Mock DoctorScheduleRepository doctorScheduleRepository;
    @Mock DoctorScheduleMapper doctorScheduleMapper;

    @InjectMocks DoctorScheduleServiceImpl doctorScheduleService;

    @Test
    void shouldThrowWhenDoctorNotFound() {
        when(doctorRepository.findById(anyLong())).thenReturn(Optional.empty());
        CreateDoctorScheduleRequest req = new CreateDoctorScheduleRequest();
        req.setDayOfWeek(DayOfWeek.MONDAY);
        req.setStartTime(LocalTime.of(8, 0));
        req.setEndTime(LocalTime.of(17, 0));
        assertThatThrownBy(() -> doctorScheduleService.create(99L, req))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void shouldThrowWhenEndTimeBeforeStartTime() {
        Doctor doctor = Doctor.builder().id(1L).status(PatientStatus.ACTIVE)
                .specialty(Specialty.builder().id(1L).name("General").build()).build();
        when(doctorRepository.findById(1L)).thenReturn(Optional.of(doctor));

        CreateDoctorScheduleRequest req = new CreateDoctorScheduleRequest();
        req.setDayOfWeek(DayOfWeek.MONDAY);
        req.setStartTime(LocalTime.of(17, 0));
        req.setEndTime(LocalTime.of(8, 0));

        assertThatThrownBy(() -> doctorScheduleService.create(1L, req))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("inicio debe ser anterior");
    }
}
