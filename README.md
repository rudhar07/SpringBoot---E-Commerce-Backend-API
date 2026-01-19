# Spring Boot E-Commerce Backend API

A complete RESTful API for an e-commerce platform built with Spring Boot, JPA, and H2 Database.

## 🚀 Features

- **Product Management**: CRUD operations for products with categories and pricing
- **User Management**: User registration and authentication-ready structure
- **Shopping Cart**: Add, update, and manage cart items
- **Order Processing**: Complete order lifecycle with payment integration
- **Payment Simulation**: Mock payment processing with status tracking
- **H2 Database**: File-based persistence with web console access
- **RESTful API**: Clean REST endpoints with proper HTTP methods

## 🛠️ Tech Stack

- **Java 17**
- **Spring Boot 3.2.0**
- **Spring Data JPA**
- **H2 Database**
- **Spring Security** (configured for API access)
- **Maven** for build management

## 📋 Prerequisites

- Java 17 or higher
- Maven 3.6+

## 🚀 Getting Started

### Clone the Repository
```bash
git clone https://github.com/rudhar07/SpringBoot---E-Commerce-Backend-API.git
cd SpringBoot---E-Commerce-Backend-API
```

### Run the Application
```bash
mvn spring-boot:run
```

The application will start on `http://localhost:8080`

## 📊 Database Access

### H2 Console
- **URL**: `http://localhost:8080/h2-console`
- **JDBC URL**: `jdbc:h2:file:./data/ecommerce`
- **Username**: `sa`
- **Password**: `password`

## 📚 API Documentation

### Products API

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/products` | Get all products |
| GET | `/api/products/{id}` | Get product by ID |
| GET | `/api/products/available` | Get available products |
| GET | `/api/products/category/{category}` | Get products by category |
| GET | `/api/products/search?name={name}` | Search products by name |
| GET | `/api/products/price?min={min}&max={max}` | Get products by price range |
| POST | `/api/products` | Create new product |
| PUT | `/api/products/{id}` | Update product |
| DELETE | `/api/products/{id}` | Delete product |

### Users API

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/users` | Get all users |
| GET | `/api/users/{id}` | Get user by ID |
| GET | `/api/users/username/{username}` | Get user by username |
| GET | `/api/users/email/{email}` | Get user by email |
| POST | `/api/users` | Create new user |
| PUT | `/api/users/{id}` | Update user |
| DELETE | `/api/users/{id}` | Delete user |

### Cart API

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/cart/{userId}` | Get cart items for user |
| POST | `/api/cart/{userId}/add` | Add item to cart |
| PUT | `/api/cart/{userId}/update` | Update cart item quantity |
| DELETE | `/api/cart/{userId}/remove` | Remove item from cart |
| DELETE | `/api/cart/{userId}/clear` | Clear entire cart |
| GET | `/api/cart/{userId}/total` | Get cart total price |
| GET | `/api/cart/{userId}/count` | Get cart item count |

### Orders API

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/orders` | Get all orders |
| GET | `/api/orders/user/{userId}` | Get orders by user |
| GET | `/api/orders/{id}` | Get order by ID |
| POST | `/api/orders` | Create new order |
| PUT | `/api/orders/{id}/status` | Update order status |
| DELETE | `/api/orders/{id}/cancel` | Cancel order |
| GET | `/api/orders/status/{status}` | Get orders by status |

### Payments API

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/payments` | Get all payments |
| GET | `/api/payments/user/{userId}` | Get payments by user |
| GET | `/api/payments/{id}` | Get payment by ID |
| GET | `/api/payments/order/{orderId}` | Get payment by order |
| POST | `/api/payments` | Process payment |
| PUT | `/api/payments/{id}/refund` | Refund payment |
| GET | `/api/payments/status/{status}` | Get payments by status |

## 📝 Sample API Usage

### Create a Product
```bash
POST /api/products
Content-Type: application/json

{
  "name": "Laptop",
  "description": "High-performance laptop",
  "price": 999.99,
  "stockQuantity": 50,
  "category": "Electronics",
  "available": true
}
```

### Create a User
```bash
POST /api/users
Content-Type: application/json

{
  "username": "johndoe",
  "email": "john@example.com",
  "password": "password123",
  "roles": ["USER"]
}
```

### Create an Order
```bash
POST /api/orders?userId=user123&shippingAddress=123 Main St
```

## 🏗️ Project Structure

```
src/main/java/com/example/ecommerce/
├── EcommerceApplication.java          # Main application class
├── config/
│   └── SecurityConfig.java           # Security configuration
├── controller/                       # REST controllers
│   ├── CartController.java
│   ├── OrderController.java
│   ├── PaymentController.java
│   ├── ProductController.java
│   └── UserController.java
├── model/                           # JPA entities
│   ├── CartItem.java
│   ├── Order.java
│   ├── OrderItem.java
│   ├── Payment.java
│   ├── Product.java
│   └── User.java
├── repository/                      # JPA repositories
│   ├── CartItemRepository.java
│   ├── OrderRepository.java
│   ├── PaymentRepository.java
│   ├── ProductRepository.java
│   └── UserRepository.java
└── service/                        # Business logic
    ├── CartService.java
    ├── OrderService.java
    ├── PaymentService.java
    ├── ProductService.java
    └── UserService.java
```

## 🔧 Configuration

Application properties are in `src/main/resources/application.properties`:

```properties
spring.main.allow-circular-references=true
spring.datasource.url=jdbc:h2:file:./data/ecommerce
spring.datasource.driverClassName=org.h2.Driver
spring.datasource.username=sa
spring.datasource.password=password
spring.jpa.database-platform=org.hibernate.dialect.H2Dialect
spring.jpa.hibernate.ddl-auto=create-drop
spring.h2.console.enabled=true
spring.h2.console.path=/h2-console
```

## 🧪 Testing

Run tests with:
```bash
mvn test
```

## 📦 Build

Build the application:
```bash
mvn clean package
```

Run the JAR:
```bash
java -jar target/ecommerce-0.0.1-SNAPSHOT.jar
```

## 🤝 Contributing

1. Fork the repository
2. Create a feature branch
3. Commit your changes
4. Push to the branch
5. Create a Pull Request

## 📄 License

This project is open source and available under the [MIT License](LICENSE).

## 📞 Support

For questions or issues, please open an issue on GitHub.

---

**Built with ❤️ using Spring Boot**