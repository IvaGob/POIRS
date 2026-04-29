package com.poirs.config;

import com.poirs.model.Asset;
import com.poirs.model.Investor;
import com.poirs.repository.AssetRepository;
import com.poirs.repository.InvestorRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.HashMap;
import java.util.Map;

@Configuration
public class DataInitializer {
    @Bean
    CommandLineRunner seedData(AssetRepository assetRepository, InvestorRepository investorRepository) {
        return args -> {
            Asset apple = findOrCreateAsset(assetRepository, "AAPL", "Apple Inc.", 185.0, "Stock");
            Asset bitcoin = findOrCreateAsset(assetRepository, "BTC", "Bitcoin", 65000.0, "Crypto");
            findOrCreateAsset(assetRepository, "BND", "Vanguard Total Bond Market ETF", 72.5, "Bond");

            investorRepository.findByEmailIgnoreCase("student@lpnu.ua").orElseGet(() -> {
                Map<Long, Double> portfolio = new HashMap<>();
                portfolio.put(apple.getId(), 10.0);
                portfolio.put(bitcoin.getId(), 0.5);

                Investor investor = new Investor(null, "Oleksa Skorokhoda", "student@lpnu.ua", 50000.0, portfolio);
                return investorRepository.save(investor);
            });
        };
    }

    private Asset findOrCreateAsset(
            AssetRepository assetRepository,
            String ticker,
            String name,
            Double currentPrice,
            String category) {
        return assetRepository.findByTickerIgnoreCase(ticker)
                .orElseGet(() -> assetRepository.save(new Asset(null, ticker, name, currentPrice, category)));
    }
}
