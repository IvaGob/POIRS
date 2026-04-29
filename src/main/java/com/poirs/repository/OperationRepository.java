package com.poirs.repository;

import com.poirs.model.Operation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OperationRepository extends JpaRepository<Operation, Long> {
    List<Operation> findByInvestor_Id(Long investorId);

    boolean existsByAsset_Id(Long assetId);
}
