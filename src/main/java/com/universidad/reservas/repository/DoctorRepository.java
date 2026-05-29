package com.universidad.reservas.repository;

import com.universidad.reservas.entity.Doctor;
import com.universidad.reservas.entity.enums.PatientStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface DoctorRepository extends JpaRepository<Doctor, Long> {
    List<Doctor> findBySpecialtyIdAndStatus(Long specialtyId, PatientStatus status);
    List<Doctor> findByStatus(PatientStatus status);
    Optional<Doctor> findByLicenseNumber(String licenseNumber);
    Optional<Doctor> findByEmail(String email);
    boolean existsByLicenseNumber(String licenseNumber);
    boolean existsByEmail(String email);
}
