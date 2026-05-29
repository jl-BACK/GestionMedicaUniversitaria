package com.universidad.reservas.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.universidad.reservas.dto.request.CreateDoctorRequest;
import com.universidad.reservas.dto.response.DoctorResponse;
import com.universidad.reservas.dto.response.SpecialtyResponse;
import com.universidad.reservas.entity.enums.PatientStatus;
import com.universidad.reservas.exception.GlobalExceptionHandler;
import com.universidad.reservas.exception.ResourceNotFoundException;
import com.universidad.reservas.service.DoctorService;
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

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(DoctorController.class)
@Import(GlobalExceptionHandler.class)
@AutoConfigureMockMvc(addFilters = false)
class DoctorControllerTest {

    @Autowired MockMvc mockMvc;
    @Autowired ObjectMapper objectMapper;
    @MockBean DoctorService doctorService;
    @MockBean JwtService jwtService;
    @MockBean UserDetailsService userDetailsService;

    @Test
    void shouldCreateDoctor() throws Exception {
        CreateDoctorRequest req = new CreateDoctorRequest();
        req.setLicenseNumber("LIC-001");
        req.setFullName("Dr. García");
        req.setEmail("garcia@med.com");
        req.setSpecialtyId(1L);

        DoctorResponse response = DoctorResponse.builder()
                .id(1L).licenseNumber("LIC-001").fullName("Dr. García")
                .specialty(SpecialtyResponse.builder().id(1L).name("General").build())
                .status(PatientStatus.ACTIVE).build();
        when(doctorService.create(any())).thenReturn(response);

        mockMvc.perform(post("/api/doctors")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.licenseNumber").value("LIC-001"));
    }

    @Test
    void shouldReturn404WhenDoctorNotFound() throws Exception {
        when(doctorService.findById(99L)).thenThrow(new ResourceNotFoundException("Doctor", 99L));
        mockMvc.perform(get("/api/doctors/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldReturnAllDoctors() throws Exception {
        DoctorResponse d = DoctorResponse.builder().id(1L).fullName("Dr. A").build();
        when(doctorService.findAll()).thenReturn(List.of(d));

        mockMvc.perform(get("/api/doctors"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));
    }
}
