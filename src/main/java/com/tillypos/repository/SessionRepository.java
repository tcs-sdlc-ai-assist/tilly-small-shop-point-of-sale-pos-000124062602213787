package com.tillypos.repository;

import com.tillypos.model.Session;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Optional;

@Repository
public interface SessionRepository extends JpaRepository<Session, String> {

    Optional<Session> findByToken(String token);

    void deleteByExpiresAtBefore(LocalDateTime now);
}
