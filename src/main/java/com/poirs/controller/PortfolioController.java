package com.poirs.controller;

import com.poirs.dto.OperationRequestDTO;
import com.poirs.model.Asset;
import com.poirs.model.Investor;
import com.poirs.model.Operation;
import com.poirs.service.PortfolioService;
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

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class PortfolioController {
    private final PortfolioService portfolioService;

    public PortfolioController(PortfolioService portfolioService) {
        this.portfolioService = portfolioService;
    }

    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> health() {
        Map<String, String> response = new HashMap<>();
        response.put("status", "UP");
        response.put("service", "Portfolio Management System");
        return ResponseEntity.ok(response);
    }

    @GetMapping("/investors")
    public ResponseEntity<List<Investor>> getAllInvestors() {
        return ResponseEntity.ok(portfolioService.getAllInvestors());
    }

    @GetMapping("/investors/{id}")
    public ResponseEntity<Investor> getInvestor(@PathVariable Long id) {
        return ResponseEntity.ok(portfolioService.getInvestorById(id));
    }

    @PostMapping("/investors")
    public ResponseEntity<Investor> createInvestor(@Valid @RequestBody Investor investor) {
        Investor created = portfolioService.createInvestor(investor);
        return new ResponseEntity<>(created, HttpStatus.CREATED);
    }

    @PutMapping("/investors/{id}")
    public ResponseEntity<Investor> updateInvestor(@PathVariable Long id, @Valid @RequestBody Investor investor) {
        return ResponseEntity.ok(portfolioService.updateInvestor(id, investor));
    }

    @GetMapping("/assets")
    public ResponseEntity<Page<Asset>> getAllAssets(
            @ParameterObject Pageable pageable,
            @RequestParam(required = false) String category) {
        return ResponseEntity.ok(portfolioService.getAllAssets(pageable, category));
    }

    @PostMapping("/assets")
    public ResponseEntity<Asset> createAsset(@Valid @RequestBody Asset asset) {
        Asset created = portfolioService.createAsset(asset);
        return new ResponseEntity<>(created, HttpStatus.CREATED);
    }

    @GetMapping("/assets/{id}")
    public ResponseEntity<Asset> getAsset(@PathVariable Long id) {
        return ResponseEntity.ok(portfolioService.getAssetById(id));
    }

    @DeleteMapping("/assets/{id}")
    public ResponseEntity<Void> deleteAsset(@PathVariable Long id) {
        portfolioService.deleteAsset(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/operations")
    public ResponseEntity<List<Operation>> getAllOperations() {
        return ResponseEntity.ok(portfolioService.getAllOperations());
    }

    @GetMapping("/operations/{id}")
    public ResponseEntity<Operation> getOperation(@PathVariable Long id) {
        return ResponseEntity.ok(portfolioService.getOperationById(id));
    }

    @GetMapping("/investors/{investorId}/operations")
    public ResponseEntity<List<Operation>> getInvestorOperations(@PathVariable Long investorId) {
        return ResponseEntity.ok(portfolioService.getInvestorOperations(investorId));
    }

    @PostMapping("/operations")
    public ResponseEntity<Operation> createOperation(@Valid @RequestBody OperationRequestDTO request) {
        Operation result = portfolioService.executeOperation(request);
        return new ResponseEntity<>(result, HttpStatus.CREATED);
    }
}
