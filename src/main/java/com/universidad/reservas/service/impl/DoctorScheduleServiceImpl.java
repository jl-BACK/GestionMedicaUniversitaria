package com.universidad.reservas.service.impl;

import com.universidad.reservas.dto.request.CreateDoctorScheduleRequest;
import com.universidad.reservas.dto.response.DoctorScheduleResponse;
import com.universidad.reservas.entity.Doctor;
import com.universidad.reservas.entity.DoctorSchedule;
import com.universidad.reservas.exception.BusinessException;
import com.universidad.reservas.exception.ResourceNotFoundException;
import com.universidad.reservas.mapper.DoctorScheduleMapper;
import com.universidad.reservas.repository.DoctorRepository;
import com.universidad.reservas.repository.DoctorScheduleRepository;
import com.universidad.reservas.service.DoctorScheduleService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class DoctorScheduleServiceImpl implements DoctorScheduleService {

    private final DoctorScheduleRepository doctorScheduleRepository;
    private final DoctorRepository doctorRepository;
    private final DoctorScheduleMapper doctorScheduleMapper;

    /**
     * Registra un nuevo turno de disponibilidad para un médico especialista.
     */
    @Override
    public DoctorScheduleResponse create(Long doctorId, CreateDoctorScheduleRequest request) {
        Doctor doctor = doctorRepository.findById(doctorId)
                .orElseThrow(() -> new ResourceNotFoundException("Doctor", doctorId));

        if (request.getStartTime().isAfter(request.getEndTime()) || request.getStartTime().equals(request.getEndTime())) {
            throw new BusinessException("La hora de inicio debe ser anterior a la hora de fin");
        }

        DoctorSchedule schedule = DoctorSchedule.builder()
                .doctor(doctor)
                .dayOfWeek(request.getDayOfWeek())
                .startTime(request.getStartTime())
                .endTime(request.getEndTime())
                .build();
        return doctorScheduleMapper.toResponse(doctorScheduleRepository.save(schedule));
    }

    /**
     * Recupera todos los horarios laborales configurados para un doctor.
     */
    @Override
    @Transactional(readOnly = true)
    public List<DoctorScheduleResponse> findByDoctorId(Long doctorId) {
        if (!doctorRepository.existsById(doctorId)) {
            throw new ResourceNotFoundException("Doctor", doctorId);
        }
        return doctorScheduleRepository.findByDoctorId(doctorId)
                .stream().map(doctorScheduleMapper::toResponse).toList();
    }
}
