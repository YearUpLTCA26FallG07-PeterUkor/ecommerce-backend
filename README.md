# Clothing Store E-Commerce API

A Spring Boot REST API for an online clothing store. Shoppers can browse and filter products, log in, fill a shopping cart and update their profile. Admins can also manage the categories and products. Everything is saved in a MySQL database, so a user's cart is still there the next time they log in.

This is the backend. The website that uses it is in [ecommerce-frontend-clothingstore](https://github.com/YearUpLTCA26FallG07-PeterUkor/ecommerce-frontend-clothingstore).

## Features

- **Categories:** view all categories, view one, and see the products in it. Only an admin can add, update or delete a category.
- **Products:** search by category, price range and subcategory. Only an admin can add, update or delete a product.
- **Shopping cart:** add products, change the quantity, and clear the cart. Adding the same product again increases its quantity.
- **Profile:** view and update your name, contact information and address.
- **Login:** users log in and get a token. The cart and profile only work for logged in users, and each user can only see their own.

## Screenshots

### Filter by Category

<img src="images/category-filter.png" alt="Products filtered by category" width="600">

### Shopping Cart

<img src="images/cart.png" alt="Shopping cart" width="600">

### Profile

<img src="images/profile.png" alt="Profile page" width="600">

### Before and After

The website before each part of the API was built, and after.

| | Before | After |
|---|---|---|
| Categories | <img src="images/before-categories.png" alt="Loading categories failed" width="350"> | <img src="images/category-filter.png" alt="Categories working" width="350"> |
| Cart | <img src="images/before-cart.png" alt="Load cart failed" width="350"> | <img src="images/cart.png" alt="Cart working" width="350"> |
| Profile | <img src="images/before-profile.png" alt="Load profile failed" width="350"> | <img src="images/profile.png" alt="Profile working" width="350"> |

## Interesting Piece of Code

This is the method that adds a product to the cart, from `ShoppingCartService.java`:

```java
// add a product to the user's cart and return the updated cart
public ShoppingCart addProduct(int userId, int productId) {
    // check if the product is already in the cart
    CartItem cartItem = shoppingCartRepository.findByUserIdAndProductId(userId, productId);

    if (cartItem == null) {
        // not in cart, create a new row, quantity is 1 by default
        cartItem = new CartItem();
        cartItem.setUserId(userId);
        cartItem.setProductId(productId);
    } else {
        // already in cart, increase quantity by 1
        cartItem.setQuantity(cartItem.getQuantity() + 1);
    }

    // save to database
    shoppingCartRepository.save(cartItem);

    // return the updated cart
    return getByUserId(userId);
}
```

It is interesting because one button on the website can mean two different things. The first click has to create a new row, but clicking again should only change the quantity, so the same hoodie doesn't show up twice in the cart. Checking the database first decides which one to do, and the same `save` works for both.

## Bugs Fixed

The starter code came with two bugs in `ProductService.java`. Each fix has a unit test in `ProductServiceTest.java`.

### Bug 1 - Product Search

While investigating the search method in `ProductService.java`, I noticed that the method was filtering products based on whether they were featured. This caused non-featured products to be excluded from the search results. I removed the filter and verified that all matching products were returned.

| Before | After |
|---|---|
| <img src="images/bug1-before.webp" alt="Search test failing" width="350"> | <img src="images/bug1-after.webp" alt="Search test passing" width="350"> |

### Bug 2 - Product Stock

I noticed that other product fields were being updated correctly, but the stock was not changing. After comparing the fields in the `Product` entity with the update method, I discovered that the stock field was not being updated. I added the missing `setStock` line and tested the fix.

| Before | After |
|---|---|
| <img src="images/bug2-before.webp" alt="Stock test failing" width="350"> | <img src="images/bug2-after.webp" alt="Stock test passing" width="350"> |

## Endpoints

The endpoints I built:

| Method | URL | What it does | Who can use it |
|---|---|---|---|
| GET | `/categories` | get all categories | everyone |
| GET | `/categories/{id}` | get one category | everyone |
| GET | `/categories/{id}/products` | get the products in a category | everyone |
| POST | `/categories` | add a category | admin |
| PUT | `/categories/{id}` | update a category | admin |
| DELETE | `/categories/{id}` | delete a category | admin |
| GET | `/cart` | get your cart | logged in users |
| POST | `/cart/products/{id}` | add a product to your cart | logged in users |
| PUT | `/cart/products/{id}` | change the quantity | logged in users |
| DELETE | `/cart` | clear your cart | logged in users |
| GET | `/profile` | get your profile | logged in users |
| PUT | `/profile` | update your profile | logged in users |

The product endpoints I fixed:

| Method | URL | What it does | Who can use it |
|---|---|---|---|
| GET | `/products` | search with `cat`, `minPrice`, `maxPrice` and `subCategory` | everyone |
| PUT | `/products/{id}` | update a product | admin |

## How to Run

Requires Java 17 or newer and MySQL.

1. In MySQL Workbench, open and run `database/create_database_clothingstore.sql`. Running it again deletes the database and starts over.
2. Open the project folder in IntelliJ.
3. If your MySQL login is different from the one in `application.properties`, set `DB_USERNAME` and `DB_PASSWORD` as environment variables.
4. Open `src/main/java/org/yearup/ECommerceApplication.java` and click the green **Run** arrow next to `main`. The API starts at `http://localhost:8080`.
5. To use the website, open `index.html` from the frontend project in IntelliJ and open it in a browser.

### Tests

In IntelliJ, right click the `src/test/java` folder and click **Run 'All Tests'**.

<img src="images/unit-tests.webp" alt="Unit tests passing" width="600">

The API was also tested with Insomnia:

| Phase | Result |
|---|---|
| Phase 1 - Categories | Passed |
| Phase 2 - Bug Fixes | Passed |
| Phase 3 - Shopping Cart | Passed |
| Phase 4 - User Profile | Passed |
| Phase 5 - Checkout | Not implemented |

Category, shopping cart and profile results:

<img src="images/phase1-tests.webp" alt="Category tests, 40 of 40 passing" width="600">

<img src="images/phase3-tests.webp" alt="Shopping cart tests, 51 of 51 passing" width="600">

<img src="images/phase4-tests.webp" alt="Profile tests, 19 of 19 passing" width="600">

## Project Structure

```
src/main/java/org/yearup/
├── ECommerceApplication.java
├── controllers/     - handle the requests and send back the status codes
├── service/         - do the work for each part of the store
├── repository/      - read from and save to the database
├── models/          - products, categories, carts, profiles and users
└── security/        - login and tokens
```

## Notes

- Checkout is not part of this version.
- Built with Java 17, Spring Boot, Spring Data JPA, Spring Security and MySQL. The tests use JUnit and Mockito.

---

*README.md Written by Peter Ukor, reviewed with Anthropic's Claude.*
