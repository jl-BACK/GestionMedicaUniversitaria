package com.universidad.reservas.service;

import com.universidad.reservas.dto.request.CancelAppointmentRequest;
import com.universidad.reservas.dto.request.CreateAppointmentRequest;
import com.universidad.reservas.dto.response.AppointmentResponse;
import java.util.List;

public interface AppointmentService {
    AppointmentResponse create(CreateAppointmentRequest request);
    AppointmentResponse findById(Long id);
    List<AppointmentResponse> findAll();
    AppointmentResponse confirm(Long id);
    AppointmentResponse cancel(Long id, CancelAppointmentRequest request);
    AppointmentResponse complete(Long id, String observations);
    AppointmentResponse markNoShow(Long id);
    void delete(Long id);
}
