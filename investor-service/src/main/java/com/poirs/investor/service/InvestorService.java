package com.poirs.investor.service;

import com.poirs.common.dto.BalanceUpdateRequest;
import com.poirs.common.dto.InvestorDTO;
import com.poirs.common.model.OperationType;
import com.poirs.investor.model.Investor;
import com.poirs.investor.repository.InvestorRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;

@Service
public class InvestorService {
    private final InvestorRepository investorRepository;

    public InvestorService(InvestorRepository investorRepository) {
        this.investorRepository = investorRepository;
    }

    public List<InvestorDTO> getAllInvestors() {
        return investorRepository.findAll().stream().map(this::toDto).toList();
    }

    public InvestorDTO getInvestorById(Long id) {
        return toDto(findInvestor(id));
    }

    public InvestorDTO createInvestor(InvestorDTO investorDto) {
        Investor investor = fromDto(investorDto);
        investor.setId(null);
        if (investor.getPortfolio() == null) {
            investor.setPortfolio(new HashMap<>());
        }
        return toDto(investorRepository.save(investor));
    }

    @Transactional
    public InvestorDTO updateInvestor(Long id, InvestorDTO update) {
        Investor investor = findInvestor(id);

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

        return toDto(investorRepository.save(investor));
    }

    public boolean hasEnoughBalance(Long investorId, Double amount) {
        return findInvestor(investorId).getCashBalance() >= amount;
    }

    @Transactional
    public InvestorDTO applyOperation(Long investorId, BalanceUpdateRequest request) {
        Investor investor = findInvestor(investorId);
        investor.setPortfolio(new HashMap<>(investor.getPortfolio()));

        if (request.getType() == OperationType.BUY) {
            applyBuy(investor, request);
        } else if (request.getType() == OperationType.SELL) {
            applySell(investor, request);
        } else {
            throw new IllegalArgumentException("Unsupported operation type");
        }

        return toDto(investorRepository.save(investor));
    }

    private void applyBuy(Investor investor, BalanceUpdateRequest request) {
        if (investor.getCashBalance() < request.getTotalAmount()) {
            throw new IllegalArgumentException("Insufficient cash balance. Required: "
                    + request.getTotalAmount() + ", available: " + investor.getCashBalance());
        }

        investor.setCashBalance(investor.getCashBalance() - request.getTotalAmount());
        investor.getPortfolio().put(
                request.getAssetId(),
                investor.getPortfolio().getOrDefault(request.getAssetId(), 0.0) + request.getQuantity());
    }

    private void applySell(Investor investor, BalanceUpdateRequest request) {
        Double currentHolding = investor.getPortfolio().getOrDefault(request.getAssetId(), 0.0);
        if (currentHolding < request.getQuantity()) {
            throw new IllegalArgumentException("Insufficient asset holdings. Required: "
                    + request.getQuantity() + ", available: " + currentHolding);
        }

        investor.setCashBalance(investor.getCashBalance() + request.getTotalAmount());
        double remaining = currentHolding - request.getQuantity();
        if (Double.compare(remaining, 0.0) == 0) {
            investor.getPortfolio().remove(request.getAssetId());
        } else {
            investor.getPortfolio().put(request.getAssetId(), remaining);
        }
    }

    private Investor findInvestor(Long id) {
        return investorRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Investor with ID " + id + " was not found"));
    }

    private InvestorDTO toDto(Investor investor) {
        return new InvestorDTO(
                investor.getId(),
                investor.getFullName(),
                investor.getEmail(),
                investor.getCashBalance(),
                investor.getPortfolio() == null ? new HashMap<>() : new HashMap<>(investor.getPortfolio()));
    }

    private Investor fromDto(InvestorDTO dto) {
        return new Investor(
                dto.getId(),
                dto.getFullName(),
                dto.getEmail(),
                dto.getCashBalance(),
                dto.getPortfolio() == null ? new HashMap<>() : new HashMap<>(dto.getPortfolio()));
    }
}
