package com.poirs.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;
// Операція (Транзакція)
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Operation {
    private Long id;
    private Long investorId;
    private Long assetId;
    private Double quantity;
    private Double priceAtOperation;
    private OperationType type;
    private LocalDateTime timestamp;
}