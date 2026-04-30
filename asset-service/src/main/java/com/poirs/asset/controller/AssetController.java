package com.poirs.asset.controller;

import com.poirs.asset.service.AssetService;
import com.poirs.common.dto.AssetDTO;
import jakarta.validation.Valid;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/assets")
public class AssetController {
    private final AssetService assetService;

    public AssetController(AssetService assetService) {
        this.assetService = assetService;
    }

    @GetMapping("/health")
    public Map<String, String> health() {
        return Map.of("status", "UP", "service", "Asset-Service");
    }

    @GetMapping
    public Page<AssetDTO> getAllAssets(
            @ParameterObject Pageable pageable,
            @RequestParam(required = false) String category) {
        return assetService.getAllAssets(pageable, category);
    }

    @GetMapping("/{id}")
    public AssetDTO getAsset(@PathVariable Long id) {
        return assetService.getAssetById(id);
    }

    @GetMapping("/{id}/price")
    public Map<String, Double> getAssetPrice(@PathVariable Long id) {
        return Map.of("price", assetService.getCurrentPrice(id));
    }

    @PostMapping
    public ResponseEntity<AssetDTO> createAsset(@Valid @RequestBody AssetDTO asset) {
        return new ResponseEntity<>(assetService.createAsset(asset), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public AssetDTO updateAsset(@PathVariable Long id, @Valid @RequestBody AssetDTO asset) {
        return assetService.updateAsset(id, asset);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAsset(@PathVariable Long id) {
        assetService.deleteAsset(id);
        return ResponseEntity.noContent().build();
    }
}
