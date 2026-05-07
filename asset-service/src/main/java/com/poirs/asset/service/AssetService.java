package com.poirs.asset.service;

import com.poirs.asset.model.Asset;
import com.poirs.asset.repository.AssetRepository;
import com.poirs.common.dto.AssetDTO;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
public class AssetService {
    private final AssetRepository assetRepository;

    public AssetService(AssetRepository assetRepository) {
        this.assetRepository = assetRepository;
    }

    public Page<AssetDTO> getAllAssets(Pageable pageable, String category) {
        Page<Asset> assets = StringUtils.hasText(category)
                ? assetRepository.findByCategoryIgnoreCase(category, pageable)
                : assetRepository.findAll(pageable);
        return assets.map(this::toDto);
    }

    @Cacheable(value = "assets", key = "#id")
    public AssetDTO getAssetById(Long id) {
        return toDto(findAsset(id));
    }

    public Double getCurrentPrice(Long id) {
        return findAsset(id).getCurrentPrice();
    }

    public AssetDTO createAsset(AssetDTO assetDto) {
        Asset asset = fromDto(assetDto);
        asset.setId(null);
        return toDto(assetRepository.save(asset));
    }

    @Transactional
    @CacheEvict(value = "assets", key = "#id")
    public AssetDTO updateAsset(Long id, AssetDTO update) {
        Asset asset = findAsset(id);

        if (update.getTicker() != null) {
            asset.setTicker(update.getTicker());
        }
        if (update.getName() != null) {
            asset.setName(update.getName());
        }
        if (update.getCurrentPrice() != null) {
            asset.setCurrentPrice(update.getCurrentPrice());
        }
        if (update.getCategory() != null) {
            asset.setCategory(update.getCategory());
        }

        return toDto(assetRepository.save(asset));
    }

    @Transactional
    @CacheEvict(value = "assets", key = "#id")
    public void deleteAsset(Long id) {
        assetRepository.delete(findAsset(id));
    }

    private Asset findAsset(Long id) {
        return assetRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Asset with ID " + id + " was not found"));
    }

    private AssetDTO toDto(Asset asset) {
        return new AssetDTO(
                asset.getId(),
                asset.getTicker(),
                asset.getName(),
                asset.getCurrentPrice(),
                asset.getCategory());
    }

    private Asset fromDto(AssetDTO dto) {
        return new Asset(
                dto.getId(),
                dto.getTicker(),
                dto.getName(),
                dto.getCurrentPrice(),
                dto.getCategory());
    }
}
