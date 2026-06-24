package com.tillypos.service;

import com.tillypos.exception.UnauthorizedException;
import com.tillypos.exception.ValidationException;
import com.tillypos.model.Session;
import com.tillypos.model.User;
import com.tillypos.model.dto.LoginResponse;
import com.tillypos.repository.SessionRepository;
import com.tillypos.repository.UserRepository;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final SessionRepository sessionRepository;
    private final BCryptPasswordEncoder passwordEncoder;
    private final int sessionExpiryHours;

    public AuthService(UserRepository userRepository,
                       SessionRepository sessionRepository,
                       BCryptPasswordEncoder passwordEncoder,
                       @Value("${tilly.session-expiry-hours:8}") int sessionExpiryHours) {
        this.userRepository = userRepository;
        this.sessionRepository = sessionRepository;
        this.passwordEncoder = passwordEncoder;
        this.sessionExpiryHours = sessionExpiryHours;
    }

    @Transactional
    public LoginResponse login(String pin) {
        if (pin == null || !pin.matches("^\\d{4,6}$")) {
            throw new ValidationException("PIN must be 4-6 digits");
        }

        List<User> users = userRepository.findAll();
        for (User user : users) {
            if (passwordEncoder.matches(pin, user.getPinHash())) {
                LocalDateTime now = LocalDateTime.now();
                Session session = new Session(
                        UUID.randomUUID().toString(),
                        user,
                        now,
                        now.plusHours(sessionExpiryHours)
                );
                sessionRepository.save(session);
                return new LoginResponse(
                        user.getId(),
                        user.getName(),
                        user.getRole(),
                        session.getToken()
                );
            }
        }

        throw new UnauthorizedException("Invalid PIN");
    }

    @Transactional
    public void logout(String token) {
        sessionRepository.deleteById(token);
    }

    @Transactional(readOnly = true)
    public User getSessionUser(String token) {
        Session session = sessionRepository.findByToken(token)
                .orElseThrow(() -> new UnauthorizedException("Invalid session"));

        if (session.getExpiresAt().isBefore(LocalDateTime.now())) {
            throw new UnauthorizedException("Session expired");
        }

        return session.getUser();
    }

    public String hashPin(String pin) {
        return passwordEncoder.encode(pin);
    }
}
