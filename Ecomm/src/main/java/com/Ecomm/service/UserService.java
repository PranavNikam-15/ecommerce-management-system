package com.Ecomm.service;

import com.Ecomm.dto.user.UserResponseDTO;
import com.Ecomm.exception.ResourceNotFoundException;
import com.Ecomm.model.User;
import com.Ecomm.repo.UserRepo;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepo userRepo;

    // Get logged user
    public UserResponseDTO getLoggedUser(User user) {
        return mapToResponseDTO(user);
    }

    // Get User By ID
    @Transactional(readOnly = true)
    public UserResponseDTO getUserById(Long userId) {

        User user = userRepo.findById(userId)
            .orElseThrow(() ->
                new ResourceNotFoundException("User Not Found!")
            );

        return mapToResponseDTO(user);
    }

    // Get All Users
    @Transactional(readOnly = true)
    public List<UserResponseDTO> getAllUsers() {

        List<User> users = userRepo.findAll();
        List<UserResponseDTO> responses = new ArrayList<>();

        for(User user : users) {
            responses.add(mapToResponseDTO(user));
        }

        return responses;
    }

    private UserResponseDTO mapToResponseDTO(User user) {

        UserResponseDTO response = new UserResponseDTO();

        response.setId(user.getId());
        response.setName(user.getName());
        response.setEmail(user.getEmail());
        response.setCreatedAt(user.getCreatedAt());

        return response;
    }
}