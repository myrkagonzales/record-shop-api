<div align="center">

```text
 ____  _____ ____ ___  ____  ____     ____  _   _  ___  ____
|  _ \| ____/ ___/ _ \|  _ \|  _ \   / ___|| | | |/ _ \|  _ \
| |_) |  _|| |  | | | | |_) | | | |  \___ \| |_| | | | | |_) |
|  _ <| |__| |__| |_| |  _ <| |_| |   ___) |  _  | |_| |  __/
|_| \_\_____\____\___/|_| \_\____/   |____/|_| |_|\___/|_|
```

### **The Record Store — E-Commerce REST API**
*A Spring Boot & MySQL backend powering a vinyl, CD, and audio gear storefront.*

![Java](https://img.shields.io/badge/Java-17-b45309?style=for-the-badge&logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-4.0.2-1f1916?style=for-the-badge&logo=springboot&logoColor=white)
![MySQL](https://img.shields.io/badge/MySQL-recordshop-3b2a20?style=for-the-badge&logo=mysql&logoColor=white)
![JWT](https://img.shields.io/badge/Auth-JWT-92400e?style=for-the-badge&logo=jsonwebtokens&logoColor=white)

</div>

---

## About the Project

This is my Capstone 3 backend e-commerce API for **The Record Store** storefront. Starting from an existing Version 1 Spring Boot project, I completed the missing category service, fixed two production bugs in product search and inventory updates, and built out the **shopping cart**, **user profile**, and **checkout/order history** features end to end.

### Standout Features
- **3+ Vinyl Crate Deal:** Automatically applies a **10% discount** (`0.10`) to every vinyl record line item whenever a shopper has **3 or more vinyl records** in their cart — using the existing `discountPercent` field with zero database changes.
- **Rare-Pressing Stock Protection:** Before saving an order at checkout, the API verifies every item has enough stock left. Oversells return a clean **`409 Conflict`** inside an atomic `@Transactional` block so no partial orders or lost inventory ever happen.
- **Receipt Discount Snapshots & Order History:** Carries the exact dollar discount into `order_line_items.discount`, decrements `products.stock`, clears the cart, and lets logged-in shoppers view their own past receipts via `GET /orders`.

---

## Architecture

The API follows a layered **Controller → Service → Repository** architecture with stateless **JWT authentication** and Spring Data JPA talking to MySQL.

```mermaid
flowchart LR
    Client["Frontend / Insomnia"] --> Filter["JWT Auth Filter"]
    Filter --> Controller["@RestController Layer"]
    Controller --> Service["@Service Business Logic"]
    Service --> Repo["JpaRepository Layer"]
    Repo --> DB[("MySQL: recordshop")]
```

---

## Application Screenshots

> *Drop screenshots into an `images/` folder in the repo root (or swap the filenames below to match yours).*

| Storefront & Product Filtering | Cart with 3+ Vinyl Crate Deal | Checkout & Order Response (Insomnia) |
| :---: | :---: | :---: |
| ![Storefront](images/home.png) | ![Cart Crate Deal](images/cart-crate-deal.png) | ![Insomnia Checkout](images/insomnia-checkout.png) |

---

## Completed Phases

- [x] **Phase 1 — Categories:** Implemented `CategoryService` and `404` handling in `CategoriesController` with `ROLE_ADMIN` protection on `POST`, `PUT`, and `DELETE`.
- [x] **Phase 2 — Bug Fixes:**
  - *Bug 1 (`ProductService.search`):* Removed the `.filter(Product::isFeatured)` filter that was hiding all non-featured products, and ignored blank `subCategory` strings.
  - *Bug 2 (`ProductService.update`):* Added the missing `existing.setStock(product.getStock())` so stock edits persist to MySQL.
- [x] **Phase 3 — Shopping Cart:** Full `GET`, `POST`, `PUT`, and `DELETE` endpoints with `@Transactional` on `clearCart` and the automatic **3+ Vinyl Crate Deal**.
- [x] **Phase 4 — User Profile:** Created `ProfileController` and added `getByUserId` / `update` in `ProfileService` (keeps `userId` locked to the logged-in user).
- [x] **Phase 5 — Checkout & Orders:** Created `Order`, `OrderLineItem`, `OrderRepository`, `OrderLineItemRepository`, `OrderService`, and `OrdersController` with atomic `@Transactional` checkout, stock protection, and `GET /orders` history.

---

## API Endpoints

<details>
<summary><b>Click to expand full endpoint reference</b></summary>

### Auth
| Method | Endpoint | Auth | Notes |
| :--- | :--- | :--- | :--- |
| `POST` | `/register` | Public | Creates a new user and empty profile |
| `POST` | `/login` | Public | Returns JWT bearer token and user info |

### Categories & Products
| Method | Endpoint | Auth | Notes |
| :--- | :--- | :--- | :--- |
| `GET` | `/categories` | Public | List all categories |
| `GET` | `/categories/{id}` | Public | Single category (`404` if missing) |
| `GET` | `/categories/{categoryId}/products` | Public | Products in a category (`404` if missing) |
| `POST` / `PUT` / `DELETE` | `/categories` · `/categories/{id}` | `ADMIN` | Create, update, or delete categories |
| `GET` | `/products` | Public | Filter by `cat`, `minPrice`, `maxPrice`, `subCategory` |
| `GET` | `/products/{id}` | Public | Single product (`404` if missing) |
| `POST` / `PUT` / `DELETE` | `/products` · `/products/{id}` | `ADMIN` | Create, update (including `stock`), or delete |

### Shopping Cart, Profile & Orders
| Method | Endpoint | Auth | Notes |
| :--- | :--- | :--- | :--- |
| `GET` | `/cart` | Logged in | Returns cart items, Crate Deal discounts, and total |
| `POST` | `/cart/products/{productId}` | Logged in | Adds qty `1` or increments existing qty (`201 Created`) |
| `PUT` | `/cart/products/{productId}` | Logged in | Updates item quantity (`0` removes the item) |
| `DELETE` | `/cart` | Logged in | Clears the current user's cart |
| `GET` / `PUT` | `/profile` | Logged in | View or update the logged-in user's profile |
| `POST` | `/orders` | Logged in | Converts cart into order, updates stock, clears cart |
| `GET` | `/orders` | Logged in | Returns the logged-in user's past orders |

</details>

---

## Interesting Piece of Code: Atomic Vinyl Checkout

My favorite piece of code is `OrderService.checkout(int userId)` because it ties **every phase of the project together** in a single `@Transactional` method — reading the cart and Crate Deal discounts from Phase 3, pulling the shipping address from Phase 4, blocking oversells with `409 Conflict`, and updating `products.stock` using the bug fix from Phase 2:

```java
@Transactional
public Order checkout(int userId)
{
    ShoppingCart cart = shoppingCartService.getByUserId(userId);
    if (cart.getItems().isEmpty())
        throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Shopping cart is empty.");

    Profile profile = profileService.getByUserId(userId);
    if (profile == null)
        throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "User profile not found.");

    // Check stock before creating the order so we never oversell limited vinyl pressings
    for (ShoppingCartItem cartItem : cart.getItems().values())
    {
        Product product = cartItem.getProduct();
        if (cartItem.getQuantity() > product.getStock())
        {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Not enough stock for " + product.getName() + " (" + product.getStock() + " left)."
            );
        }
    }

    Order order = new Order();
    order.setUserId(userId);
    order.setDate(LocalDateTime.now());
    order.setAddress(profile.getAddress());
    order.setCity(profile.getCity());
    order.setState(profile.getState());
    order.setZip(profile.getZip());
    order.setShippingAmount(BigDecimal.ZERO);

    Order savedOrder = orderRepository.save(order);

    // Save line items with their discounted dollar amount and decrement stock
    List<OrderLineItem> savedLineItems = new ArrayList<>();
    for (ShoppingCartItem cartItem : cart.getItems().values())
    {
        Product product = cartItem.getProduct();
        BigDecimal subTotal = product.getPrice().multiply(BigDecimal.valueOf(cartItem.getQuantity()));
        BigDecimal discount = subTotal.multiply(cartItem.getDiscountPercent())
                                      .setScale(2, RoundingMode.HALF_UP);

        OrderLineItem lineItem = new OrderLineItem();
        lineItem.setOrderId(savedOrder.getOrderId());
        lineItem.setProductId(product.getProductId());
        lineItem.setSalesPrice(product.getPrice());
        lineItem.setQuantity(cartItem.getQuantity());
        lineItem.setDiscount(discount);

        savedLineItems.add(orderLineItemRepository.save(lineItem));

        product.setStock(product.getStock() - cartItem.getQuantity());
        productService.update(product.getProductId(), product);
    }

    savedOrder.setLineItems(savedLineItems);
    shoppingCartService.clearCart(userId);
    return savedOrder;
}
```

> **Why `@Transactional` matters:** If anything fails halfway through (for example, the second record in the cart is out of stock), Spring rolls back the entire transaction — so the customer never ends up with a half-built order and their cart stays intact.

---

## Running Locally

1. Run `database/create_database_recordshop.sql` in **MySQL Workbench** (creates the `recordshop` schema and demo users: `user`, `admin`, and `george`, all with password `password`).
2. Check MySQL credentials in `src/main/resources/application.properties` (defaults to `localhost:3306/recordshop`, `DB_USERNAME=root`, `DB_PASSWORD=password`).
3. Start `ECommerceApplication` in IntelliJ (API runs at `http://localhost:8080`).
4. Interactive API docs are available at `http://localhost:8080/swagger-ui.html`.

---

## Future Versions (Priority Roadmap)

1. **Record Metadata & Condition Grading** — Add `artist`, `release_year`, `rpm` (`33`/`45`), and grading (`NM`, `VG+`, `VG`) columns to `products` for deeper vinyl filtering.
2. **Saved Crate / Wishlist** — Let logged-in users bookmark albums without adding them to their active cart (`wishlists` table + `/wishlist` endpoints).
3. **Crate-Dig Surprise Picker** — Add `GET /products/crate-dig?maxPrice=35&cat=1` to recommend a random in-stock record under a shopper's budget.
4. **Payment Processing & Email Receipts** — Integrate a sandbox payment provider and order confirmation emails.
5. **Product Reviews & Ratings** — Allow customers who ordered an album to leave a rating and short review (`reviews` table).

---

<div align="center">
Built by <b>Myrka Gonzales</b> · <a href="https://github.com/myrkagonzales/otro-rollo-api">GitHub Repository</a>
</div>
