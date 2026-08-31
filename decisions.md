## Why Java and this worker approach?

I chose Java 21 with Spring Boot because Camunda provides mature integration through its Spring Boot Starter. `@JobWorker` keeps the handlers small, while Spring manages configuration and dependency injection. The trade-off is higher resource usage than a lightweight Go or Node.js worker.

## Why is the BPMN modeled this way?

The process follows the business transaction: reserve inventory before charging payment. Gateways explicitly represent insufficient inventory and declined payment. When payment fails after a successful reservation, BPMN compensation releases the inventory. This makes the business outcomes and rollback visible in Operate.

## How are errors, retries, and worker failures handled?

Business errors, such as out of stock or a declined payment, are returned as process variables and routed by the BPMN gateways. Invalid input, such as a null or non-positive payment amount, throws an exception, so Camunda fails the job, retries it, and creates an incident if retries are exhausted. If the worker crashes mid-job, Camunda makes the job available again after the timeout.

## What trade-offs did you consider?

I used in-memory mocks so the demo does not depend on a real payment provider or inventory system. The rules are fixed, the tests can run without extra services, and `docker compose up` is enough to start everything. Because inventory and payment are not idempotent, a retry could reserve inventory or charge the payment twice.

I also deploy the BPMN with the worker for simplicity, although this couples process deployment to the worker lifecycle. That is not always desirable, since you cannot version or roll back the BPMN independently from the worker code.

## What would you improve for production?

I would replace the mocks with persistent inventory and payment services, and make those operations atomic and idempotent, for example, using an idempotency key per order or job so a retried request can't reserve or charge twice.

I would add logs, metrics, health checks, and graceful shutdown so the workers are easier to operate and replace.

Process deployment would move to a separate versioned pipeline, following whatever the team already uses to publish process models, instead of deploying when the worker starts.

## Extras

- Inventory is modeled as a shared pool in worker memory, so stock goes down across orders until the worker restarts. Payment is a per-charge threshold of `1000.00`: an order is declined when its total exceeds that amount, independent of previous orders. In production, available credit would be reduced after a successful charge.
- The mock catalog is `PROD-001` (20 units) and `PROD-002` (5 units). An unknown product is treated as a failed reservation, not a technical error.
- Inventory updates use `ConcurrentHashMap.compute`, so two overlapping reserves on the same product do not both succeed against the in-memory stock. In production, the inventory service would lock or transact instead.

