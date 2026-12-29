package org.yearup.service;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.yearup.models.*;
import org.yearup.repository.OrderLineItemRepository;
import org.yearup.repository.OrderRepository;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;


@Service
public class OrderService
{
    private final OrderRepository orderRepository;
    private final  OrderLineItemRepository orderLineItemRepository;
    private final ShoppingCartService shoppingCartService;
    private final ProfileService profileService;
    private final ProductService productService;

    public OrderService(OrderRepository orderRepository,
                        OrderLineItemRepository orderLineItemRepository,
                        ShoppingCartService shoppingCartService,
                        ProfileService profileService,
                        ProductService productService)
    {
        this.orderRepository = orderRepository;
        this.orderLineItemRepository = orderLineItemRepository;
        this.shoppingCartService = shoppingCartService;
        this.profileService = profileService;
        this.productService = productService;
    }
    // converts the user's cart into an order, updates stock, and clears the cart atomically
    // transactional ensures that if anything fails, everything rolls back cleanly
    @Transactional
    public Order checkout(int userId) {
        ShoppingCart cart = shoppingCartService.getByUserId(userId);
        if (cart.getItems().isEmpty())
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Shopping Cart is empty.");

        Profile profile = profileService.getByUserId(userId);
        if (profile == null)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "User profile not found.");
        // check stock before creating the order so we never oversell limited vinyl pressings
        for (ShoppingCartItem cartItem : cart.getItems().values()) {
            Product product = cartItem.getProduct();
            if (cartItem.getQuantity() > product.getStock()) {
                throw new ResponseStatusException(HttpStatus.CONFLICT,
                        "Not enough stock for " + product.getName() + " (" + product.getStock() + " left).");
            }
        }
        // create and save the order header using the shipping address from the user's profile
        Order order = new Order();
        order.setUserId(userId);
        order.setDate(LocalDateTime.now());
        order.setAddress(profile.getAddress());
        order.setCity(profile.getCity());
        order.setState(profile.getState());
        order.setZip(profile.getZip());
        order.setShippingAmount(BigDecimal.ZERO);

        Order savedOrder = orderRepository.save(order);

        // create one line item per cart item and decrement product stock
        List<OrderLineItem> savedLineItems = new ArrayList<>();
        for (ShoppingCartItem cartItem : cart.getItems().values()) {
            Product product = cartItem.getProduct();
            BigDecimal subTotal = product.getPrice().multiply(BigDecimal.valueOf(cartItem.getQuantity()));
            // save the dollar discount (refer to 3+ vinyl crate deal)
            BigDecimal discount = subTotal.multiply(cartItem.getDiscountPercent())
                    .setScale(2, RoundingMode.HALF_UP);

            OrderLineItem lineItem = new OrderLineItem();
            lineItem.setOrderId(savedOrder.getOrderId());
            lineItem.setProductId(product.getProductId());
            lineItem.setSalesPrice(product.getPrice());
            lineItem.setQuantity(cartItem.getQuantity());
            lineItem.setDiscount(discount);

            savedLineItems.add(orderLineItemRepository.save(lineItem));

            // subtract purchased quantity from stock (uses our fixed phase 2 update method)
            product.setStock(product.getStock() - cartItem.getQuantity());
            productService.update(product.getProductId(), product);
        }
        savedOrder.setLineItems(savedLineItems);

        // clear the user's shopping cart only after the order and line items succeed
        shoppingCartService.clearCart(userId);

        return savedOrder;
    }
    // bonus: returns past orders (with their line items) for the logged-in user
    public List<Order> getOrdersByUserId(int userId)
    {
        List<Order> orders = orderRepository.findByUserId(userId);
        for (Order order : orders)
        {
            order.setLineItems(orderLineItemRepository.findByOrderId(order.getOrderId()));
        }
        return orders;
    }
}
