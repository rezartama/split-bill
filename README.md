# Split Bill API

A Spring Boot REST API for recording shared expenses and calculating reimbursements. It supports equal splits and exact shares. Each group uses one currency, chosen by the people entering expenses, with two decimal places. Group and expense data live in memory and reset when the application restarts.

## Build and run

Requires Java 17 or newer and Maven 3.9 or newer.

```sh
mvn verify
java -jar target/split-bill-api-1.0.0.jar
```

Alternatively, build and run with Docker. The build runs the Maven tests and the container starts on port 4110.

```sh
docker build -t split-bill-api .
docker run --rm -p 4110:4110 split-bill-api
```

## API examples

Run these in order with `curl` and `jq`.

```sh
BASE=http://localhost:4110/api/groups

# Create a group (201).
GROUP=$(curl -fsS -X POST "$BASE" -H 'Content-Type: application/json' \
  -d '{"name":"Weekend trip","participants":["Ari","Bima","Citra"]}')
G=$(printf '%s' "$GROUP" | jq -r '.id')
A=$(printf '%s' "$GROUP" | jq -r '.participants[0].id')
B=$(printf '%s' "$GROUP" | jq -r '.participants[1].id')
C=$(printf '%s' "$GROUP" | jq -r '.participants[2].id')

# Retrieve the group (200).
curl -fsS "$BASE/$G"

# Add an equal-split lunch (201).
curl -fsS -X POST "$BASE/$G/expenses" -H 'Content-Type: application/json' \
  -d "{\"description\":\"Lunch\",\"paidBy\":\"$A\",\"amount\":100.00,\"shares\":[
    {\"participantId\":\"$A\"},{\"participantId\":\"$B\"},{\"participantId\":\"$C\"}]}"

# Add an exact-split taxi ride (201).
curl -fsS -X POST "$BASE/$G/expenses" -H 'Content-Type: application/json' \
  -d "{\"description\":\"Taxi\",\"paidBy\":\"$B\",\"amount\":20.10,\"shares\":[
    {\"participantId\":\"$A\",\"amount\":10.05},{\"participantId\":\"$B\",\"amount\":10.05}]}"

# Retrieve settlement and service charge (200).
curl -fsS "$BASE/$G/settlement" | jq .
```

The example returns total expenses of 120.10. Citra pays Ari 33.33 and Bima pays Ari 23.28. The response includes a net balance for each participant, where a positive amount means they should receive money and a negative amount means they owe money. Invalid requests return HTTP 400. Unknown group IDs return HTTP 404.

## Service charge

GitHub username **rezartama**. The lowercase character codes sum to **967**, so the computed `service_charge_pct` is **7**. The application computes `service_charge_amount` on total expenses and rounds it half up to two decimal places. The sample charge is **8.41**. The charge is reported separately from participant reimbursements. The default username is configured for this submission. Set `GITHUB_USERNAME` to calculate the charge for a different account.

## Settlement rules

- The payer and beneficiaries must belong to the group. The payer can cover an expense for others without taking a share.
- For equal splits, each beneficiary gets the same base share rounded down to cents. Remaining cents are assigned in request order, one per beneficiary. For exact splits, all supplied shares must sum to the expense amount.
- Settlement adds each payment and subtracts each share from the corresponding participant's balance. It matches net debtors to net creditors in descending order of starting balance magnitude. Each transfer clears at least one remaining balance, so at most one fewer transfer than the number of nonzero balances is needed. This greedy approach can produce more transfers than an exhaustive search for the global minimum.

## Submission question

The hardest decision was how far to optimize the number of reimbursements. I chose to net each participant's balance first, then match debtors and creditors in a predictable order. This gives users a short, reproducible list of transfers and makes the calculation easy to test. I accepted that some groups could settle in fewer transfers if the system searched more combinations.
