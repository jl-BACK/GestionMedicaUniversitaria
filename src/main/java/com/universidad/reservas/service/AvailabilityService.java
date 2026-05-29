package com.universidad.reservas.service;

import com.universidad.reservas.dto.response.AvailabilitySlotResponse;
import java.time.LocalDate;
import java.util.List;

public interface AvailabilityService {
    List<AvailabilitySlotResponse> getAvailableSlots(Long doctorId, LocalDate date, Long appointmentTypeId);
}
