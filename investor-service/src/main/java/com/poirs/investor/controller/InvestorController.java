package com.poirs.investor.controller;

import com.poirs.common.dto.BalanceUpdateRequest;
import com.poirs.common.dto.InvestorDTO;
import com.poirs.investor.service.InvestorService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/investors")
public class InvestorController {
    private final InvestorService investorService;

    public InvestorController(InvestorService investorService) {
        this.investorService = investorService;
    }

    @GetMapping("/health")
    public Map<String, String> health() {
        return Map.of("status", "UP", "service", "Investor-Service");
    }

    @GetMapping
    public List<InvestorDTO> getAllInvestors() {
        return investorService.getAllInvestors();
    }

    @GetMapping("/{id}")
    public InvestorDTO getInvestor(@PathVariable Long id) {
        return investorService.getInvestorById(id);
    }

    @PostMapping
    public ResponseEntity<InvestorDTO> createInvestor(@Valid @RequestBody InvestorDTO investor) {
        return new ResponseEntity<>(investorService.createInvestor(investor), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public InvestorDTO updateInvestor(@PathVariable Long id, @Valid @RequestBody InvestorDTO investor) {
        return investorService.updateInvestor(id, investor);
    }

    @GetMapping("/{id}/balance-check")
    public Map<String, Boolean> hasEnoughBalance(@PathVariable Long id, @RequestParam Double amount) {
        return Map.of("enough", investorService.hasEnoughBalance(id, amount));
    }

    @PostMapping("/{id}/operations")
    public InvestorDTO applyOperation(
            @PathVariable Long id,
            @Valid @RequestBody BalanceUpdateRequest request) {
        return investorService.applyOperation(id, request);
    }
}
