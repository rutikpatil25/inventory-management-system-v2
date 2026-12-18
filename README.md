`# Product Management & Order Processing System

Spring Boot backend with role-based access (USER / ADMIN / SUPER_ADMIN), cart validation and inventory-safe checkout.

**Stack:** Java 17, Spring Boot 3.3, Spring Data JPA / Hibernate, Spring Security (HTTP Basic), Bean Validation, MySQL / PostgreSQL (H2 for quick testing).

## Setup

### 1. Prerequisites
- JDK 17+
- Maven (or use IntelliJ's bundled Maven)
- MySQL 8 **or** PostgreSQL **or** nothing (H2 profile)

### 2. Choose a database

**MySQL (default)** - edit `src/main/resources/application.properties` and set your username/password. The database `order_db` is created automatically.

**PostgreSQL** - create the DB (`CREATE DATABASE order_db;`), adjust `application-postgres.properties`, run with profile `postgres`.

**H2 (no install)** - run with profile `h2`.

In IntelliJ: *Run > Edit Configurations > Active profiles* -> `h2` or `postgres`.
Or from a terminal:
```bash
mvn spring-boot:run                                   # MySQL
mvn spring-boot:run -Dspring-boot.run.profiles=postgres
mvn spring-boot:run -Dspring-boot.run.profiles=h2
```

### 3. Run
Open the folder in IntelliJ (it detects `pom.xml`), wait for Maven to import, run `OrderApplication`. API is on `http://localhost:8080`.

Tables are created automatically (`ddl-auto=update`). On first start roles, 3 accounts and a small demo catalog are seeded:

| Email | Password | Role |
|---|---|---|
| superadmin@example.com | Admin@123 | SUPER_ADMIN |
| admin@example.com | Admin@123 | ADMIN |
| user@example.com | User@123 | USER |

Authentication is HTTP Basic (email + password). Self-registration (`POST /api/auth/register`) always creates a USER; only a SUPER_ADMIN can change roles.

## Architecture
```
controller  -> REST endpoints, validation (@Valid), no business logic
service     -> business rules, transactions
repository  -> Spring Data JPA
entity      -> JPA entities (10 tables)
dto         -> request/response records (entities are never exposed)
mapper      -> entity -> DTO
exception   -> custom exceptions + GlobalExceptionHandler (@RestControllerAdvice)
config / security -> Spring Security, seed data
```

## Business rules
- **Cart validation is mandatory before payment.** `POST /api/orders/checkout` first checks the cart is non-empty and every product is enabled, then locks inventory rows (`PESSIMISTIC_WRITE`) and checks stock. Only then is payment (simulated) processed.
- **Checkout fails if inventory is insufficient** -> `409 Conflict` with a per-item message. Nothing is changed (single transaction, full rollback).
- **Inventory reduces only after a successful order**, in the same transaction, and the cart is emptied.
- Order items store a **price/name snapshot**, so later price changes don't alter past orders.
- Disabled products are hidden from users and can't be added to the cart or purchased.
- Users can only see their own addresses/orders.
- `POST /api/cart/validate` is a dry run so the UI can warn the user before checkout.
- Payment is simulated: `CARD`/`UPI` -> `PAID`, `COD` -> `PENDING`.

## Database schema
```
roles(id PK, name UNIQUE)
users(id PK, name, email UNIQUE, password, enabled, role_id FK->roles, created_at)
categories(id PK, name UNIQUE, description)
products(id PK, name, description, price, enabled, category_id FK->categories)
inventory(id PK, product_id FK->products UNIQUE, quantity)
cart(id PK, user_id FK->users UNIQUE)
cart_items(id PK, cart_id FK->cart, product_id FK->products, quantity, UNIQUE(cart_id, product_id))
addresses(id PK, user_id FK->users, full_name, phone, address_line1, address_line2, city, state, postal_code, country)
orders(id PK, user_id FK->users, address_id FK->addresses, status, payment_method, payment_status, total_amount, created_at)
order_items(id PK, order_id FK->orders, product_id FK->products, product_name, unit_price, quantity, line_total)
```
Relationships: user 1-1 cart, cart 1-N cart_items, user 1-N addresses, user 1-N orders, order 1-N order_items, category 1-N products, product 1-1 inventory, role 1-N users.

## API list

### Auth
| Method | Endpoint | Access | Description |
|---|---|---|---|
| POST | `/api/auth/register` | public | Register a USER |
| GET | `/api/auth/me` | any logged-in | Current user |

### Catalog (any logged-in user)
| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/categories` | List categories |
| GET | `/api/products?categoryId=` | Enabled products, optional category filter |
| GET | `/api/products/{id}` | Product details |

### USER
| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/cart` | View cart |
| POST | `/api/cart/items` | Add item `{productId, quantity}` (merges if already in cart) |
| PUT | `/api/cart/items/{itemId}` | Update quantity |
| DELETE | `/api/cart/items/{itemId}` | Remove item |
| DELETE | `/api/cart` | Clear cart |
| POST | `/api/cart/validate` | Dry-run validation |
| POST | `/api/addresses` | Add address |
| GET | `/api/addresses` | List my addresses |
| POST | `/api/orders/checkout` | Place order `{addressId, paymentMethod}` |
| GET | `/api/orders` | My orders |
| GET | `/api/orders/{id}` | One of my orders |

### ADMIN (and SUPER_ADMIN)
| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/admin/products?categoryId=` | All products incl. disabled, with stock |
| GET | `/api/admin/products/{id}` | Product details |
| POST | `/api/admin/products` | Add product (with initial stock) |
| PUT | `/api/admin/products/{id}` | Update name/description/price/category |
| PATCH | `/api/admin/products/{id}/price` | Update price |
| PATCH | `/api/admin/products/{id}/inventory` | Set stock quantity |
| PATCH | `/api/admin/products/{id}/status?enabled=true|false` | Enable / disable |
| PATCH | `/api/admin/products/{id}/category/{categoryId}` | Assign category |

### SUPER_ADMIN
| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/super-admin/users` | List users |
| GET | `/api/super-admin/users/{id}` | User details |
| PATCH | `/api/super-admin/users/{id}/role` | Change role `{role}` |
| PATCH | `/api/super-admin/users/{id}/status?enabled=` | Enable / disable user |
| POST | `/api/super-admin/categories` | Create category |
| PUT | `/api/super-admin/categories/{id}` | Update category |
| DELETE | `/api/super-admin/categories/{id}` | Delete (blocked if it has products) |
| GET | `/api/super-admin/orders` | View all orders |

## Error format
```json
{
  "timestamp": "2026-12-18T10:15:30",
  "status": 409,
  "error": "Conflict",
  "message": "Insufficient inventory for one or more items",
  "path": "/api/orders/checkout",
  "details": ["Insufficient inventory for 'Effective Java': requested 99, available 3"]
}
```
| Status | When |
|---|---|
| 400 | validation errors, empty/invalid cart, bad input |
| 401 / 403 | not logged in / wrong role |
| 404 | resource not found |
| 409 | duplicate data, insufficient inventory |

## Sample requests
- **IntelliJ:** open `sample-requests.http` and run requests directly (all flows covered).
- **curl:**
```bash
# browse
curl -u user@example.com:User@123 http://localhost:8080/api/products?categoryId=2

# add to cart
curl -u user@example.com:User@123 -X POST http://localhost:8080/api/cart/items \
  -H "Content-Type: application/json" -d '{"productId":1,"quantity":2}'

# add address
curl -u user@example.com:User@123 -X POST http://localhost:8080/api/addresses \
  -H "Content-Type: application/json" \
  -d '{"fullName":"Demo User","phone":"9876543210","addressLine1":"12 MG Road","city":"Pune","state":"Maharashtra","postalCode":"411001","country":"India"}'

# checkout
curl -u user@example.com:User@123 -X POST http://localhost:8080/api/orders/checkout \
  -H "Content-Type: application/json" -d '{"addressId":1,"paymentMethod":"UPI"}'

# admin: update stock
curl -u admin@example.com:Admin@123 -X PATCH http://localhost:8080/api/admin/products/1/inventory \
  -H "Content-Type: application/json" -d '{"quantity":100}'
```

## Notes
Not production-ready by design (as per the assignment): HTTP Basic instead of JWT, simulated payment, default seed passwords, `ddl-auto=update` instead of migrations.
`#   i n v e n t o r y - m a n a g e m e n t - s y s t e m - v 2  
 