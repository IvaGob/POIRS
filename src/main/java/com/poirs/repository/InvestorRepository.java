package com.poirs.repository;

import com.poirs.model.Investor;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface InvestorRepository extends JpaRepository<Investor, Long> {
    Optional<Investor> findByEmailIgnoreCase(String email);
}
