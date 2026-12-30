 <div align="center">

# OTRO ROLLO!

### A little bit of music, a whole lot of personality. 🎶

*A full-stack record shop application featuring vinyl records, CDs, music accessories, and online checkout.*

![Java](https://img.shields.io/badge/Java-17-E6A23C?style=for-the-badge&logo=openjdk&logoColor=30251F)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-4.0.2-D95735?style=for-the-badge&logo=springboot&logoColor=white)
![MySQL](https://img.shields.io/badge/MySQL-Database-168C8C?style=for-the-badge&logo=mysql&logoColor=white)
![JavaScript](https://img.shields.io/badge/JavaScript-Frontend-F2D6A2?style=for-the-badge&logo=javascript&logoColor=30251F)
![JWT](https://img.shields.io/badge/Authentication-JWT-30251F?style=for-the-badge&logo=jsonwebtokens&logoColor=white)

[Backend Repository](https://github.com/myrkagonzales/record-shop-api) · [Frontend Repository](https://github.com/myrkagonzales/capstone-client-recordshop)

</div>

---

## About OTRO ROLLO!

OTRO ROLLO! is my Capstone 3 record shop project. I built this application around a vintage-inspired record store concept, bringing together a colorful storefront and a Spring Boot REST API.

The project includes a product catalog, category browsing, user accounts, shopping cart functionality, and checkout. The frontend communicates with the backend API to retrieve products, manage shopping carts, and complete orders.

The goal was to bring the different pieces of an e-commerce application together and put the concepts I've learned into practice.

## Project Repositories

| Repository | Description |
|---|---|
| [record-shop-api](https://github.com/myrkagonzales/record-shop-api) | Java Spring Boot backend and REST API |
| [capstone-client-recordshop](https://github.com/myrkagonzales/capstone-client-recordshop) | JavaScript storefront and user interface |

The two repositories are separate projects that work together through API requests.

## Storefront Preview

The storefront uses a warm, vintage-inspired color palette with sunset orange, golden yellow, turquoise, and sandy beige.

## Application Screenshots

| Storefront & Product Filtering | Shopping Cart & Vinyl Crate Deal | Checkout Response |
|:---:|:---:|:---:|
| ![OTRO ROLLO Storefront](images/OTRO-ROLLO-Storefront.png) | ![Shopping Cart and Vinyl Crate Deal](images/OTRO-ROLLO-Cart-Crate-Deal.png) | ![Insomnia Checkout Response](images/Insomnia%20Checkout.png) |

## Features

### Storefront and Product Browsing
- Browse available vinyl records, CDs, and music accessories.
- Filter products by category, genre, and price range.
- Featured products appear first in the storefront.
- View individual product details, including cover art, description, price, genre, and stock.
- Responsive product grid and custom storefront styling.

### User Accounts
- User registration and login.
- JWT-based authentication.
- Profile information retrieval and updates.
- Shopping cart access for logged-in users.

### Shopping Cart
- Add products to the shopping cart.
- Update product quantities.
- Remove individual items.
- Clear the shopping cart.
- View cart totals and applicable discounts.

### 3+ Vinyl Crate Deal
One of the custom features I added is the **3+ Vinyl Crate Deal**.

When a customer adds three or more vinyl records to their cart, each vinyl record receives a 10% discount.

### Checkout and Orders
- Complete checkout using the shopping cart.
- Retrieve shipping information from the user's profile.
- Validate product stock before placing an order.
- Decrease inventory after successful checkout.
- Clear the cart after a successful order.
- View previous orders.

---

## Backend Architecture

The backend follows a layered architecture:

```text
Frontend / Insomnia
        |
        v
   Controllers
        |
        v
    Services
        |
        v
   Repositories
        |
        v
      MySQL
```

- **Controllers:** Handle incoming HTTP requests and responses.
- **Services:** Contain application logic and business rules.
- **Repositories:** Handle database operations using Spring Data JPA.
- **MySQL:** Stores application data.

JWT authentication protects endpoints that require a logged-in user or administrator access.

## Technologies Used

### Backend
- Java 17
- Spring Boot
- Spring Data JPA
- MySQL
- Maven
- JWT Authentication
- REST API

### Frontend
- HTML
- CSS
- JavaScript
- Axios
- Handlebars templates
- Bootstrap

### Development Tools
- IntelliJ IDEA
- Insomnia
- MySQL Workbench
- Git
- GitHub

---

## API Endpoints

The backend provides the following main endpoints.

<details>
<summary><b>Authentication</b></summary>

| Method | Endpoint | Description |
|---|---|---|
| POST | `/register` | Register a new user |
| POST | `/login` | Authenticate and receive a JWT |

</details>

<details>
<summary><b>Categories and Products</b></summary>

| Method | Endpoint | Description |
|---|---|---|
| GET | `/categories` | Retrieve all categories |
| GET | `/categories/{id}` | Retrieve a category |
| GET | `/categories/{categoryId}/products` | Retrieve products in a category |
| POST | `/categories` | Create a category (Admin) |
| PUT | `/categories/{id}` | Update a category (Admin) |
| DELETE | `/categories/{id}` | Delete a category (Admin) |
| GET | `/products` | Retrieve and filter products |
| GET | `/products/{id}` | Retrieve an individual product |
| POST | `/products` | Create a product (Admin) |
| PUT | `/products/{id}` | Update a product (Admin) |
| DELETE | `/products/{id}` | Delete a product (Admin) |

</details>

<details>
<summary><b>Shopping Cart</b></summary>

| Method | Endpoint | Description |
|---|---|---|
| GET | `/cart` | Retrieve the current user's cart |
| POST | `/cart/products/{productId}` | Add a product |
| PUT | `/cart/products/{productId}` | Update a product quantity |
| DELETE | `/cart` | Clear the cart |

</details>

<details>
<summary><b>Profile and Orders</b></summary>

| Method | Endpoint | Description |
|---|---|---|
| GET | `/profile` | Retrieve the current user's profile |
| PUT | `/profile` | Update the current user's profile |
| POST | `/orders` | Complete checkout |
| GET | `/orders` | Retrieve the current user's order history |

</details>

---

## Important Backend Implementation

### Transactional Checkout

One of the most important parts of the backend is the checkout process in `OrderService`.

The checkout method brings together several pieces of the application:

1. Retrieves the customer's shopping cart.
2. Checks that the cart is not empty.
3. Retrieves the customer's profile and shipping information.
4. Validates available inventory before creating the order.
5. Saves the order and its line items.
6. Updates product inventory.
7. Clears the shopping cart.

The checkout method uses Spring's `@Transactional` annotation so database changes are rolled back if an error occurs during the transaction.

### Inventory Protection

The API checks product stock before completing an order. If a requested quantity exceeds available inventory, the API returns a `409 Conflict` response rather than completing an order with insufficient stock.

---

## Running the Backend Locally

1. Clone the backend repository:

   ```bash
   git clone https://github.com/myrkagonzales/record-shop-api.git
   ```

2. Open the project in IntelliJ IDEA.

3. Run the database script:

   ```text
   database/create_database_recordshop.sql
   ```

   Use MySQL Workbench to create the database and load the sample data.

4. Configure your local database connection using the project's existing configuration and environment variables:

   - `DB_NAME`
   - `DB_USERNAME`
   - `DB_PASSWORD`

5. Run `ECommerceApplication` in IntelliJ.

6. The backend API runs locally at:

   ```text
   http://localhost:8080
   ```

## Running the Frontend Locally

1. Clone the frontend repository:

   ```bash
   git clone https://github.com/myrkagonzales/capstone-client-recordshop.git
   ```

2. Open the project in IntelliJ IDEA.

3. Make sure the backend API is running.

4. Check the frontend configuration to ensure its API base URL points to:

   ```text
   http://localhost:8080
   ```

5. Open `index.html` using your local development server.

---

## Future Improvements

Some ideas I'd like to explore in future versions include:

- Product reviews and customer ratings.
- A saved wishlist for customers.
- More detailed album information and filtering.
- Payment processing integration.
- Order confirmation emails.

---

<div align="center">

### Thanks for stopping by OTRO ROLLO!

*Music is universal. No matter where you're from or what you listen to, there's a record for everyone*

**Built by Myrka Gonzales**

[GitHub](https://github.com/myrkagonzales)

</div>
