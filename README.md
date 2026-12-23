# Autoparts Order Management

Orders, stock and GST invoices for an auto parts manufacturer. The company, customers and all data are made up.

**Live demo:** _add the Vercel link here_ (sign in with "Use demo account")

## Architecture

Client-server. The browser client calls a REST API; the server is split into layers.

```
frontend/  (HTML, CSS, JavaScript on Vercel)
    |  JSON over HTTPS, JWT in the Authorization header
orderManagement/  (Java 21, Spring Boot 4.1)
    controller   HTTP requests, input validation
    service      business rules, transactions
    repository   database access (Spring Data JPA)
    entity       database tables       dto   request and response shapes
    config       security, settings    exception   JSON error responses
    |
H2 in memory by default, or MySQL (tables created by Flyway)
```

## Main rules

- Order flow: created, confirmed (stock deducted), invoiced. An order can be cancelled until it is invoiced, and stock is returned.
- GST: CGST and SGST within the seller's state, IGST for other states, from the state code in the GSTIN.
- An order can have only one invoice. Invoices keep a copy of customer and part details.
- Stock cannot go below zero. Every stock change is recorded, and optimistic locking stops two people selling the same stock.
- `SALES` users manage customers, orders and invoices. Only `ADMIN` can change parts and stock.

## Run on Windows

Backend, in PowerShell:

```powershell
cd orderManagement
$env:ADMIN_PASSWORD = "choose-a-password"
.\mvnw.cmd spring-boot:run
```

Frontend, in a second terminal opened in this folder:

```powershell
jwebserver -p 5500 -d "$PWD\frontend"
```

Open http://localhost:5500. Run the tests with `.\mvnw.cmd test` inside `orderManagement`.

To use MySQL, create an empty database and set these before starting:

```powershell
$env:DB_URL = "jdbc:mysql://localhost:3306/OrderManagement"
$env:DB_USERNAME = "root"
$env:DB_PASSWORD = "your-password"
```

MySQL on Windows shows table names in lowercase. On Linux servers they stay in PascalCase.

## API

| Method | Path | Access |
|---|---|---|
| POST | `/api/auth/login` | public |
| GET | `/api/dashboard` | public |
| GET, POST, PUT | `/api/customers` | signed in |
| GET | `/api/parts` | signed in |
| POST, PUT | `/api/parts`, `/api/parts/{id}/stock` | ADMIN |
| GET, POST | `/api/orders`, `/api/orders/{id}/confirm`, `/cancel`, `/invoice` | signed in |
| GET | `/api/invoices`, `/api/invoices/{id}` | signed in |

## Next versions

- Ask questions about orders in plain English (AI)
- E-invoice service as a separate microservice
- Invoice PDF with QR code
