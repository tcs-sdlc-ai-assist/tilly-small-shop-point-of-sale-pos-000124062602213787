package com.tillypos.controller;

import com.tillypos.exception.ConflictException;
import com.tillypos.model.User;
import com.tillypos.model.dto.UserRequest;
import com.tillypos.model.dto.UserResponse;
import com.tillypos.repository.UserRepository;
import com.tillypos.service.AuthService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserRepository userRepository;
    private final AuthService authService;

    public UserController(UserRepository userRepository, AuthService authService) {
        this.userRepository = userRepository;
        this.authService = authService;
    }

    @GetMapping("")
    @PreAuthorize("hasRole('OWNER')")
    public ResponseEntity<List<UserResponse>> getAllUsers() {
        List<UserResponse> users = userRepository.findAll().stream()
                .map(u -> new UserResponse(u.getId(), u.getName(), u.getRole()))
                .toList();
        return ResponseEntity.ok(users);
    }

    @PostMapping("")
    @PreAuthorize("hasRole('OWNER')")
    public ResponseEntity<UserResponse> createUser(@RequestBody @Valid UserRequest request) {
        userRepository.findByName(request.name()).ifPresent(existing -> {
            throw new ConflictException("User with name '" + request.name() + "' already exists");
        });

        User user = new User(null, request.name(), authService.hashPin(request.pin()), request.role());
        User saved = userRepository.save(user);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new UserResponse(saved.getId(), saved.getName(), saved.getRole()));
    }
}
