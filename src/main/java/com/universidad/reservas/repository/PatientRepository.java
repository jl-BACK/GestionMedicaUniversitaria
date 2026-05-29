package com.universidad.reservas.repository;

import com.universidad.reservas.entity.Patient;
import com.universidad.reservas.entity.enums.PatientStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface PatientRepository extends JpaRepository<Patient, Long> {
    Optional<Patient> findByDocumentNumber(String documentNumber);
    Optional<Patient> findByEmail(String email);
    List<Patient> findByStatus(PatientStatus status);
    boolean existsByDocumentNumber(String documentNumber);
    boolean existsByEmail(String email);
}
