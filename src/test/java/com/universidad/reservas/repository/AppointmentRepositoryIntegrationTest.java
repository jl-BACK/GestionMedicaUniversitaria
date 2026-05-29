package com.universidad.reservas.repository;

import com.universidad.reservas.BaseIntegrationTest;
import com.universidad.reservas.entity.*;
import com.universidad.reservas.entity.enums.AppointmentStatus;
import com.universidad.reservas.entity.enums.OfficeStatus;
import com.universidad.reservas.entity.enums.PatientStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class AppointmentRepositoryIntegrationTest extends BaseIntegrationTest {

    @Autowired private AppointmentRepository appointmentRepository;
    @Autowired private PatientRepository patientRepository;
    @Autowired private DoctorRepository doctorRepository;
    @Autowired private OfficeRepository officeRepository;
    @Autowired private SpecialtyRepository specialtyRepository;
    @Autowired private AppointmentTypeRepository appointmentTypeRepository;

    private Patient patient;
    private Doctor doctor;
    private Office office;
    private AppointmentType type;

    @BeforeEach
    void setUp() {
        appointmentRepository.deleteAll();
        appointmentTypeRepository.deleteAll();
        officeRepository.deleteAll();
        doctorRepository.deleteAll();
        patientRepository.deleteAll();
        specialtyRepository.deleteAll();

        Specialty specialty = specialtyRepository.save(Specialty.builder().name("General").build());
        patient = patientRepository.save(Patient.builder()
                .fullName("Juan").documentNumber("1").email("j@x.com").status(PatientStatus.ACTIVE).build());
        doctor = doctorRepository.save(Doctor.builder()
                .fullName("Dr. House").licenseNumber("L1").email("h@x.com").specialty(specialty).status(PatientStatus.ACTIVE).build());
        office = officeRepository.save(Office.builder()
                .number("101").location("1").status(OfficeStatus.ACTIVE).build());
        type = appointmentTypeRepository.save(AppointmentType.builder()
                .name("Consulta").durationMinutes(30).build());
    }

    @Test
    @DisplayName("Detectar traslape de doctor")
    void shouldDetectDoctorOverlap() {
        LocalDateTime start = LocalDateTime.now().plusDays(1).withHour(10).withMinute(0);
        LocalDateTime end = start.plusMinutes(30);

        appointmentRepository.save(Appointment.builder()
                .doctor(doctor).patient(patient).office(office).appointmentType(type)
                .startAt(start).endAt(end).status(AppointmentStatus.SCHEDULED).build());

        boolean overlap = appointmentRepository.existsDoctorOverlap(doctor.getId(), 
                start.minusMinutes(15), start.plusMinutes(15), null);

        assertThat(overlap).isTrue();
    }

    @Test
    @DisplayName("Buscar citas por rango de fechas")
    void shouldFindAppointmentsByDateRange() {
        LocalDateTime now = LocalDateTime.now();
        appointmentRepository.save(Appointment.builder()
                .doctor(doctor).patient(patient).office(office).appointmentType(type)
                .startAt(now.plusHours(1)).endAt(now.plusHours(2)).status(AppointmentStatus.SCHEDULED).build());

        List<Appointment> list = appointmentRepository.findByStartAtBetween(now, now.plusDays(1));
        assertThat(list).hasSize(1);
    }

    @Test
    @DisplayName("Calcular ocupación de consultorios")
    void shouldCalculateOfficeOccupancy() {
        LocalDateTime now = LocalDateTime.now();
        appointmentRepository.save(Appointment.builder()
                .doctor(doctor).patient(patient).office(office).appointmentType(type)
                .startAt(now.plusHours(1)).endAt(now.plusHours(2)).status(AppointmentStatus.SCHEDULED).build());

        List<Object[]> occupancy = appointmentRepository.calculateOfficeOccupancy(now, now.plusDays(1));
        assertThat(occupancy).isNotEmpty();
        assertThat(occupancy.get(0)[1]).isEqualTo("101"); // Office number
    }

    @Test
    @DisplayName("Consultar inasistencias por especialidad")
    void shouldCountNoShowsBySpecialty() {
        LocalDateTime now = LocalDateTime.now();
        appointmentRepository.save(Appointment.builder()
                .doctor(doctor).patient(patient).office(office).appointmentType(type)
                .startAt(now.minusHours(2)).endAt(now.minusHours(1)).status(AppointmentStatus.NO_SHOW).build());

        List<Object[]> results = appointmentRepository.countCancelledAndNoShowBySpecialty(now.minusDays(1), now.plusDays(1));
        assertThat(results).isNotEmpty();
        assertThat(results.get(0)[0]).isEqualTo("General"); // Specialty name
        assertThat((Long)results.get(0)[1]).isEqualTo(1L); // Count
    }
}
