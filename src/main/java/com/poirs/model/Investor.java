package com.poirs.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class Investor {
    private Long id;
    private String fullName;
    private String email;
    private Double cashBalance;
    private Map<Long, Double> portfolio = new ConcurrentHashMap<>(); // ID активу -> кількість
}