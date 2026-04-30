package com.poirs.common.dto;

import com.poirs.common.model.OperationType;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

@Data
public class BalanceUpdateRequest {
    @NotNull
    private Long assetId;

    @NotNull
    @Positive
    private Double quantity;

    @NotNull
    @Positive
    private Double totalAmount;

    @NotNull
    private OperationType type;
}
