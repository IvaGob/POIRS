package com.poirs.operation.client;

import com.poirs.common.dto.BalanceUpdateRequest;
import com.poirs.common.dto.InvestorDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Map;

@FeignClient(name = "investor-service", url = "${services.investor.url}")
public interface InvestorClient {
    @GetMapping("/api/investors/{id}")
    InvestorDTO getInvestor(@PathVariable Long id);

    @GetMapping("/api/investors/{id}/balance-check")
    Map<String, Boolean> hasEnoughBalance(@PathVariable Long id, @RequestParam Double amount);

    @PostMapping("/api/investors/{id}/operations")
    InvestorDTO applyOperation(@PathVariable Long id, @RequestBody BalanceUpdateRequest request);
}
