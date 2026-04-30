package com.poirs.operation.repository;

import com.poirs.operation.model.Operation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OperationRepository extends JpaRepository<Operation, Long> {
    List<Operation> findByInvestorId(Long investorId);
}
