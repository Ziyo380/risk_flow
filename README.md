# RiskFlow Backend

RiskFlow is a Spring Boot trading risk dashboard. It includes JWT auth, trading accounts, risk rules, trade tracking, CSV import, cached market rates, async monthly reports, and a static dashboard served from Spring.

## Run Locally

Set your own local values before starting the app:

```powershell
$env:DB_URL="jdbc:postgresql://localhost:5432/riskflow_db"
$env:DB_USERNAME="postgres"
$env:DB_PASSWORD="<your-local-db-password>"
$env:JWT_SECRET="<your-base64-jwt-secret>"
.\gradlew.bat bootRun
```

The dashboard opens at:

```text
http://localhost:8080
```

## Demo Data

The project does not seed users or passwords. After a new user registers, RiskFlow creates a starter workspace for that user:

- two trading accounts
- default risk rules
- several open and closed demo trades

That keeps passwords under your control while still making the dashboard look useful right away.

## Useful Checks

```powershell
.\gradlew.bat test
.\gradlew.bat bootJar
node --check src/main/resources/static/app.js
```
