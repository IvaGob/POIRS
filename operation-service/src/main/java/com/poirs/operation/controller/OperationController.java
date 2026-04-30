package com.poirs.operation.controller;

import com.poirs.common.dto.OperationRequest;
import com.poirs.operation.model.Operation;
import com.poirs.operation.service.OperationService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class OperationController {
    private final OperationService operationService;

    public OperationController(OperationService operationService) {
        this.operationService = operationService;
    }

    @GetMapping("/operations/health")
    public Map<String, String> health() {
        return Map.of("status", "UP", "service", "Operation-Service");
    }

    @GetMapping("/operations")
    public List<Operation> getAllOperations() {
        return operationService.getAllOperations();
    }

    @GetMapping("/operations/{id}")
    public Operation getOperation(@PathVariable Long id) {
        return operationService.getOperationById(id);
    }

    @GetMapping("/investors/{investorId}/operations")
    public List<Operation> getInvestorOperations(@PathVariable Long investorId) {
        return operationService.getInvestorOperations(investorId);
    }

    @PostMapping("/operations")
    public ResponseEntity<Operation> createOperation(@Valid @RequestBody OperationRequest request) {
        return new ResponseEntity<>(operationService.executeOperation(request), HttpStatus.CREATED);
    }
}
