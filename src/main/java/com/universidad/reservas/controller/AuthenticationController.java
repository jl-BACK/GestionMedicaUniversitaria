package com.universidad.reservas.controller;

import com.universidad.reservas.dto.request.LoginRequest;
import com.universidad.reservas.dto.request.RegisterRequest;
import com.universidad.reservas.dto.response.LoginResponse;
import com.universidad.reservas.entity.User;
import com.universidad.reservas.security.JwtService;
import com.universidad.reservas.service.AuthenticationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Controlador para gestionar la autenticación y registro de usuarios.
 */
@RequestMapping("/api/auth")
@RestController
@RequiredArgsConstructor
public class AuthenticationController {

    private final JwtService jwtService;
    private final AuthenticationService authenticationService;
    private final PasswordEncoder passwordEncoder;

    /**
     * Autentica a un usuario y genera un token JWT para acceso seguro.
     *
     * @param loginRequest Credenciales de acceso (email y contraseña).
     * @return Respuesta con el token JWT y su tiempo de expiración.
     */
    @PostMapping("/login")
    public ResponseEntity<LoginResponse> authenticate(@RequestBody LoginRequest loginRequest) {
        User authenticatedUser = authenticationService.authenticate(loginRequest);

        String jwtToken = jwtService.generateToken(authenticatedUser);

        LoginResponse loginResponse = LoginResponse.builder()
                .token(jwtToken)
                .expiresIn(jwtService.getExpirationTime())
                .build();

        return ResponseEntity.ok(loginResponse);
    }

    /**
     * Registra un nuevo usuario en el sistema y retorna su token JWT.
     *
     * @param registerRequest Datos del nuevo usuario a registrar.
     * @return Respuesta con el token JWT generado para el nuevo usuario.
     */
    @PostMapping("/register")
    public ResponseEntity<LoginResponse> register(@RequestBody RegisterRequest registerRequest) {
        User newUser = authenticationService.register(registerRequest);

        String jwtToken = jwtService.generateToken(newUser);

        LoginResponse loginResponse = LoginResponse.builder()
                .token(jwtToken)
                .expiresIn(jwtService.getExpirationTime())
                .build();

        return ResponseEntity.ok(loginResponse);
    }
}
