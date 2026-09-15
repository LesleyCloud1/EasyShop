# EasyShop · E-commerce API

A Java backend that lets shoppers browse products, register, sign in, maintain a cart, and update their profile. Built as a learning capstone using Spring Boot, Spring Security, JDBC, and MySQL.

![Example shopping interface from the project](Images/Homepage.png)

## What works

- Public product search by category, price range, and color.
- Public category browsing and category-product lookup.
- Registration with BCrypt password hashing; login issues a signed JWT.
- Authenticated cart and profile access tied to the signed-in user.
- Administrator-only product creation, updates, and deletion.

The screenshots show the client used during development. This repository contains the backend, not a complete frontend application. Category write endpoints, checkout, payments, and order processing are not implemented.

## Run locally

Prerequisites: Java 17, Maven 3.9+, and a disposable local MySQL 8 database.

```bash
git clone https://github.com/LesleyCloud1/EasyShop.git
cd EasyShop
mvn test
```

Review `database/create_database.sql` before importing it: it drops/recreates the `easyshop` database. Use only a local demo database, never a database containing important data.

```bash
mysql -u root -p < database/create_database.sql
export DB_URL='jdbc:mysql://localhost:3306/easyshop'
export DB_USERNAME='your-local-database-user'
export DB_PASSWORD='your-local-database-password'
export JWT_SECRET="$(openssl rand -base64 64 | tr -d '\n')"
mvn spring-boot:run
```

The JWT secret is a Base64-encoded random signing key. Keep it private and stable while tokens need to remain valid. The default token lifetime is one hour; `JWT_TIMEOUT_SECONDS` and `PORT` can override defaults. Never commit real credentials. Tests use in-memory H2 and do not require MySQL; passing them does not replace MySQL integration testing.

## Try the API

```bash
curl 'http://localhost:8080/products?minPrice=10&maxPrice=100'
curl -X POST http://localhost:8080/register -H 'Content-Type: application/json' \
  -d '{"username":"demo-shopper","password":"local-demo-password","confirmPassword":"local-demo-password","firstName":"Demo","lastName":"Shopper","phone":"","email":"demo@example.com","address":"","city":"","state":"","zip":""}'
curl -X POST http://localhost:8080/login -H 'Content-Type: application/json' \
  -d '{"username":"demo-shopper","password":"local-demo-password"}'
```

Copy the returned token into a local `TOKEN` variable, then call `curl -H "Authorization: Bearer $TOKEN" http://localhost:8080/cart`. Public registration always creates `ROLE_USER`; callers cannot grant themselves administrator access.

| Routes | Access |
| --- | --- |
| `POST /register`, `POST /login` | Public |
| `GET /products`, `GET /products/{id}` | Public |
| `GET /categories`, `GET /categories/{id}`, `GET /categories/{id}/products` | Public |
| `POST /products`, `PUT /products/{id}`, `DELETE /products/{id}` | Administrator |
| `GET /cart`, `DELETE /cart` | Signed-in user |
| `POST /cart/products/{id}`, `PUT /cart/products/{id}` | Signed-in user |
| `GET /profile`, `PUT /profile` | Signed-in user |

## How it is organized

```mermaid
flowchart LR
    Client --> Security[JWT filter and access rules]
    Security --> Controller[Controller: HTTP requests]
    Controller --> DAO[DAO: database access]
    DAO --> MySQL[(MySQL)]
```

Start with [the plain-language code tour](docs/CODE_TOUR.md). Controllers translate HTTP requests, models represent data, DAO interfaces describe database operations, and MySQL implementations execute parameterized SQL.

## Tests and limits

`mvn test` checks registration roles, password confirmation, duplicate accounts, HTTP permissions, missing products, JWT signatures/expiry, and a product DAO query. H2 is used only in tests.

This is a learning application, not a production deployment. Remaining work includes atomic account/profile creation, concurrent cart updates, broader input validation, database-specific integration tests, and a framework/dependency upgrade. Tokens have no refresh or revocation mechanism. The repository's previously committed signing key must not be used for a deployment.
