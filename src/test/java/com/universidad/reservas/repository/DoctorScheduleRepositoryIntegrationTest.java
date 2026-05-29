package com.universidad.reservas.repository;

import com.universidad.reservas.BaseIntegrationTest;
import com.universidad.reservas.entity.Doctor;
import com.universidad.reservas.entity.DoctorSchedule;
import com.universidad.reservas.entity.Specialty;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class DoctorScheduleRepositoryIntegrationTest extends BaseIntegrationTest {

    @Autowired
    private DoctorScheduleRepository doctorScheduleRepository;

    @Autowired
    private DoctorRepository doctorRepository;

    @Autowired
    private SpecialtyRepository specialtyRepository;

    @BeforeEach
    void setUp() {
        doctorScheduleRepository.deleteAll();
        doctorRepository.deleteAll();
        specialtyRepository.deleteAll();
    }

    @Test
    @DisplayName("Debe buscar el horario de un doctor por día de la semana")
    void shouldFindScheduleByDoctorAndDay() {
        Specialty specialty = specialtyRepository.save(Specialty.builder().name("Pediatría").build());
        Doctor doctor = doctorRepository.save(Doctor.builder()
                .licenseNumber("L-P01")
                .fullName("Dra. Smith")
                .email("smith@example.com")
                .specialty(specialty)
                .build());

        DoctorSchedule schedule = DoctorSchedule.builder()
                .doctor(doctor)
                .dayOfWeek(DayOfWeek.MONDAY)
                .startTime(LocalTime.of(9, 0))
                .endTime(LocalTime.of(13, 0))
                .build();
        doctorScheduleRepository.save(schedule);

        List<DoctorSchedule> found = doctorScheduleRepository.findByDoctorIdAndDayOfWeek(doctor.getId(), DayOfWeek.MONDAY);

        assertThat(found).hasSize(1);
        assertThat(found.get(0).getStartTime()).isEqualTo(LocalTime.of(9, 0));
    }
}
