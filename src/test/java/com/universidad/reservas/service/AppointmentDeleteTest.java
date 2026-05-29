package com.universidad.reservas.service;

import com.universidad.reservas.entity.*;
import com.universidad.reservas.exception.ResourceNotFoundException;
import com.universidad.reservas.repository.AppointmentRepository;
import com.universidad.reservas.service.impl.AppointmentServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.ArrayList;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AppointmentDeleteTest {

    @Mock AppointmentRepository appointmentRepository;
    @InjectMocks AppointmentServiceImpl appointmentService;

    @Test
    void shouldDeleteAppointment() {
        when(appointmentRepository.existsById(1L)).thenReturn(true);

        assertThatCode(() -> appointmentService.delete(1L)).doesNotThrowAnyException();
        verify(appointmentRepository, times(1)).deleteById(1L);
    }

    @Test
    void shouldThrowWhenNotFound() {
        when(appointmentRepository.existsById(1L)).thenReturn(false);
        assertThatThrownBy(() -> appointmentService.delete(1L))
                .isInstanceOf(ResourceNotFoundException.class);
    }
}
