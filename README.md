[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](/LICENSE)

# E-commerce Management System

A full-stack online store. Customers can browse products, add items to their cart, check out, and pay using Razorpay. Admins can manage products and orders.

The backend is a Spring Boot REST API secured with JWT authentication, while the frontend provides a user-friendly web interface that communicates with the backend. The frontend was developed with the assistance of AI. The project is designed to run locally.

## Features

- User registration and login with JWT authentication.
- Role-based authorization with `ROLE_USER` and `ROLE_ADMIN`.
- Product catalog: anyone can browse products, but only admins can create or edit them.
- Individual shopping carts with live product prices.
- Checkout converts the cart into a `PENDING` order within a single transaction.
- Stock is locked row by row during checkout to prevent overselling.
- Product prices are frozen when an order is placed, preserving historical order values.
- Razorpay payment integration in test mode.
- Payment verification using signature validation, with webhook support as a backup.
- Order lifecycle: `PENDING` to `CONFIRMED`, `CANCELLED`, or `FAILED`.
- Stock is restored when an order is cancelled or payment fails.
- Order ownership: customers can access and cancel only their own orders, while admins can manage all orders.
- Consistent JSON error responses (`400`, `401`, `403`, `404`, `409`, `502`).

## Tech Stack

| Part | Technology |
|---|---|
| Language and Framework | Java 21, Spring Boot 4.0 |
| Security | Spring Security, JWT (jjwt 0.12) |
| Data | Spring Data JPA, Hibernate, MySQL 8 |
| Payments | Razorpay Java SDK (Test Mode) |
| Build Tool | Maven |
| Frontend | React.js, AI-assisted development |
| API Communication | REST APIs |

## Screenshots

The following screenshots demonstrate the application's frontend and functionality.

![Screenshot 1](doc/img1.png)

![Screenshot 2](doc/img2.png)

![Screenshot 3](doc/img3.png)

![Screenshot 4](doc/img4.png)

![Screenshot 5](doc/img5.png)

![Screenshot 6](doc/img6.png)

![Screenshot 7](doc/img7.png)

![Screenshot 8](doc/img8.png)

<img src="doc/output.gif" width="800" alt="E-Commerce Demo">

## Getting Started

### Prerequisites

- JDK 21
- Maven 3.9+ (or the one built into IntelliJ)
- MySQL 8
- Node.js 18+
- A free Razorpay account for test API keys (only required to test payments)

### 1. Backend Setup

Create the configuration file and start the API from the `Ecomm/` directory:

```bash
mvn spring-boot:run
```

Alternatively, run the application directly from IntelliJ IDEA.

The database `ecommerce_db` is created automatically, and tables are generated on the first startup.

The backend API runs at:

```text
http://localhost:8080
```

#### Configure application.properties

This file contains database credentials and secret keys, so it is not included in the repository.

Create the file at:

```text
backend/src/main/resources/application.properties
```

Add the following configuration and replace the placeholder values:

```properties
spring.application.name=Ecomm

security.jwt.secretKey=YOUR_RANDOM_TEXT_OF_32_OR_MORE_CHARACTERS
security.jwt.accessTokenExpiration=86400000

# MySQL Database Configuration
spring.datasource.url=jdbc:mysql://localhost:3306/ecommerce_db?createDatabaseIfNotExist=true
spring.datasource.username=YOUR_MYSQL_USERNAME
spring.datasource.password=YOUR_MYSQL_PASSWORD
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver

spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
#spring.jpa.properties.hibernate.format_sql=true

# Server Port
server.port=8080

# Razorpay (Test Mode)
razorpay.key-id=YOUR_RAZORPAY_TEST_KEY_ID
razorpay.key-secret=YOUR_RAZORPAY_TEST_KEY_SECRET
razorpay.webhook-secret=ANY_TEXT_YOU_CHOOSE
```

On the first startup, the application also initializes the roles and creates a default admin account for local development.

**Default Admin Credentials**

| Email | Password |
|---|---|
| `admin@gmail.com` | `Admin123!` |

### 2. Frontend Setup

Navigate to the frontend directory:

```bash
cd ecomm-frontend
```

Install dependencies:

```bash
npm install
```

Start the development server:

```bash
npm run dev
```

Open the URL displayed in your terminal to access the application.

## Payments (Razorpay Test Mode)

1. Configure your Razorpay test keys in the three `razorpay.*` properties in `application.properties`.
2. Creating a payment requires valid Razorpay test credentials. Without them, the application can still start, but payment creation will return an error.
3. The endpoint `POST /api/payments/verify` verifies payments using Razorpay signature validation.
4. The webhook endpoint `POST /api/payments/webhook` provides an additional payment confirmation mechanism.
5. To receive actual webhooks during local development, use a tunneling service such as ngrok. Webhooks can be skipped for everyday local testing.

## API Overview

| Access | Routes |
|---|---|
| Public | `POST /api/auth/register`, `POST /api/auth/login`, `GET /api/products`, `GET /api/products/{id}`, `POST /api/payments/webhook` |
| Customer (JWT Required) | `GET /api/users/me`; Cart: `GET /api/cart`, `POST /api/cart/items`, `PUT` and `DELETE /api/cart/items/{productId}`, `DELETE /api/cart`, `POST /api/cart/checkout`; Orders: `GET /api/orders/my`, `GET /api/orders/{id}`, `PUT /api/orders/{id}/cancel`; Payments: `POST /api/payments/create/{orderId}`, `POST /api/payments/verify` |
| Admin Only | `POST /api/products`, `PUT /api/products/{id}`, `GET /api/users`, `GET /api/users/{id}`, `GET /api/orders`, `PUT /api/orders/{id}/status` |

**Authentication Header**

Send the JWT access token with protected API requests:

```http
Authorization: Bearer <token>
```

---

<div align="center">

### 👨‍💻 Pranav Nikam

*Thanks for exploring this project! Your feedback and suggestions are always welcome.*

🚀 **What's Next?**

Planning to build an advanced version of this E-Commerce application using **Microservices Architecture & Apache Kafka**.

🔗 [Follow the upcoming project](https://github.com/PranavNikam-15/E-Commerce-Application)

**Built with ❤️ using Java, Spring Boot & React.**

</div>

---