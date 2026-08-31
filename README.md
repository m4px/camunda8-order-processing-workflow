# Camunda 8 Order Processing

A local Camunda 8 example that reserves inventory, charges a payment, and releases the reserved inventory through BPMN compensation when payment is declined.

## Requirements

- Docker Desktop
- Docker Compose 2.20 or newer

Java and Maven are not required locally because the worker is built inside Docker.

## Run

The root `compose.yaml` is a convenience entry point. It includes the official Camunda Compose configuration and the worker override from `infra/camunda`, allowing the complete environment to be started from the repository root.

From the repository root:

```bash
docker compose up --build
```

The Docker build runs the unit tests. After Camunda becomes healthy, the worker starts and automatically deploys the `order-processing` BPMN process.

The first startup may take a few minutes while Docker downloads the images.

## Access Camunda

Open [Operate](http://localhost:8080/operate) and sign in with:

- Username: `demo`
- Password: `demo`



## Start a process

The local mocks contain 20 units of `PROD-001`, 5 units of `PROD-002`, and a payment limit of `1000.00`.

### Successful order

```bash
curl -X POST http://localhost:8080/v2/process-instances \
  -H "Content-Type: application/json" \
  -d '{"processDefinitionId":"order-processing","variables":{"productId":"PROD-001","unitPrice":100.00,"requestedQuantity":2},"awaitCompletion":true}'
```

Expected outcome: inventory is reserved, payment is approved, and the order completes successfully.

### Insufficient inventory

```bash
curl -X POST http://localhost:8080/v2/process-instances \
  -H "Content-Type: application/json" \
  -d '{"processDefinitionId":"order-processing","variables":{"productId":"PROD-002","unitPrice":100.00,"requestedQuantity":6},"awaitCompletion":true}'
```

Expected outcome: the order ends as out of stock without attempting payment.

### Payment declined

```bash
curl -X POST http://localhost:8080/v2/process-instances \
  -H "Content-Type: application/json" \
  -d '{"processDefinitionId":"order-processing","variables":{"productId":"PROD-002","unitPrice":250.00,"requestedQuantity":5},"awaitCompletion":true}'
```

Expected outcome: inventory is reserved, payment is declined, and compensation releases the inventory.

On PowerShell, use `curl.exe` instead of `curl`.

## Example runs

Screenshots from Operate after each of the requests above:

**Successful order**

![Order successful in Operate](screenshots/order-successful.png)

**Insufficient inventory**

![Order rejected: out of stock](screenshots/out-of-stock.png)

**Payment declined**

![Order cancelled with inventory compensation](screenshots/payment-declined.png)

## Tests

Tests run automatically during the Docker build. With Maven installed, they can also be run directly:

```bash
cd worker
mvn test
```



## Stop

Stop the environment while preserving Camunda data:

```bash
docker compose down
```

Remove the environment and all local Camunda data:

```bash
docker compose down --volumes --remove-orphans
```

