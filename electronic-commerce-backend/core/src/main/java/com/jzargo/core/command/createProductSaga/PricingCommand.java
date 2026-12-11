package com.jzargo.core.command.createProductSaga;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PricingCommand implements  SagaProductCreationCommand {
    private Long productId;
    private BigDecimal stockPrice;
    private Integer shopId;
}