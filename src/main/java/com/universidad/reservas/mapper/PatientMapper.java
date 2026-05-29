package com.universidad.reservas.mapper;

import com.universidad.reservas.dto.response.PatientResponse;
import com.universidad.reservas.entity.Patient;
import org.springframework.stereotype.Component;

@Component
public class PatientMapper {
    public PatientResponse toResponse(Patient p) {
        return PatientResponse.builder()
                .id(p.getId())
                .documentNumber(p.getDocumentNumber())
                .fullName(p.getFullName())
                .email(p.getEmail())
                .phone(p.getPhone())
                .status(p.getStatus())
                .createdAt(p.getCreatedAt())
                .updatedAt(p.getUpdatedAt())
                .build();
    }
}
