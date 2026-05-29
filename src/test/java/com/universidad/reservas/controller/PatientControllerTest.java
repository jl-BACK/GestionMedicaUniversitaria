package com.universidad.reservas.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.universidad.reservas.dto.request.CreatePatientRequest;
import com.universidad.reservas.dto.response.PatientResponse;
import com.universidad.reservas.entity.enums.PatientStatus;
import com.universidad.reservas.exception.GlobalExceptionHandler;
import com.universidad.reservas.exception.ResourceNotFoundException;
import com.universidad.reservas.service.PatientService;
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

@WebMvcTest(PatientController.class)
@Import(GlobalExceptionHandler.class)
@AutoConfigureMockMvc(addFilters = false)
class PatientControllerTest {

    @Autowired MockMvc mockMvc;
    @Autowired ObjectMapper objectMapper;
    @MockBean PatientService patientService;
    @MockBean JwtService jwtService;
    @MockBean UserDetailsService userDetailsService;

    @Test
    void shouldCreatePatient() throws Exception {
        CreatePatientRequest req = new CreatePatientRequest();
        req.setDocumentNumber("12345678");
        req.setFullName("Juan Pérez");
        req.setEmail("juan@test.com");

        PatientResponse response = PatientResponse.builder()
                .id(1L).documentNumber("12345678").fullName("Juan Pérez")
                .email("juan@test.com").status(PatientStatus.ACTIVE).build();
        when(patientService.create(any())).thenReturn(response);

        mockMvc.perform(post("/api/patients")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.documentNumber").value("12345678"));
    }

    @Test
    void shouldReturn400WhenEmailInvalid() throws Exception {
        CreatePatientRequest req = new CreatePatientRequest();
        req.setDocumentNumber("123");
        req.setFullName("Juan");
        req.setEmail("not-an-email");

        mockMvc.perform(post("/api/patients")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldReturn404WhenPatientNotFound() throws Exception {
        when(patientService.findById(99L)).thenThrow(new ResourceNotFoundException("Paciente", 99L));
        mockMvc.perform(get("/api/patients/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldReturnAllPatients() throws Exception {
        PatientResponse p = PatientResponse.builder().id(1L).fullName("Ana").build();
        when(patientService.findAll()).thenReturn(List.of(p));

        mockMvc.perform(get("/api/patients"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));
    }
}
