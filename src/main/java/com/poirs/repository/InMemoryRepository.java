package com.poirs.repository;

import com.poirs.model.Investor;
import com.poirs.model.Asset;
import com.poirs.model.Operation;
import org.springframework.stereotype.Repository;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Repository
public class InMemoryRepository {
    private final Map<Long, Investor> investors = new ConcurrentHashMap<>();
    private final Map<Long, Asset> assets = new ConcurrentHashMap<>();
    private final List<Operation> operations = Collections.synchronizedList(new ArrayList<>());
    private final AtomicLong investorIdGenerator = new AtomicLong(1);
    private final AtomicLong operationIdGenerator = new AtomicLong(1);

    // ========== Investor Methods ==========
    public Optional<Investor> findInvestorById(Long id) {
        return Optional.ofNullable(investors.get(id));
    }

    public List<Investor> findAllInvestors() {
        return new ArrayList<>(investors.values());
    }

    public Investor saveInvestor(Investor investor) {
        if (investor.getId() == null) {
            investor.setId(investorIdGenerator.incrementAndGet());
        }
        investors.put(investor.getId(), investor);
        return investor;
    }

    public void deleteInvestor(Long id) {
        investors.remove(id);
    }

    public boolean existsInvestor(Long id) {
        return investors.containsKey(id);
    }

    // ========== Asset Methods ==========
    public Optional<Asset> findAssetById(Long id) {
        return Optional.ofNullable(assets.get(id));
    }

    public List<Asset> findAllAssets() {
        return new ArrayList<>(assets.values());
    }

    public Asset saveAsset(Asset asset) {
        if (asset.getId() == null) {
            asset.setId((long) (assets.size() + 1));
        }
        assets.put(asset.getId(), asset);
        return asset;
    }

    public void deleteAsset(Long id) {
        assets.remove(id);
    }

    public boolean existsAsset(Long id) {
        return assets.containsKey(id);
    }

    // ========== Operation Methods ==========
    public Optional<Operation> findOperationById(Long id) {
        return operations.stream().filter(op -> op.getId().equals(id)).findFirst();
    }

    public List<Operation> findAllOperations() {
        return new ArrayList<>(operations);
    }

    public Operation saveOperation(Operation operation) {
        if (operation.getId() == null) {
            operation.setId(operationIdGenerator.incrementAndGet());
        }
        operations.add(operation);
        return operation;
    }

    public List<Operation> findOperationsByInvestor(Long investorId) {
        return operations.stream()
                .filter(op -> op.getInvestorId().equals(investorId))
                .toList();
    }

    public List<Operation> findOperationsByAsset(Long assetId) {
        return operations.stream()
                .filter(op -> op.getAssetId().equals(assetId))
                .toList();
    }

    // ========== Initialization ==========
    public void initializeTestData() {
        // Додаємо тестові активи
        saveAsset(new Asset(1L, "AAPL", "Apple Inc.", 185.0, "Акція"));
        saveAsset(new Asset(2L, "BTC", "Bitcoin", 65000.0, "Крипто"));
        saveAsset(new Asset(3L, "YNDX", "Yandex", 95.5, "Акція"));

        // Додаємо тестового інвестора
        Map<Long, Double> portfolio = new ConcurrentHashMap<>();
        portfolio.put(1L, 10.0); // 10 акцій Apple
        portfolio.put(2L, 0.5); // 0.5 BTC

        Investor investor = new Investor(1L, "Олекса Скорохода", "student@lpnu.ua", 50000.0, portfolio);
        saveInvestor(investor);
    }
}
