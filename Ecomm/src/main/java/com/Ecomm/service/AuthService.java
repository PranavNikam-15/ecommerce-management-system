package com.Ecomm.service;

import com.Ecomm.dto.auth.AuthResponseDTO;
import com.Ecomm.dto.auth.LoginRequestDTO;
import com.Ecomm.dto.user.UserRequestDTO;
import com.Ecomm.dto.user.UserResponseDTO;
import com.Ecomm.exception.DuplicateResourceException;
import com.Ecomm.exception.ResourceNotFoundException;
import com.Ecomm.model.Role;
import com.Ecomm.model.User;
import com.Ecomm.repo.RoleRepo;
import com.Ecomm.repo.UserRepo;
import com.Ecomm.util.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepo userRepo;
    private final RoleRepo roleRepo;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;

    @Transactional
    public UserResponseDTO register(UserRequestDTO request) {

        if(userRepo.existsByEmail(request.getEmail())) {
            throw new DuplicateResourceException(
                "Email is already registered!"
            );
        }

        Role customerRole = roleRepo
             .findByName("ROLE_USER")
             .orElseThrow(() ->
                 new ResourceNotFoundException(
                     "CUSTOMER role not found!"
                 )
             );

        User user = new User();

        user.setName(request.getName());
        user.setEmail(request.getEmail());
        user.setPassword(
            passwordEncoder.encode(request.getPassword())
        );

        user.getRoles().add(customerRole);
        User savedUser = userRepo.save(user);
        return mapToResponse(savedUser);
    }

    public AuthResponseDTO login(LoginRequestDTO request) {

        authenticationManager.authenticate(
            new UsernamePasswordAuthenticationToken(
                request.getEmail(),
                request.getPassword()
            )
        );

        User user = userRepo
            .findByEmail(request.getEmail())
            .orElseThrow(() ->
                new ResourceNotFoundException("User not found!")
            );

        String token = jwtUtil.generateAccessToken(user);

        return new AuthResponseDTO(
            token,
            "Bearer",
            mapToResponse(user)
        );
    }

    private UserResponseDTO mapToResponse(User user) {

        return new UserResponseDTO(
            user.getId(),
            user.getName(),
            user.getEmail(),
            user.getCreatedAt()
        );
    }
}