# Demo Seed Data Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Add temporary local development data for the unfinished RiskFlow backend and fix the trade list route so the seeded data can be read through the API.

**Architecture:** Keep the seed data in Flyway as a second migration so it runs after the existing schema. Add one controller-level regression test for the trade account route before changing production code.

**Tech Stack:** Java 17, Spring Boot 4, Spring MVC test, JUnit 5, Mockito, Flyway, PostgreSQL.

---

### Task 1: Regression Test for Trade Account Route

**Files:**
- Create: `src/test/java/com/ziyo/riskflow/controller/TradeControllerTest.java`

- [ ] **Step 1: Write the failing test**

```java
@Test
void getTradesByAccountUsesAccountIdPathVariable() throws Exception {
    Long accountId = 1L;

    when(tradeService.getTradesByAccountId(accountId))
            .thenReturn(List.of(new TradeResponse(
                    10L,
                    accountId,
                    "BTCUSDT",
                    TradeType.BUY,
                    new BigDecimal("65000.000000"),
                    null,
                    new BigDecimal("0.100000"),
                    null,
                    new BigDecimal("120.0000"),
                    TradeStatus.OPEN,
                    LocalDateTime.of(2026, 6, 24, 9, 15),
                    null
            )));

    mockMvc.perform(get("/api/trades/account/{accountId}", accountId))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].accountId").value(accountId));
}
```

- [ ] **Step 2: Run test to verify it fails**

Run: `.\gradlew.bat test --tests com.ziyo.riskflow.controller.TradeControllerTest`

Expected: FAIL because `TradeController` declares `/account/{account}` while the method expects `accountId`.

### Task 2: Fix Route Variable

**Files:**
- Modify: `src/main/java/com/ziyo/riskflow/controller/TradeController.java`

- [ ] **Step 1: Update the mapping**

```java
@GetMapping("/account/{accountId}")
public List<TradeResponse> getTradeByAccount(@PathVariable Long accountId){
    return tradeService.getTradesByAccountId(accountId);
}
```

- [ ] **Step 2: Run route test**

Run: `.\gradlew.bat test --tests com.ziyo.riskflow.controller.TradeControllerTest`

Expected: PASS.

### Task 3: Add Flyway Demo Seed Migration

**Files:**
- Create: `src/main/resources/db/migration/V2__seed_demo_data.sql`

- [ ] **Step 1: Add deterministic seed rows**

Create:
- Trading accounts for existing users only
- Risk rules for existing users only when a rule does not already exist
- Open and closed trades that exercise risk checks, daily loss checks, and account listing
- No seeded users and no seeded passwords

- [ ] **Step 2: Run all tests**

Run: `.\gradlew.bat test`

Expected: PASS.
