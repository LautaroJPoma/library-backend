📚 Library Commerce API

RESTful e-commerce backend built with Spring Boot.

This project implements a secure book commerce system including authentication, cart management and full purchase lifecycle handling.

🛠 Tech Stack:

- Spring Boot
- Spring Security (JWT)
- PostgreSQL
- JPA / Hibernate
- MapStruct
- Docker

🔐 Security

- Stateless authentication using JWT
- Role-based authorization (USER / ADMIN)
- Ownership validation in service layer
- Custom JWT authentication filter

🛒 Core Features

- User registration & login
- Shopping cart management
- Checkout with stock validation
- Purchase lifecycle (PENDING → PAID → CANCELLED)
- Stock restoration on cancellation
- Featured posts
- Pagination support

🔄 Backend Flow

Authentication:

1. User logs in using /api/auth/login
2. JWT token is generated
3. Client sends the token in: Authorization: Bearer <token>
4. JwtAuthenticationFilter validates the token
5. The request proceeds if the user is authenticated

Checkout Process:

1. User adds items to the cart
2. Checkout validates:
  - cart is not empty
  - posts are active
  - stock is available
3. A Purchase is created with status PENDING
4. PurchaseItems are generated
5. Stock is reduced
6. Cart is cleared

🌱 Mock Data

The application includes a data loader that inserts sample data at startup.

This allows testing the API immediately without manually creating records.

Mock data includes:
- Admin user
- Categories
- Genres
- Books
- Posts

🏗 Architecture

Layered architecture:

- Controller → REST endpoints
- Service → Business logic
- Repository → Data access
- DTO + MapStruct → Clean mapping
- Security layer → JWT-based stateless authentication

🚀 Running the Application

- With Docker: docker compose up -d

- Without Docker: Configure PostgreSQL in application.properties and run:
mvn spring-boot:run

📌 Highlights

- Fully stateless REST API
- Secure JWT authentication
- Real purchase lifecycle handling
- Clean architecture with DTO separation

👨‍💻 Author

Lautaro Poma Ortiz
Fullstack Developer