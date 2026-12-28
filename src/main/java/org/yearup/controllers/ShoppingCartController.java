package org.yearup.controllers;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.yearup.models.ShoppingCart;
import org.yearup.models.ShoppingCartItem;
import org.yearup.models.User;
import org.yearup.service.ShoppingCartService;
import org.yearup.service.UserService;

import java.awt.print.PrinterIOException;
import java.security.Principal;

// convert this class to a REST controller
@RestController
@RequestMapping("/cart")
@CrossOrigin
// only logged in users should have access to these actions
@PreAuthorize("isAuthenticated()")
public class ShoppingCartController
{
    // a shopping cart controller depends on the service layer
    private final ShoppingCartService shoppingCartService;
    private final UserService userService;

    public ShoppingCartController(ShoppingCartService shoppingCartService, UserService userService)
    {
        this.shoppingCartService = shoppingCartService;
        this.userService = userService;
    }

    // GET /cart, returns the logged-in user's shopping cart
    @GetMapping
    public ShoppingCart getCart(Principal principal)
    {
        int userId = getCurrentUserId(principal);
        return shoppingCartService.getByUserId(userId);
    }
    // POST cart/products/{productId} add 1 of the product (or increases quantity by 1
    @PostMapping("/products/{productId}")
    public ResponseEntity<ShoppingCart> addProduct(@PathVariable int productId, Principal principal)
    {
        int userId = getCurrentUserId(principal);
        ShoppingCart cart = shoppingCartService.addProduct(userId, productId);

        // if the product doesn't exist in the database, return 404
        if (cart == null)
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found.");

        return ResponseEntity.status(HttpStatus.CREATED).body(cart);
    }

    // add a PUT method to update an existing product in the cart
    @PutMapping("/products/{productId}")
    public ShoppingCart updateProduct(@PathVariable int productId,
                                      @RequestBody ShoppingCartItem item,
                                      Principal principal)
    {
        int userId = getCurrentUserId(principal);
        ShoppingCart cart = shoppingCartService.updateProduct(userId, productId, item.getQuantity());

        // only items already in the cart can be updated
        if (cart == null)
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Product is not in your cart.");

        return cart;
    }

    // add a DELETE method to clear all products from the current users cart
    @DeleteMapping
 public ShoppingCart clearCart(Principal principal)
    {
        int userId = getCurrentUserId(principal);
        shoppingCartService.clearCart(userId);
        return shoppingCartService.getByUserId(userId);
    }
    // helper to look up the logged-in user's database ID from the jwt principal
    private int getCurrentUserId(Principal principal)
    {
        User user = userService.getByUserName(principal.getName());
        return user.getId();
    }

}
