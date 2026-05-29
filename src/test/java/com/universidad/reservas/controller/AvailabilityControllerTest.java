package com.universidad.reservas.controller;

import com.universidad.reservas.dto.response.AvailabilitySlotResponse;
import com.universidad.reservas.exception.GlobalExceptionHandler;
import com.universidad.reservas.exception.ResourceNotFoundException;
import com.universidad.reservas.service.AvailabilityService;
import com.universidad.reservas.security.JwtService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.servlet.HandlerExceptionResolver;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AvailabilityController.class)
@Import(GlobalExceptionHandler.class)
@AutoConfigureMockMvc(addFilters = false)
class AvailabilityControllerTest {

    @Autowired MockMvc mockMvc;
    @MockBean AvailabilityService availabilityService;
    @MockBean JwtService jwtService;
    @MockBean UserDetailsService userDetailsService;

    @Test
    void shouldReturnAvailableSlots() throws Exception {
        LocalDateTime start = LocalDate.now().plusDays(1).atTime(9, 0);
        AvailabilitySlotResponse slot = AvailabilitySlotResponse.builder()
                .startAt(start).endAt(start.plusMinutes(30)).build();
        when(availabilityService.getAvailableSlots(anyLong(), any(), anyLong())).thenReturn(List.of(slot));

        mockMvc.perform(get("/api/availability/doctors/1")
                        .param("date", LocalDate.now().plusDays(1).toString())
                        .param("appointmentTypeId", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));
    }

    @Test
    void shouldReturn404WhenDoctorNotFound() throws Exception {
        when(availabilityService.getAvailableSlots(anyLong(), any(), anyLong()))
                .thenThrow(new ResourceNotFoundException("Doctor", 99L));

        mockMvc.perform(get("/api/availability/doctors/99")
                        .param("date", LocalDate.now().plusDays(1).toString())
                        .param("appointmentTypeId", "1"))
                .andExpect(status().isNotFound());
    }
}
