# Fruit Vendor Management System

A simple web app for a small fruit shop owner to manage fruits, stock and customer orders.
Spring Boot + Spring Security (JWT) + MySQL backend, React (Vite) frontend.

## Features
- Register / Login (BCrypt password hashing, JWT token). All management APIs are protected.
- Fruits: add, view, edit, delete (name, category, price per kg, quantity, description, image URL)
- Inventory: stock view, update stock, low-stock warning (10 kg or less), search by name, filter by category
- Orders: create with several fruits (total calculated by the backend), view, edit, confirm, cancel
- Dashboard: total fruits, total stock, number of orders, sales total, low-stock items

## Order rules
| Action | What happens |
|---|---|
| Create order | Saved as PENDING. Stock is NOT changed. |
| Edit order | Allowed only while PENDING. |
| Confirm order | Checks stock for every fruit, then reduces stock. Not enough stock -> error, nothing changes. |
| Cancel order | PENDING -> just cancelled. CONFIRMED -> stock is given back. |
| Sales total | Sum of CONFIRMED orders only. |

## Requirements
Java 17, Maven 3.9+ (or an IDE with Maven support), MySQL 8, Node.js 18+

## 1. Run the backend (Terminal 1)
```
cd fruit-vendor-management/backend
$env:DB_PASSWORD = "your-mysql-password"      # Windows PowerShell
# export DB_PASSWORD="your-mysql-password"    # Mac/Linux
mvn spring-boot:run
```
Backend runs on http://localhost:8080. The database `fruit_vendor_db` and all tables are created
automatically. Six sample fruits are added on the first start (delete `config/DataSeeder.java` if you don't want them).

## 2. Run the frontend (Terminal 2)
```
cd fruit-vendor-management/frontend
npm install
npm run dev
```
Open http://localhost:5173, register an account and log in.

## 3. Test the APIs in Postman
Base URL: `http://localhost:8080`. Register or log in first, copy the `token`, then for every other
request choose **Authorization -> Bearer Token** and paste it.

| Request | Method | URL | Body (JSON) |
|---|---|---|---|
| Register | POST | /api/auth/register | `{"name":"Rama","email":"rama@test.com","password":"123456"}` |
| Login | POST | /api/auth/login | `{"email":"rama@test.com","password":"123456"}` |
| Add fruit | POST | /api/fruits | `{"name":"Grapes","category":"SEASONAL","pricePerKg":120,"quantityKg":25,"description":"Green grapes","imageUrl":""}` |
| List / search / filter | GET | /api/fruits?search=man&category=TROPICAL | - |
| Get one | GET | /api/fruits/1 | - |
| Update fruit | PUT | /api/fruits/1 | same body as Add fruit |
| Update stock | PATCH | /api/fruits/1/stock | `{"quantityKg": 40}` |
| Low-stock list | GET | /api/fruits/low-stock | - |
| Delete fruit | DELETE | /api/fruits/1 | - |
| Create order | POST | /api/orders | `{"customerName":"Anand","customerPhone":"9876543210","items":[{"fruitId":1,"quantityKg":2.5},{"fruitId":2,"quantityKg":3}]}` |
| List orders | GET | /api/orders (or ?status=PENDING) | - |
| Update order | PUT | /api/orders/1 | same body as Create order (PENDING only) |
| Confirm order | PUT | /api/orders/1/confirm | - |
| Cancel order | PUT | /api/orders/1/cancel | - |
| Dashboard | GET | /api/dashboard | - |

Expected errors: invalid fields -> 400, wrong password -> 401, no token -> 401, unknown id -> 404,
duplicate email or fruit name -> 409, not enough stock when confirming -> 409.

## Project structure
```
backend/src/main/java/com/fruitvendor/
  config/       SecurityConfig (BCrypt, JWT filter, CORS), DataSeeder (sample fruits)
  security/     JwtUtil, JwtAuthFilter
  entity/       User, Fruit, Order, OrderItem, Category, OrderStatus
  repository/   UserRepository, FruitRepository, OrderRepository
  dto/          request/response records
  service/      AuthService, FruitService, OrderService, DashboardService
  controller/   AuthController, FruitController, OrderController, DashboardController
  exception/    custom exceptions + GlobalExceptionHandler
frontend/src/   api/axios.js, constants.js, components/, pages/, App.jsx, index.css
```

## Push to GitHub
Create an EMPTY repository named `fruit-vendor-management` on GitHub, then in the project root:
```
git init
git add .
git commit -m "Initial commit: Fruit Vendor Management System"
git branch -M main
git remote add origin https://github.com/<your-username>/fruit-vendor-management.git
git push -u origin main
```
The database password is read from the `DB_PASSWORD` environment variable, so no secret is stored in the code.
