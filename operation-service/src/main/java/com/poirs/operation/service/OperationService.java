package com.poirs.operation.service;

import com.poirs.common.dto.BalanceUpdateRequest;
import com.poirs.common.dto.OperationRequest;
import com.poirs.common.model.OperationType;
import com.poirs.operation.client.AssetClient;
import com.poirs.operation.client.InvestorClient;
import com.poirs.operation.model.Operation;
import com.poirs.operation.repository.OperationRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Service
public class OperationService {
    private final OperationRepository operationRepository;
    private final InvestorClient investorClient;
    private final AssetClient assetClient;

    public OperationService(
            OperationRepository operationRepository,
            InvestorClient investorClient,
            AssetClient assetClient) {
        this.operationRepository = operationRepository;
        this.investorClient = investorClient;
        this.assetClient = assetClient;
    }

    public List<Operation> getAllOperations() {
        return operationRepository.findAll();
    }

    public Operation getOperationById(Long id) {
        return operationRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Operation with ID " + id + " was not found"));
    }

    public List<Operation> getInvestorOperations(Long investorId) {
        investorClient.getInvestor(investorId);
        return operationRepository.findByInvestorId(investorId);
    }

    @Transactional
    public Operation executeOperation(OperationRequest request) {
        investorClient.getInvestor(request.getInvestorId());
        double price = readPrice(request.getAssetId());
        double totalAmount = price * request.getQuantity();

        if (request.getType() == OperationType.BUY && !hasEnoughBalance(request.getInvestorId(), totalAmount)) {
            throw new IllegalArgumentException("Insufficient cash balance for operation amount: " + totalAmount);
        }

        BalanceUpdateRequest balanceUpdateRequest = new BalanceUpdateRequest();
        balanceUpdateRequest.setAssetId(request.getAssetId());
        balanceUpdateRequest.setQuantity(request.getQuantity());
        balanceUpdateRequest.setTotalAmount(totalAmount);
        balanceUpdateRequest.setType(request.getType());
        investorClient.applyOperation(request.getInvestorId(), balanceUpdateRequest);

        Operation operation = new Operation();
        operation.setInvestorId(request.getInvestorId());
        operation.setAssetId(request.getAssetId());
        operation.setQuantity(request.getQuantity());
        operation.setPriceAtOperation(price);
        operation.setType(request.getType());
        operation.setTimestamp(LocalDateTime.now());

        return operationRepository.save(operation);
    }

    private double readPrice(Long assetId) {
        Map<String, Double> response = assetClient.getAssetPrice(assetId);
        Double price = response.get("price");
        if (price == null) {
            throw new IllegalStateException("Asset-Service did not return a price for asset ID " + assetId);
        }
        return price;
    }

    private boolean hasEnoughBalance(Long investorId, double totalAmount) {
        Map<String, Boolean> response = investorClient.hasEnoughBalance(investorId, totalAmount);
        return Boolean.TRUE.equals(response.get("enough"));
    }
}
