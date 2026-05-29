package com.universidad.reservas.service;

import com.universidad.reservas.dto.request.CreateAppointmentTypeRequest;
import com.universidad.reservas.dto.response.AppointmentTypeResponse;
import java.util.List;

public interface AppointmentTypeService {
    AppointmentTypeResponse create(CreateAppointmentTypeRequest request);
    List<AppointmentTypeResponse> findAll();
}
