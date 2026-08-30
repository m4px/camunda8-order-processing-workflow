package com.alvaro.mission.service;

import java.math.BigDecimal;
import java.util.Objects;
import org.springframework.stereotype.Component;

@Component
public class MockPaymentApi {

    private static final BigDecimal AVAILABLE_LIMIT =
            new BigDecimal("1000.00");

    public boolean charge(BigDecimal amount) {
        Objects.requireNonNull(
                amount,
                "O valor do pagamento é obrigatório.");

        if (amount.signum() <= 0) {
            throw new IllegalArgumentException(
                    "O valor do pagamento deve ser maior que zero.");
        }

        return amount.compareTo(AVAILABLE_LIMIT) <= 0;
    }
}