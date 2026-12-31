package org.yearup.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.yearup.models.ShoppingCart;
import org.yearup.models.ShoppingCartItem;
import org.yearup.models.User;
import org.yearup.service.ProductService;
import org.yearup.service.ShoppingCartService;
import org.yearup.service.UserService;

import java.security.Principal;

// handle requests to http://localhost:8080/cart
// only logged in users should have access to these actions
@RestController
@RequestMapping("cart")
@CrossOrigin
@PreAuthorize("isAuthenticated()")
public class ShoppingCartController
{
    // a shopping cart controller depends on the service layer
    private ShoppingCartService shoppingCartService;
    private UserService userService;
    private ProductService productService;

    // initialize all services
    @Autowired
    public ShoppingCartController(ShoppingCartService shoppingCartService, UserService userService, ProductService productService) {
        this.shoppingCartService = shoppingCartService;
        this.userService = userService;
        this.productService = productService;
    }

    // each method in this controller requires a Principal object as a parameter
    @GetMapping
    public ShoppingCart getCart(Principal principal)
    {
        // get the currently logged in username
        String userName = principal.getName();
        // find database user by username
        User user = userService.getByUserName(userName);
        int userId = user.getId();

        // use the shoppingCartService to get all items in the cart and return the cart
        return shoppingCartService.getByUserId(userId);
    }

    // add a product to the cart and return 201, return 404 if product is not found
    // https://localhost:8080/cart/products/15  (15 is the productId to be added)
    @PostMapping("products/{productId}")
    public ResponseEntity<ShoppingCart> addProduct(@PathVariable int productId, Principal principal) {
        // check if product exists before adding
        if (productService.getById(productId) == null) {
            return ResponseEntity.notFound().build();
        }

        // get the logged in user
        User user = userService.getByUserName(principal.getName());

        // add product and return the updated cart
        ShoppingCart cart = shoppingCartService.addProduct(user.getId(), productId);
        return ResponseEntity.status(HttpStatus.CREATED).body(cart);
    }

    // update the quantity of a product in the cart, return 400 if quantity is less than 1
    // https://localhost:8080/cart/products/15  (15 is the productId to be updated)
    @PutMapping("products/{productId}")
    public ResponseEntity<ShoppingCart> updateQuantity(@PathVariable int productId, @RequestBody ShoppingCartItem item, Principal principal) {
        // reject zero and negative quantities
        if (item.getQuantity() < 1) {
            return ResponseEntity.badRequest().build();
        }

        // get the logged in user
        User user = userService.getByUserName(principal.getName());

        // update quantity and return the updated cart
        ShoppingCart cart = shoppingCartService.updateQuantity(user.getId(), productId, item.getQuantity());
        return ResponseEntity.ok(cart);
    }

    // clear the cart and return the empty cart
    @DeleteMapping
    public ShoppingCart clearCart(Principal principal) {
        // get the logged in user
        User user = userService.getByUserName(principal.getName());

        // delete everything in the cart
        return shoppingCartService.clearCart(user.getId());
    }
}
