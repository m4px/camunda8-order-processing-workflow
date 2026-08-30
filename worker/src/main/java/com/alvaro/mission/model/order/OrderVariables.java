package com.alvaro.mission.model.order;

import java.math.BigDecimal;

public record OrderVariables(
        String productId,
        BigDecimal unitPrice,
        int requestedQuantity
) {}