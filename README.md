# XDrop Backend

**XDrop** is the video-first e-commerce platform by [OrbitronX](https://orbitronx.com). This Spring Boot service is the commerce backbone — it powers the XDrop mobile app via REST APIs and exposes a **gRPC server** that the OrbitronX backend calls to query products, retrieve product details, and record likes.

---

## Tech Stack

| Layer | Technology |
|---|---|
| Runtime | Java 17 |
| Framework | Spring Boot 3.2.0 |
| REST API | Spring MVC |
| Security | Spring Security + JWT (jjwt 0.12.3) |
| Database | H2 (dev) / PostgreSQL (prod) |
| ORM | Spring Data JPA / Hibernate |
| gRPC Server | grpc-netty-shaded 1.62.2 |
| Proto | protobuf-java 3.25.3 |
| Build | Maven 3.x |

---

## Project Structure

```
xdrop-backend/
├── pom.xml
├── src/main/
│   ├── java/com/orbitronx/xdrop/
│   │   ├── XDropApplication.java        # Entry point + seed data
│   │   ├── config/                      # Security & gRPC config
│   │   ├── controller/                  # REST controllers
│   │   ├── grpc/                        # gRPC server (ProductGrpcService)
│   │   ├── service/                     # Business logic
│   │   ├── model/                       # JPA entities
│   │   ├── repository/                  # Spring Data repositories
│   │   ├── dto/                         # Request/response DTOs
│   │   ├── security/                    # JWT provider & filter
│   │   └── exception/                   # Global error handling
│   └── resources/
│       ├── application.yml
│       └── proto/xdrop_product.proto    # gRPC service definition
```

---

## How to Run

### Prerequisites
- Java 17+
- Maven 3.8+

### Start the server

```bash
cd xdrop-backend
mvn spring-boot:run
```

The REST API will be available at: `http://localhost:8081`  
The gRPC server will start on port: `9090`  
The H2 console (dev only): `http://localhost:8081/h2-console`

### Build a JAR

```bash
mvn clean package -DskipTests
```

The JAR will be at `target/xdrop-backend-1.0.0.jar`.

### Generate proto stubs

```bash
mvn generate-sources
```

After generation, activate the gRPC service implementation in `ProductGrpcService.java` by:
1. Extending `ProductServiceGrpc.ProductServiceImplBase`
2. Uncommenting `.addService(this)` in `startGrpcServer()`
3. Uncommenting the three `@Override` RPC methods

---

## REST API Endpoints

### Auth

| Method | Endpoint | Auth | Description |
|---|---|---|---|
| POST | `/api/auth/login` | Public | Login, returns JWT |
| POST | `/api/auth/register` | Public | Register new account |
| GET | `/api/auth/me` | Required | Get current user profile |

### Products

| Method | Endpoint | Auth | Description |
|---|---|---|---|
| GET | `/api/products/feed` | Public | Paginated product feed |
| GET | `/api/products/search` | Public | Search by `?q=&category=&page=&size=` |
| GET | `/api/products/categories` | Public | List all categories |
| GET | `/api/products/{id}` | Public | Get single product |
| POST | `/api/products/{id}/like` | Required | Like a product |

### Orders

| Method | Endpoint | Auth | Description |
|---|---|---|---|
| GET | `/api/orders` | Required | Get user's orders |
| POST | `/api/orders` | Required | Create new order |
| GET | `/api/orders/{id}` | Required | Get order detail |
| PUT | `/api/orders/{id}/cancel` | Required | Cancel an order |
| GET | `/api/orders/{id}/track` | Required | Get tracking info |

### Seller (SELLER role required)

| Method | Endpoint | Auth | Description |
|---|---|---|---|
| GET | `/api/seller/products` | SELLER | List seller's products |
| POST | `/api/seller/products` | SELLER | Create product listing |
| PUT | `/api/seller/products/{id}` | SELLER | Update product listing |
| DELETE | `/api/seller/products/{id}` | SELLER | Delete product listing |
| GET | `/api/seller/orders` | SELLER | Incoming orders |
| GET | `/api/seller/stats` | SELLER | Revenue, orders, product count |

---

## gRPC Server

The gRPC server runs on port **9090** and implements the `ProductService` defined in:

```
src/main/resources/proto/xdrop_product.proto
```

### RPC Methods

| RPC | Request | Response | Description |
|---|---|---|---|
| `ListProducts` | `ListProductsRequest` | `ListProductsResponse` | Paginated product list |
| `GetProduct` | `GetProductRequest` | `GetProductResponse` | Single product by ID |
| `LikeProduct` | `LikeProductRequest` | `LikeProductResponse` | Increment like count |

### Connecting from OrbitronX backend

```java
// In orbitronx-backend, create a gRPC channel to XDrop:
ManagedChannel channel = ManagedChannelBuilder
    .forAddress("localhost", 9090)
    .usePlaintext()
    .build();

ProductServiceGrpc.ProductServiceBlockingStub stub =
    ProductServiceGrpc.newBlockingStub(channel);

// List products
ListProductsResponse response = stub.listProducts(
    ListProductsRequest.newBuilder()
        .setPage(0)
        .setSize(20)
        .build()
);
```

---

## Embedding in OrbitronX

To run XDrop alongside the OrbitronX backend:

1. **Build the XDrop JAR:**
   ```bash
   cd xdrop-backend
   mvn clean package -DskipTests
   ```

2. **Copy the JAR to OrbitronX:**
   ```bash
   cp target/xdrop-backend-1.0.0.jar ../orbitronx-backend/libs/
   ```

3. **Run both services** (in separate terminals):
   ```bash
   # Terminal 1 — XDrop (REST :8081, gRPC :9090)
   java -jar xdrop-backend/target/xdrop-backend-1.0.0.jar

   # Terminal 2 — OrbitronX (REST :8080)
   cd orbitronx-backend && mvn spring-boot:run
   ```

4. **Configure OrbitronX** to point its gRPC client at `localhost:9090`.

---

## Demo Credentials

| Username | Password | Role |
|---|---|---|
| `seller1` | `seller123` | SELLER |
| `buyer1` | `buyer123` | USER |

### Quick login example

```bash
curl -X POST http://localhost:8081/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"buyer1","password":"buyer123"}'
```

Use the returned `token` as `Authorization: Bearer <token>` on authenticated endpoints.

---

## H2 Console (Dev)

- URL: `http://localhost:8081/h2-console`
- JDBC URL: `jdbc:h2:mem:xdropdb`
- Username: `sa`
- Password: `password`

---

## Proto File Location

```
src/main/resources/proto/xdrop_product.proto
```

Run `mvn generate-sources` to compile it into Java stubs under `target/generated-sources/`.

---

## Actuator

Health and metrics are available at:
- `http://localhost:8081/actuator/health`
- `http://localhost:8081/actuator/info`
