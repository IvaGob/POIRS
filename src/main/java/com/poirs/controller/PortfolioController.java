package com.poirs.controller;

import com.poirs.dto.OperationRequestDTO;
import com.poirs.model.*;
import com.poirs.service.PortfolioService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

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

    // ========== Health Check ==========
    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> health() {
        Map<String, String> response = new HashMap<>();
        response.put("status", "UP");
        response.put("service", "Portfolio Management System");
        return ResponseEntity.ok(response);
    }

    // ========== Investor Endpoints ==========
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

    // ========== Asset Endpoints ==========
    @GetMapping("/assets")
    public ResponseEntity<List<Asset>> getAllAssets() {
        return ResponseEntity.ok(portfolioService.getAllAssets());
    }

    @GetMapping("/assets/{id}")
    public ResponseEntity<Asset> getAsset(@PathVariable Long id) {
        return ResponseEntity.ok(portfolioService.getAssetById(id));
    }

    // ========== Operation Endpoints ==========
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
