package com.poirs.dto;

import com.poirs.model.OperationType;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

@Data
public class OperationRequestDTO {
    @NotNull(message = "ID інвестора обов'язковий")
    private Long investorId;

    @NotNull(message = "ID активу обов'язковий")
    private Long assetId;

    @NotNull(message = "Кількість не може бути пустою")
    @Positive(message = "Кількість повинна бути більшою за 0")
    private Double quantity;

    @NotNull(message = "Тип операції (BUY/SELL) обов'язковий")
    private OperationType type;
}