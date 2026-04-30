package com.poirs.asset.repository;

import com.poirs.asset.model.Asset;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AssetRepository extends JpaRepository<Asset, Long> {
    Page<Asset> findByCategoryIgnoreCase(String category, Pageable pageable);

    Optional<Asset> findByTickerIgnoreCase(String ticker);
}
