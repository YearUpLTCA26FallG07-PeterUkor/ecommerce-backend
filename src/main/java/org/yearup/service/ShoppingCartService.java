package org.yearup.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.yearup.models.CartItem;
import org.yearup.models.Product;
import org.yearup.models.ShoppingCart;
import org.yearup.models.ShoppingCartItem;
import org.yearup.repository.ShoppingCartRepository;

import java.util.List;

@Service
public class ShoppingCartService
{
    // a shopping cart is built from cart rows plus a product lookup for each row
    private final ShoppingCartRepository shoppingCartRepository;
    private final ProductService productService;

    public ShoppingCartService(ShoppingCartRepository shoppingCartRepository, ProductService productService)
    {
        this.shoppingCartRepository = shoppingCartRepository;
        this.productService = productService;
    }

    // get all items in the user's cart and return the cart
    public ShoppingCart getByUserId(int userId) {
        // create an empty cart
        ShoppingCart cart = new ShoppingCart();

        // get the user's cart rows from the database
        List<CartItem> cartItems = shoppingCartRepository.findByUserId(userId);

        // go through each row and add it to the cart
        for (CartItem cartItem : cartItems) {
            // row only has the product id, so get the full product
            Product product = productService.getById(cartItem.getProductId());

            // create shopping cart item with the product and quantity
            ShoppingCartItem item = new ShoppingCartItem();
            item.setProduct(product);
            item.setQuantity(cartItem.getQuantity());

            // add item to cart
            cart.add(item);
        }

        return cart;
    }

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

    // update the quantity of a product and return the updated cart
    public ShoppingCart updateQuantity(int userId, int productId, int quantity) {
        // get the product's row from the user's cart
        CartItem cartItem = shoppingCartRepository.findByUserIdAndProductId(userId, productId);

        // update only if the product is in the cart
        if (cartItem != null) {
            // replace the old quantity and save
            cartItem.setQuantity(quantity);
            shoppingCartRepository.save(cartItem);
        }

        // return the updated cart
        return getByUserId(userId);
    }

    // clear the user's cart and return the empty cart
    @Transactional
    public ShoppingCart clearCart(int userId) {
        // delete all of the user's cart rows
        shoppingCartRepository.deleteByUserId(userId);

        // return the empty cart
        return getByUserId(userId);
    }
}
