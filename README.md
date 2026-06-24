# Tilly POS

A lightweight, touch-friendly point-of-sale system for small retail and food-service businesses.

## Tech Stack

- **Backend:** Java 21, Spring Boot 3.2.5
- **Database:** SQLite (file-based, zero-config)
- **ORM:** Hibernate 6 with community SQLite dialect
- **Migrations:** Flyway
- **Templates:** Thymeleaf
- **Auth:** Spring Security with PIN-based session tokens
- **Build:** Maven

## Prerequisites

- Java 21 (JDK)
- Maven 3.9+

## Build

```bash
mvn clean package
```

## Run

```bash
java -jar target/tilly-pos-0.0.1-SNAPSHOT.jar
```

The application starts on [http://localhost:8080](http://localhost:8080) by default.

## Configuration

Copy `.env.example` to `.env` and adjust values as needed. All settings can also be passed as environment variables:

| Variable              | Default      | Description                              |
|-----------------------|--------------|------------------------------------------|
| `DB_PATH`             | `./tilly.db` | Path to the SQLite database file         |
| `PORT`                | `8080`       | HTTP server port                         |
| `TAX_RATE`            | `0`          | Tax rate (decimal, e.g. 0.08 for 8%)    |
| `SESSION_EXPIRY_HOURS`| `8`          | Hours before a cashier session expires   |

## Default Credentials

| Role    | Name    | PIN    |
|---------|---------|--------|
| Owner   | owner   | 1234   |
| Cashier | cashier | 0000   |

## License

This project is **private and proprietary**. All rights reserved.
