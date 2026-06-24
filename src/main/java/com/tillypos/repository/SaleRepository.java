package com.tillypos.repository;

import com.tillypos.model.Sale;
import com.tillypos.model.enums.SaleStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface SaleRepository extends JpaRepository<Sale, Long> {

    List<Sale> findByCreatedAtBetweenAndStatus(LocalDateTime start, LocalDateTime end, SaleStatus status);
}
