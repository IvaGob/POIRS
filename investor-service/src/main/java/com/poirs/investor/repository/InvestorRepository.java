package com.poirs.investor.repository;

import com.poirs.investor.model.Investor;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface InvestorRepository extends JpaRepository<Investor, Long> {
    Optional<Investor> findByEmailIgnoreCase(String email);
}
