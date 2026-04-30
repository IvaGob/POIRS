package com.poirs.common.dto;

import com.poirs.common.model.OperationType;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

@Data
public class OperationRequest {
    @NotNull(message = "Investor ID is required")
    private Long investorId;

    @NotNull(message = "Asset ID is required")
    private Long assetId;

    @NotNull(message = "Quantity is required")
    @Positive(message = "Quantity must be greater than 0")
    private Double quantity;

    @NotNull(message = "Operation type is required")
    private OperationType type;
}
