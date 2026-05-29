package com.universidad.reservas.service;

import com.universidad.reservas.dto.request.LoginRequest;
import com.universidad.reservas.dto.request.RegisterRequest;
import com.universidad.reservas.entity.Patient;
import com.universidad.reservas.entity.User;
import com.universidad.reservas.entity.enums.Role;
import com.universidad.reservas.repository.PatientRepository;
import com.universidad.reservas.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthenticationService {

    private final UserRepository userRepository;
    private final PatientRepository patientRepository;
    private final PasswordEncoder passwordEncoder;

    public User authenticate(LoginRequest request) {
        User user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new RuntimeException("Contraseña incorrecta");
        }

        return user;
    }

    public User register(RegisterRequest request) {
        // Validar duplicados en users
        if (userRepository.findByEmail(request.getEmail()).isPresent()) {
            throw new RuntimeException("El email ya está registrado en users");
        }

        // Validar duplicados en patients
        if (patientRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("El email ya está registrado en patients");
        }
        if (patientRepository.existsByDocumentNumber(request.getDocumentNumber())) {
            throw new RuntimeException("El número de documento ya está registrado");
        }

        // Guardar en tabla users
        User user = User.builder()
                .username(request.getEmail())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .role(Role.PATIENT)
                .build();
        userRepository.save(user);

        // Guardar en tabla patients
        Patient patient = Patient.builder()
                .fullName(request.getName())
                .email(request.getEmail())
                .documentNumber(request.getDocumentNumber())
                .phone(request.getPhone())
                .build();
        patientRepository.save(patient);

        return user;
    }
}