package com.poirs.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class Asset {
    private Long id;
    private String ticker;
    private String name;
    private Double currentPrice;
    private String category; // Акція, Крипто, Облігація та ін.
}