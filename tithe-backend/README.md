# SDA Tithe Management System: Back end (Spring Boot + PostgreSQL)

REST API for churches in Rwanda: members pay tithe (MoMo, Airtel, card, bank), churches manage members and see
history/analytics, and the tithe manager manages churches, records cash tithe and sees national analytics.

## Stack
Java 17, Spring Boot 3.3, Spring Web, Spring Data JPA, Spring Security + JWT, Bean Validation, PostgreSQL.

## Run
1. Install JDK 17+, Maven and PostgreSQL.
2. Create the database:  `CREATE DATABASE sda_tithe;`
3. Edit `src/main/resources/application.properties` (or set env vars `DB_USER`, `DB_PASSWORD`).
4. `mvn spring-boot:run`  -> API on http://localhost:8080
5. Tests: `mvn test`

Tables are auto-created (`ddl-auto=update`); `database/schema.sql` is the equivalent manual DDL.
Default manager account is seeded: **name `manager` / password `manager123`** (change it in application.properties).

## Roles and logins (POST /api/auth/login)
| role | identifier | password |
|---|---|---|
| MEMBER | phone or email | account password |
| CHURCH | church name | church password |
| MANAGER | name `manager` | manager password |

Send the returned token as `Authorization: Bearer <token>`.

## Endpoints
| Method | Path | Who |
|---|---|---|
| POST | /api/auth/login, /api/auth/register-member | public |
| GET | /api/public/churches | public (registration dropdown) |
| GET/POST/PUT/DELETE | /api/churches[/{id}] | manager |
| GET/POST/PUT/DELETE | /api/members[/{id}] | church (own members), manager (all) |
| POST | /api/tithes/pay | member (no CASH) |
| POST | /api/tithes/cash | manager (cash for a member) |
| POST | /api/tithes/manager | manager (own tithe) |
| GET | /api/tithes/my | member |
| GET | /api/tithes/church?period=weekly\|monthly\|yearly\|all | church |
| GET | /api/tithes/all?period=... | manager |
| GET | /api/tithes/{id}/receipt | owner member / church / manager |
| GET | /api/analytics/church, /api/analytics/manager | church / manager |

Errors return `{ "code": "PHONE_EXISTS" }` or `{ "code": "VALIDATION_ERROR", "fieldErrors": { "phone": "PHONE_INVALID" } }`.
The React app translates these codes (en / fr / rw / sw).

## Payments
`SimulatedPaymentGateway` stands in for MTN MoMo / Airtel Money (merchant API access is required for the real thing).
It always succeeds, except when the payer phone ends in `0000` (to demo a failed payment).
Replace it by implementing `PaymentGateway`.
