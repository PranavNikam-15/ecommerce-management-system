package com.Ecomm.controller;

import com.Ecomm.dto.user.UserResponseDTO;
import com.Ecomm.model.User;
import com.Ecomm.service.UserService;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping("/me")
    public ResponseEntity<UserResponseDTO> getMe(
            @AuthenticationPrincipal User user) {

        return ResponseEntity.ok(
            userService.getLoggedUser(user)
        );
    }

    // Get User By ID
    @GetMapping("/{id}")
    public ResponseEntity<UserResponseDTO> getUserById(
        @PathVariable Long id) {

        UserResponseDTO response =
            userService.getUserById(id);

        return ResponseEntity.ok(response);
    }

    // Get All Users
    @GetMapping
    public ResponseEntity<List<UserResponseDTO>> getAllUsers() {

        List<UserResponseDTO> response =
            userService.getAllUsers();

        return ResponseEntity.ok(response);
    }
}