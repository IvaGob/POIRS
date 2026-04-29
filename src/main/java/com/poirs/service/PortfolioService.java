package com.poirs.service;

import com.poirs.dto.OperationRequestDTO;
import com.poirs.model.Asset;
import com.poirs.model.Investor;
import com.poirs.model.Operation;
import com.poirs.model.OperationType;
import com.poirs.repository.AssetRepository;
import com.poirs.repository.InvestorRepository;
import com.poirs.repository.OperationRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;

@Service
public class PortfolioService {
    private final InvestorRepository investorRepository;
    private final AssetRepository assetRepository;
    private final OperationRepository operationRepository;

    public PortfolioService(
            InvestorRepository investorRepository,
            AssetRepository assetRepository,
            OperationRepository operationRepository) {
        this.investorRepository = investorRepository;
        this.assetRepository = assetRepository;
        this.operationRepository = operationRepository;
    }

    public List<Investor> getAllInvestors() {
        return investorRepository.findAll();
    }

    public Investor getInvestorById(Long id) {
        return investorRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Investor with ID " + id + " was not found"));
    }

    public Investor createInvestor(Investor investor) {
        investor.setId(null);
        if (investor.getPortfolio() == null) {
            investor.setPortfolio(new HashMap<>());
        }
        return investorRepository.save(investor);
    }

    @Transactional
    public Investor updateInvestor(Long id, Investor update) {
        Investor investor = getInvestorById(id);

        if (update.getFullName() != null) {
            investor.setFullName(update.getFullName());
        }
        if (update.getEmail() != null) {
            investor.setEmail(update.getEmail());
        }
        if (update.getCashBalance() != null) {
            investor.setCashBalance(update.getCashBalance());
        }
        if (update.getPortfolio() != null) {
            investor.setPortfolio(new HashMap<>(update.getPortfolio()));
        }

        return investorRepository.save(investor);
    }

    public Page<Asset> getAllAssets(Pageable pageable, String category) {
        if (StringUtils.hasText(category)) {
            return assetRepository.findByCategoryIgnoreCase(category, pageable);
        }
        return assetRepository.findAll(pageable);
    }

    public Asset createAsset(Asset asset) {
        asset.setId(null);
        return assetRepository.save(asset);
    }

    public Asset getAssetById(Long id) {
        return assetRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Asset with ID " + id + " was not found"));
    }

    @Transactional
    public void deleteAsset(Long id) {
        Asset asset = getAssetById(id);

        boolean assetInPortfolio = investorRepository.findAll().stream()
                .anyMatch(investor -> investor.getPortfolio() != null
                        && investor.getPortfolio().containsKey(id)
                        && investor.getPortfolio().get(id) > 0);
        if (assetInPortfolio || operationRepository.existsByAsset_Id(id)) {
            throw new IllegalArgumentException("Asset with ID " + id + " cannot be deleted because it is in use");
        }

        assetRepository.delete(asset);
    }

    public List<Operation> getAllOperations() {
        return operationRepository.findAll();
    }

    public Operation getOperationById(Long id) {
        return operationRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Operation with ID " + id + " was not found"));
    }

    public List<Operation> getInvestorOperations(Long investorId) {
        getInvestorById(investorId);
        return operationRepository.findByInvestor_Id(investorId);
    }

    @Transactional
    public Operation executeOperation(OperationRequestDTO request) {
        Investor investor = getInvestorById(request.getInvestorId());
        Asset asset = getAssetById(request.getAssetId());

        double totalCost = asset.getCurrentPrice() * request.getQuantity();

        if (request.getType() == OperationType.BUY) {
            executeBuy(investor, asset, request.getQuantity(), totalCost);
        } else if (request.getType() == OperationType.SELL) {
            executeSell(investor, asset, request.getQuantity(), totalCost);
        } else {
            throw new IllegalArgumentException("Unsupported operation type");
        }

        Operation operation = new Operation();
        operation.setInvestor(investor);
        operation.setAsset(asset);
        operation.setQuantity(request.getQuantity());
        operation.setPriceAtOperation(asset.getCurrentPrice());
        operation.setType(request.getType());
        operation.setTimestamp(LocalDateTime.now());

        return operationRepository.save(operation);
    }

    private void executeBuy(Investor investor, Asset asset, Double quantity, Double totalCost) {
        if (investor.getCashBalance() < totalCost) {
            throw new IllegalArgumentException(
                    "Insufficient cash balance. Required: " + totalCost + ", available: " + investor.getCashBalance());
        }

        investor.setCashBalance(investor.getCashBalance() - totalCost);
        investor.getPortfolio().put(
                asset.getId(),
                investor.getPortfolio().getOrDefault(asset.getId(), 0.0) + quantity);
        investorRepository.save(investor);
    }

    private void executeSell(Investor investor, Asset asset, Double quantity, Double totalCost) {
        Double currentHolding = investor.getPortfolio().getOrDefault(asset.getId(), 0.0);

        if (currentHolding < quantity) {
            throw new IllegalArgumentException(
                    "Insufficient " + asset.getTicker() + " holdings to sell. Required: "
                            + quantity + ", available: " + currentHolding);
        }

        investor.setCashBalance(investor.getCashBalance() + totalCost);
        if (Double.compare(currentHolding - quantity, 0.0) == 0) {
            investor.getPortfolio().remove(asset.getId());
        } else {
            investor.getPortfolio().put(asset.getId(), currentHolding - quantity);
        }
        investorRepository.save(investor);
    }
}
