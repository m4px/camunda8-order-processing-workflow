package com.alvaro.mission.worker;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

import com.alvaro.mission.model.order.OrderVariables;
import com.alvaro.mission.service.MockInventoryApi;
import com.alvaro.mission.service.MockPaymentApi;
import io.camunda.client.api.response.ActivatedJob;
import java.math.BigDecimal;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class OrderProcessingWorkerTest {

    @Mock
    private ActivatedJob job;

    private OrderProcessingWorker worker;

    @BeforeEach
    void setUp() {
        worker = new OrderProcessingWorker(
                new MockPaymentApi(),
                new MockInventoryApi());
    }

    @Test
    void approvesOrderWhenInventoryAndPaymentAreAvailable() {
        OrderVariables order = new OrderVariables(
                "PROD-001",
                new BigDecimal("100.00"),
                2);
        when(job.getVariablesAsType(OrderVariables.class)).thenReturn(order);

        assertTrue((Boolean) worker.reserveInventory(job).get("inventoryReserved"));
        assertTrue((Boolean) worker.chargePayment(job).get("paymentApproved"));
    }

    @Test
    void rejectsReservationWhenInventoryIsInsufficient() {
        OrderVariables order = new OrderVariables(
                "PROD-002",
                new BigDecimal("100.00"),
                6);
        when(job.getVariablesAsType(OrderVariables.class)).thenReturn(order);

        assertFalse((Boolean) worker.reserveInventory(job).get("inventoryReserved"));
    }

    @Test
    void restoresInventoryAfterPaymentIsRejected() {
        OrderVariables order = new OrderVariables(
                "PROD-002",
                new BigDecimal("250.00"),
                5);
        when(job.getVariablesAsType(OrderVariables.class)).thenReturn(order);

        assertTrue((Boolean) worker.reserveInventory(job).get("inventoryReserved"));
        assertFalse((Boolean) worker.chargePayment(job).get("paymentApproved"));
        assertTrue((Boolean) worker.releaseInventory(job).get("inventoryReleased"));
        assertTrue((Boolean) worker.reserveInventory(job).get("inventoryReserved"));
    }
}
