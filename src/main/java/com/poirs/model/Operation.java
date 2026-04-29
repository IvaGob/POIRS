package com.poirs.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "operations")
public class Operation {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "investor_id")
    @JsonIgnore
    private Investor investor;

    @ManyToOne(optional = false)
    @JoinColumn(name = "asset_id")
    @JsonIgnore
    private Asset asset;

    private Double quantity;

    private Double priceAtOperation;

    @Enumerated(EnumType.STRING)
    private OperationType type;

    private LocalDateTime timestamp;

    public Long getInvestorId() {
        return investor == null ? null : investor.getId();
    }

    public Long getAssetId() {
        return asset == null ? null : asset.getId();
    }
}
