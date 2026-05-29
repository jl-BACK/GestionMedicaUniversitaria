package com.universidad.reservas.mapper;

import com.universidad.reservas.dto.response.DoctorResponse;
import com.universidad.reservas.entity.Doctor;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DoctorMapper {
    private final SpecialtyMapper specialtyMapper;

    public DoctorResponse toResponse(Doctor d) {
        return DoctorResponse.builder()
                .id(d.getId())
                .licenseNumber(d.getLicenseNumber())
                .fullName(d.getFullName())
                .email(d.getEmail())
                .phone(d.getPhone())
                .specialty(specialtyMapper.toResponse(d.getSpecialty()))
                .status(d.getStatus())
                .createdAt(d.getCreatedAt())
                .updatedAt(d.getUpdatedAt())
                .build();
    }
}
