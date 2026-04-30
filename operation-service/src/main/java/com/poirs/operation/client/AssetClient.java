package com.poirs.operation.client;

import com.poirs.common.dto.AssetDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.Map;

@FeignClient(name = "asset-service", url = "${services.asset.url}")
public interface AssetClient {
    @GetMapping("/api/assets/{id}")
    AssetDTO getAsset(@PathVariable Long id);

    @GetMapping("/api/assets/{id}/price")
    Map<String, Double> getAssetPrice(@PathVariable Long id);
}
