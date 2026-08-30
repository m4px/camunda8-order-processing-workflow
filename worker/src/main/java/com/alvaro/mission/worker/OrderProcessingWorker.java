package com.alvaro.mission.worker;

import com.alvaro.mission.model.order.OrderVariables;
import com.alvaro.mission.service.MockInventoryApi;
import com.alvaro.mission.service.MockPaymentApi;
import io.camunda.client.api.response.ActivatedJob;
import io.camunda.client.annotation.JobWorker;
import java.math.BigDecimal;
import java.util.Map;
import org.springframework.stereotype.Component;

@Component
public class OrderProcessingWorker {

    private final MockPaymentApi paymentApi;
    private final MockInventoryApi inventoryApi;

    public OrderProcessingWorker(
            MockPaymentApi paymentApi,
            MockInventoryApi inventoryApi) {
        this.paymentApi = paymentApi;
        this.inventoryApi = inventoryApi;
    }

    @JobWorker(type = "reserve-inventory")
    public Map<String, Object> reserveInventory(ActivatedJob job) {
        OrderVariables order = job.getVariablesAsType(OrderVariables.class);
        boolean reserved = inventoryApi.reserve(
                order.productId(),
                order.requestedQuantity());

        return Map.of("inventoryReserved", reserved);
    }

    @JobWorker(type = "charge-payment")
    public Map<String, Object> chargePayment(ActivatedJob job) {
        OrderVariables order = job.getVariablesAsType(OrderVariables.class);
        BigDecimal amount = order.unitPrice()
                .multiply(BigDecimal.valueOf(order.requestedQuantity()));
        boolean approved = paymentApi.charge(amount);

        return Map.of("paymentApproved", approved);
    }

    @JobWorker(type = "release-inventory")
    public Map<String, Object> releaseInventory(ActivatedJob job) {
        OrderVariables order = job.getVariablesAsType(OrderVariables.class);
        inventoryApi.release(
                order.productId(),
                order.requestedQuantity());

        return Map.of("inventoryReleased", true);
    }
}
