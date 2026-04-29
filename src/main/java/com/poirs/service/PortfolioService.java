package com.poirs.service;

import com.poirs.dto.OperationRequestDTO;
import com.poirs.model.*;
import com.poirs.repository.InMemoryRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;

@Service
public class PortfolioService {
    private final InMemoryRepository repository;

    public PortfolioService(InMemoryRepository repository) {
        this.repository = repository;
        // Ініціалізація при першому запуску
        repository.initializeTestData();
    }

    // ========== Investor Operations ==========
    public List<Investor> getAllInvestors() {
        return repository.findAllInvestors();
    }

    public Investor getInvestorById(Long id) {
        return repository.findInvestorById(id)
                .orElseThrow(() -> new NoSuchElementException("Інвестора з ID " + id + " не знайдено"));
    }

    public Investor createInvestor(Investor investor) {
        investor.setPortfolio(new java.util.concurrent.ConcurrentHashMap<>());
        return repository.saveInvestor(investor);
    }

    // ========== Asset Operations ==========
    public List<Asset> getAllAssets() {
        return repository.findAllAssets();
    }

    public Asset getAssetById(Long id) {
        return repository.findAssetById(id)
                .orElseThrow(() -> new NoSuchElementException("Актив з ID " + id + " не знайдено"));
    }

    // ========== Operation Operations ==========
    public List<Operation> getAllOperations() {
        return repository.findAllOperations();
    }

    public Operation getOperationById(Long id) {
        return repository.findOperationById(id)
                .orElseThrow(() -> new NoSuchElementException("Операцію з ID " + id + " не знайдено"));
    }

    public List<Operation> getInvestorOperations(Long investorId) {
        return repository.findOperationsByInvestor(investorId);
    }

    // ========== Core Business Logic ==========
    public Operation executeOperation(OperationRequestDTO request) {
        Investor investor = getInvestorById(request.getInvestorId());
        Asset asset = getAssetById(request.getAssetId());

        double totalCost = asset.getCurrentPrice() * request.getQuantity();

        if (request.getType() == OperationType.BUY) {
            executeBuy(investor, asset, request.getQuantity(), totalCost);
        } else if (request.getType() == OperationType.SELL) {
            executeSell(investor, asset, request.getQuantity(), totalCost);
        }

        // Зберігаємо операцію
        Operation op = new Operation();
        op.setInvestorId(investor.getId());
        op.setAssetId(asset.getId());
        op.setQuantity(request.getQuantity());
        op.setPriceAtOperation(asset.getCurrentPrice());
        op.setType(request.getType());
        op.setTimestamp(LocalDateTime.now());

        return repository.saveOperation(op);
    }

    private void executeBuy(Investor investor, Asset asset, Double quantity, Double totalCost) {
        if (investor.getCashBalance() < totalCost) {
            throw new IllegalArgumentException(
                    "Недостатньо коштів на балансі. Необхідно: " + totalCost
                            + ", доступно: " + investor.getCashBalance());
        }

        investor.setCashBalance(investor.getCashBalance() - totalCost);
        investor.getPortfolio().put(
                asset.getId(),
                investor.getPortfolio().getOrDefault(asset.getId(), 0.0) + quantity);
        repository.saveInvestor(investor);
    }

    private void executeSell(Investor investor, Asset asset, Double quantity, Double totalCost) {
        Double currentHolding = investor.getPortfolio().getOrDefault(asset.getId(), 0.0);

        if (currentHolding < quantity) {
            throw new IllegalArgumentException(
                    "Недостатньо " + asset.getTicker() + " на балансі для продажу. "
                            + "Необхідно: " + quantity + ", доступно: " + currentHolding);
        }

        investor.setCashBalance(investor.getCashBalance() + totalCost);
        if (currentHolding - quantity == 0) {
            investor.getPortfolio().remove(asset.getId());
        } else {
            investor.getPortfolio().put(asset.getId(), currentHolding - quantity);
        }
        repository.saveInvestor(investor);
    }
}
