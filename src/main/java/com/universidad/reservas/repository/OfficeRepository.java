package com.universidad.reservas.repository;

import com.universidad.reservas.entity.Office;
import com.universidad.reservas.entity.enums.OfficeStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface OfficeRepository extends JpaRepository<Office, Long> {
    List<Office> findByStatus(OfficeStatus status);
    Optional<Office> findByNumber(String number);
    boolean existsByNumber(String number);
}
