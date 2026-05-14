# Runbook

## Service health

Check:

```bash
curl http://localhost:8080/actuator/health
curl http://localhost:8080/actuator/health/readiness
curl http://localhost:8080/actuator/prometheus
```

## Database unavailable

Symptoms:

- readiness fails
- payment creation returns 5xx
- connection pool errors in logs

Actions:

1. Check PostgreSQL health.
2. Check credentials and network policy.
3. Check connection pool exhaustion.
4. Check active long-running queries.
5. Scale cautiously only after confirming database capacity.

## Duplicate payment report

Actions:

1. Search by idempotency key.
2. Search by debtor, creditor, amount, and time window.
3. Check whether the client reused a key with different payload.
4. Check ledger entries for balancing.
5. Check external provider/webhook retries.
6. Record findings in incident notes.

## Migration failure

Actions:

1. Stop rollout.
2. Inspect Flyway failure.
3. Confirm whether partial migration was applied.
4. Restore from backup only if data integrity requires it.
5. Prefer forward-fix migrations over destructive rollback.

## High latency

Actions:

1. Check database latency and pool saturation.
2. Check JVM memory and GC.
3. Check external provider latency.
4. Check recent deployment diff.
5. Check Prometheus metrics and traces.
