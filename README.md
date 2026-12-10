# Sanctions Screening Service

A backend-only Spring Boot 3 / Java 17 application that screen counterparty name against a
sanctions/watchlist before an outbound payment is released. The screening result drives whether the payment is released, held for
review, or escalated as an alert.

## Requirements and run

- JDK 17 or newer
- Maven 3.9+
- Dependencies must already be present in the local Maven cache for an offline build.

```bash
mvn -q verify
mvn spring-boot:run
```

## API

### POST `/api/v1/screen`

```json
{"counterpartyName":"Ivan Petrov Sokolov","paymentId":"P-1"}
```

Optional `listTypes` accepts any subset of `SANCTIONS`, `PEP`, `INTERNAL_WATCHLIST`. If omitted, all types are considered.

Response fields: `paymentId`, `decision`, `score`, `matchedEntryId`, `matchedName`, `reason`; `explanation` is present only when the optional explainer is enabled.

### POST `/api/v1/screen/batch`

Accepts an array of up to 100 requests. Validation is performed for the complete batch before any item is screened, so invalid batches create no audit records. Response includes `total`, `blocked`, `review`, `clear`, and ordered `results`.

### GET `/api/v1/audit?paymentId=P-1`

Returns in-memory audit entries, optionally filtered by payment ID.

## Matching semantics

1. Uppercase using `Locale.ROOT`.
2. Trim leading/trailing whitespace and collapse internal whitespace.
3. Replace `.`, `,`, `-`, apostrophe and backtick punctuation with spaces.
4. Remove trailing legal suffix tokens from the configurable-in-code set: `LTD`, `LLP`, `PVT`, `INC`, `GMBH`, `PLC`.
5. Calculate normalised Levenshtein similarity: `1 - editDistance / max(normalisedNameLengths)`, rounded to two decimal places. Exact equality scores 1.00.
6. Apply configurable thresholds: score `>= screening.thresholds.block` is `BLOCK`; otherwise score `>= screening.thresholds.review` is `REVIEW`; lower scores are `CLEAR`.
7. For equal best scores, select the lexicographically smallest `entryId` using Java string ordering. For `CLEAR`, matched entry fields are null.

Thresholds live in `src/main/resources/application.yml` and can be overridden with Spring test properties. The default explainer is disabled. When enabled, the deterministic `FakeMatchExplainer` only adds a human-readable explanation; it does not affect the decision or score.

## Data and tests

`src/main/resources/data/sanctions.csv` contains synthetic entries, including all five required rows. JUnit 5 tests cover exact matching, suffix/punctuation normalisation, REVIEW, CLEAR, audit, batch order/counts, batch atomic validation, list-type filtering, tie-breaking, and threshold overrides.