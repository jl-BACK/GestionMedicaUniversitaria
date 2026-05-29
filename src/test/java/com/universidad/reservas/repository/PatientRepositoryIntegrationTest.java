package com.universidad.reservas.repository;

import com.universidad.reservas.BaseIntegrationTest;
import com.universidad.reservas.entity.Patient;
import com.universidad.reservas.entity.enums.PatientStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

class PatientRepositoryIntegrationTest extends BaseIntegrationTest {

    @Autowired
    private PatientRepository patientRepository;

    @BeforeEach
    void setUp() {
        patientRepository.deleteAll();
    }
    @Test
    @DisplayName("Debe guardar y buscar un paciente por ID")
    void shouldSaveAndFindPatient() {
        Patient patient = Patient.builder()
                .documentNumber("12345678")
                .fullName("Juan Perez")
                .email("juan.perez@example.com")
                .phone("555-1234")
                .status(PatientStatus.ACTIVE)
                .build();

        Patient savedPatient = patientRepository.save(patient);

        Optional<Patient> found = patientRepository.findById(savedPatient.getId());
        assertThat(found).isPresent();
        assertThat(found.get().getFullName()).isEqualTo("Juan Perez");
    }

    @Test
    @DisplayName("Debe verificar si existe un paciente por número de documento")
    void shouldCheckExistsByDocumentNumber() {
        Patient patient = Patient.builder()
                .documentNumber("87654321")
                .fullName("Maria Lopez")
                .email("maria.lopez@example.com")
                .status(PatientStatus.ACTIVE)
                .build();
        patientRepository.save(patient);

        boolean exists = patientRepository.existsByDocumentNumber("87654321");
        assertThat(exists).isTrue();
    }
}
