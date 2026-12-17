package com.Ecomm.controller;

import com.Ecomm.dto.auth.AuthResponseDTO;
import com.Ecomm.dto.auth.LoginRequestDTO;
import com.Ecomm.dto.user.UserRequestDTO;
import com.Ecomm.dto.user.UserResponseDTO;
import com.Ecomm.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    public ResponseEntity<UserResponseDTO> register(
            @Valid @RequestBody UserRequestDTO request) {

        UserResponseDTO response = authService.register(request);

        return ResponseEntity
             .status(HttpStatus.CREATED)
             .body(response);
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponseDTO> login(
            @Valid @RequestBody LoginRequestDTO request) {

        AuthResponseDTO response = authService.login(request);

        return ResponseEntity.ok(response);
    }
}