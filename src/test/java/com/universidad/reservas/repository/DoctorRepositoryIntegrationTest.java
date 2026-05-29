package com.universidad.reservas.repository;

import com.universidad.reservas.BaseIntegrationTest;
import com.universidad.reservas.entity.Doctor;
import com.universidad.reservas.entity.Specialty;
import com.universidad.reservas.entity.enums.PatientStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class DoctorRepositoryIntegrationTest extends BaseIntegrationTest {

    @Autowired
    private DoctorRepository doctorRepository;

    @Autowired
    private SpecialtyRepository specialtyRepository;

    private Specialty cardiology;

    @BeforeEach
    void setUp() {
        doctorRepository.deleteAll();
        specialtyRepository.deleteAll();

        cardiology = specialtyRepository.save(Specialty.builder().name("Cardiología").build());
    }

    @Test
    @DisplayName("Debe buscar doctores por especialidad y estado activo")
    void shouldFindDoctorsBySpecialtyAndStatus() {
        Doctor doctor = Doctor.builder()
                .licenseNumber("L-001")
                .fullName("Dr. House")
                .email("house@hospital.com")
                .specialty(cardiology)
                .status(PatientStatus.ACTIVE)
                .build();
        doctorRepository.save(doctor);

        List<Doctor> doctors = doctorRepository.findBySpecialtyIdAndStatus(cardiology.getId(), PatientStatus.ACTIVE);

        assertThat(doctors).hasSize(1);
        assertThat(doctors.get(0).getFullName()).isEqualTo("Dr. House");
    }
}
