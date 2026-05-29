package com.universidad.reservas.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.universidad.reservas.dto.request.CancelAppointmentRequest;
import com.universidad.reservas.dto.request.CreateAppointmentRequest;
import com.universidad.reservas.dto.response.AppointmentResponse;
import com.universidad.reservas.entity.enums.AppointmentStatus;
import com.universidad.reservas.exception.BusinessException;
import com.universidad.reservas.exception.ConflictException;
import com.universidad.reservas.exception.GlobalExceptionHandler;
import com.universidad.reservas.exception.ResourceNotFoundException;
import com.universidad.reservas.service.AppointmentService;
import com.universidad.reservas.security.JwtService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.servlet.HandlerExceptionResolver;

import java.time.LocalDateTime;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AppointmentController.class)
@Import(GlobalExceptionHandler.class)
@AutoConfigureMockMvc(addFilters = false)
class AppointmentControllerTest {

    @Autowired MockMvc mockMvc;
    @Autowired ObjectMapper objectMapper;
    @MockBean AppointmentService appointmentService;
    @MockBean JwtService jwtService;
    @MockBean UserDetailsService userDetailsService;

    @Test
    void shouldCreateAppointmentSuccessfully() throws Exception {
        CreateAppointmentRequest request = new CreateAppointmentRequest();
        request.setPatientId(1L);
        request.setDoctorId(1L);
        request.setOfficeId(1L);
        request.setAppointmentTypeId(1L);
        request.setStartAt(LocalDateTime.now().plusDays(1));

        AppointmentResponse response = AppointmentResponse.builder()
                .id(1L).status(AppointmentStatus.SCHEDULED).build();
        when(appointmentService.create(any())).thenReturn(response);

        mockMvc.perform(post("/api/appointments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.status").value("SCHEDULED"));
    }

    @Test
    void shouldReturn400WhenMissingFields() throws Exception {
        mockMvc.perform(post("/api/appointments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldReturn404WhenAppointmentNotFound() throws Exception {
        when(appointmentService.findById(99L)).thenThrow(new ResourceNotFoundException("Cita", 99L));
        mockMvc.perform(get("/api/appointments/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldReturn409WhenConflict() throws Exception {
        CreateAppointmentRequest request = new CreateAppointmentRequest();
        request.setPatientId(1L);
        request.setDoctorId(1L);
        request.setOfficeId(1L);
        request.setAppointmentTypeId(1L);
        request.setStartAt(LocalDateTime.now().plusDays(1));

        when(appointmentService.create(any())).thenThrow(new ConflictException("Conflicto de horario"));

        mockMvc.perform(post("/api/appointments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict());
    }

    @Test
    void shouldCancelAppointment() throws Exception {
        CancelAppointmentRequest req = new CancelAppointmentRequest();
        req.setCancellationReason("No puedo asistir");

        AppointmentResponse response = AppointmentResponse.builder()
                .id(1L).status(AppointmentStatus.CANCELLED).build();
        when(appointmentService.cancel(anyLong(), any())).thenReturn(response);

        mockMvc.perform(put("/api/appointments/1/cancel")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CANCELLED"));
    }

    @Test
    void shouldReturn422WhenBusinessRuleViolated() throws Exception {
        when(appointmentService.confirm(1L)).thenThrow(new BusinessException("Estado inválido"));
        mockMvc.perform(put("/api/appointments/1/confirm"))
                .andExpect(status().isUnprocessableEntity());
    }
}
