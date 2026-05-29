package com.universidad.reservas.repository;

import com.universidad.reservas.entity.Appointment;
import com.universidad.reservas.entity.enums.AppointmentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface AppointmentRepository extends JpaRepository<Appointment, Long> {

    List<Appointment> findByPatientIdAndStatus(Long patientId, AppointmentStatus status);
    List<Appointment> findByStartAtBetween(LocalDateTime from, LocalDateTime to);
    List<Appointment> findByDoctorIdAndStatus(Long doctorId, AppointmentStatus status);

    @Query("""
        SELECT COUNT(a) > 0 FROM Appointment a
        WHERE a.doctor.id = :doctorId
          AND a.status NOT IN ('CANCELLED')
          AND a.startAt < :endAt
          AND a.endAt > :startAt
          AND (:excludeId IS NULL OR a.id <> :excludeId)
    """)
    boolean existsDoctorOverlap(@Param("doctorId") Long doctorId, @Param("startAt") LocalDateTime startAt,
                                @Param("endAt") LocalDateTime endAt, @Param("excludeId") Long excludeId);

    @Query("""
        SELECT COUNT(a) > 0 FROM Appointment a
        WHERE a.office.id = :officeId
          AND a.status NOT IN ('CANCELLED')
          AND a.startAt < :endAt
          AND a.endAt > :startAt
          AND (:excludeId IS NULL OR a.id <> :excludeId)
    """)
    boolean existsOfficeOverlap(@Param("officeId") Long officeId, @Param("startAt") LocalDateTime startAt,
                                @Param("endAt") LocalDateTime endAt, @Param("excludeId") Long excludeId);

    @Query("""
        SELECT COUNT(a) > 0 FROM Appointment a
        WHERE a.patient.id = :patientId
          AND a.status NOT IN ('CANCELLED')
          AND a.startAt < :endAt
          AND a.endAt > :startAt
          AND (:excludeId IS NULL OR a.id <> :excludeId)
    """)
    boolean existsPatientOverlap(@Param("patientId") Long patientId, @Param("startAt") LocalDateTime startAt,
                                 @Param("endAt") LocalDateTime endAt, @Param("excludeId") Long excludeId);

    @Query("""
        SELECT a FROM Appointment a
        WHERE a.doctor.id = :doctorId
          AND a.status NOT IN ('CANCELLED')
          AND a.startAt >= :dayStart
          AND a.startAt < :dayEnd
        ORDER BY a.startAt
    """)
    List<Appointment> findDoctorAppointmentsInDay(@Param("doctorId") Long doctorId,
                                                  @Param("dayStart") LocalDateTime dayStart, @Param("dayEnd") LocalDateTime dayEnd);

    @Query("""
        SELECT a.office.id, a.office.number, COUNT(a)
        FROM Appointment a
        WHERE a.status NOT IN ('CANCELLED')
          AND a.startAt >= :from
          AND a.endAt <= :to
        GROUP BY a.office.id, a.office.number
    """)
    List<Object[]> calculateOfficeOccupancy(@Param("from") LocalDateTime from, @Param("to") LocalDateTime to);

    @Query("""
        SELECT a.doctor.id, a.doctor.fullName, COUNT(a)
        FROM Appointment a
        WHERE a.status = 'COMPLETED'
          AND (a.startAt >= :from OR cast(:from as timestamp) IS NULL)
          AND (a.startAt <= :to OR cast(:to as timestamp) IS NULL)
        GROUP BY a.doctor.id, a.doctor.fullName
        ORDER BY COUNT(a) DESC
    """)
    List<Object[]> findDoctorProductivity(@Param("from") LocalDateTime from, @Param("to") LocalDateTime to);

    @Query("""
        SELECT a.patient.id, a.patient.fullName, COUNT(a)
        FROM Appointment a
        WHERE a.status = 'NO_SHOW'
          AND (a.startAt >= :from OR cast(:from as timestamp) IS NULL)
          AND (a.startAt <= :to OR cast(:to as timestamp) IS NULL)
        GROUP BY a.patient.id, a.patient.fullName
        ORDER BY COUNT(a) DESC
    """)
    List<Object[]> findNoShowPatients(@Param("from") LocalDateTime from, @Param("to") LocalDateTime to);

    @Query("""
        SELECT a.doctor.specialty.name, COUNT(a)
        FROM Appointment a
        WHERE a.status IN ('CANCELLED', 'NO_SHOW')
          AND (a.startAt >= :from OR cast(:from as timestamp) IS NULL)
          AND (a.startAt <= :to OR cast(:to as timestamp) IS NULL)
        GROUP BY a.doctor.specialty.name
    """)
    List<Object[]> countCancelledAndNoShowBySpecialty(@Param("from") LocalDateTime from, @Param("to") LocalDateTime to);
}