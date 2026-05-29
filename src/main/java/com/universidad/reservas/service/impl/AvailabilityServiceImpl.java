package com.universidad.reservas.service.impl;

import com.universidad.reservas.dto.response.AvailabilitySlotResponse;
import com.universidad.reservas.entity.Appointment;
import com.universidad.reservas.entity.AppointmentType;
import com.universidad.reservas.entity.DoctorSchedule;
import com.universidad.reservas.exception.ResourceNotFoundException;
import com.universidad.reservas.repository.AppointmentRepository;
import com.universidad.reservas.repository.AppointmentTypeRepository;
import com.universidad.reservas.repository.DoctorRepository;
import com.universidad.reservas.repository.DoctorScheduleRepository;
import com.universidad.reservas.service.AvailabilityService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AvailabilityServiceImpl implements AvailabilityService {

    private final DoctorRepository doctorRepository;
    private final DoctorScheduleRepository doctorScheduleRepository;
    private final AppointmentRepository appointmentRepository;
    private final AppointmentTypeRepository appointmentTypeRepository;

    /**
     * Calcula los huecos de tiempo disponibles para un doctor cruzando su horario y citas existentes.
     */
    @Override
    public List<AvailabilitySlotResponse> getAvailableSlots(Long doctorId, LocalDate date, Long appointmentTypeId) {
        if (!doctorRepository.existsById(doctorId)) {
            throw new ResourceNotFoundException("Doctor", doctorId);
        }
        AppointmentType type = appointmentTypeRepository.findById(appointmentTypeId)
                .orElseThrow(() -> new ResourceNotFoundException("Tipo de cita", appointmentTypeId));

        List<DoctorSchedule> schedules = doctorScheduleRepository
                .findByDoctorIdAndDayOfWeek(doctorId, date.getDayOfWeek());

        if (schedules.isEmpty()) return List.of();

        LocalDateTime dayStart = date.atStartOfDay();
        LocalDateTime dayEnd = date.plusDays(1).atStartOfDay();
        List<Appointment> existing = appointmentRepository.findDoctorAppointmentsInDay(doctorId, dayStart, dayEnd);

        int duration = type.getDurationMinutes();
        List<AvailabilitySlotResponse> slots = new ArrayList<>();

        for (DoctorSchedule schedule : schedules) {
            LocalTime cursor = schedule.getStartTime();
            LocalTime scheduleEnd = schedule.getEndTime();

            while (!cursor.plusMinutes(duration).isAfter(scheduleEnd)) {
                LocalDateTime slotStart = date.atTime(cursor);
                LocalDateTime slotEnd = slotStart.plusMinutes(duration);

                // Slot debe ser en el futuro
                if (slotStart.isAfter(LocalDateTime.now())) {
                    boolean occupied = existing.stream().anyMatch(a ->
                            a.getStartAt().isBefore(slotEnd) && a.getEndAt().isAfter(slotStart));
                    if (!occupied) {
                        slots.add(AvailabilitySlotResponse.builder()
                                .startAt(slotStart)
                                .endAt(slotEnd)
                                .build());
                    }
                }
                cursor = cursor.plusMinutes(duration);
            }
        }
        return slots;
    }
}
