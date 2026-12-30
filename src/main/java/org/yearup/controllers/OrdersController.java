package org.yearup.controllers;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.yearup.models.Order;
import org.yearup.models.User;
import org.yearup.service.OrderService;
import org.yearup.service.UserService;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/orders")
@CrossOrigin
// only logged-in users can place or view orders
@PreAuthorize("isAuthenticated()")
public class OrdersController
{
    private final OrderService orderService;
    private final UserService userService;

    public OrdersController(OrderService orderService, UserService userService)
    {
        this.orderService = orderService;
        this.userService = userService;
    }

    // POST /orders, converts the current user's cart into an order (no request body needed)
    @PostMapping
    public Order checkout(Principal principal)
    {
        int userId = getCurrentUserId(principal);
        return orderService.checkout(userId);
    }
    // GET /orders, BONUS endpoint so the logged-in user can view their order history
    @GetMapping
    public List<Order> getMyOrders(Principal principal)
    {
        int userId = getCurrentUserId(principal);
        return orderService.getOrdersByUserId(userId);
    }
    // helper to look up the logged-in user's database ID from the JWT principal
    private int getCurrentUserId(Principal principal)
    {
        User user = userService.getByUserName(principal.getName());
        return user.getId();
    }
}
