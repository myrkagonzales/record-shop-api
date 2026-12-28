package org.yearup.service;

import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;
import org.yearup.models.CartItem;
import org.yearup.models.Product;
import org.yearup.models.ShoppingCart;
import org.yearup.models.ShoppingCartItem;
import org.yearup.repository.ShoppingCartRepository;

import java.math.BigDecimal;
import java.util.List;

@Service
public class ShoppingCartService
{
    // a shopping cart is built from cart rows plus a product lookup for each row
    // category 1 in record shop is vinyl records
    private static final int VINYL_CATEGORY_ID = 1;
    //otro rollo crate deal 3+ vinyl records unlocks 10% off each vinyl
    private static final int CRATE_DEAL_MIN_VINYL = 3;
    // shopping cart item multiplies subtotal by discount percent so 10% = 0.10
    private static final BigDecimal CRATE_DEAL_DISCOUNT = new BigDecimal("0.10");

    private final ShoppingCartRepository shoppingCartRepository;
    private final ProductService productService;

    public ShoppingCartService(ShoppingCartRepository shoppingCartRepository, ProductService productService)
    {
        this.shoppingCartRepository = shoppingCartRepository;
        this.productService = productService;
    }
    // loads all saved cart rows for a user and builds the full shopping cart response
    public ShoppingCart getByUserId(int userId)
    {
        List<CartItem> rows = shoppingCartRepository.findByUserId(userId);
        ShoppingCart cart = new ShoppingCart();

        // load the user's cart rows, look up each product, and build the ShoppingCart
       int vinylCount = 0;
       for (CartItem row : rows)
       {
           Product product = productService.getById(row.getProductId());
           //skip any row whose product was deleted from the catalog
           if (product == null)
               continue;
           ShoppingCartItem item = new ShoppingCartItem();
           item.setProduct(product);
           item.setQuantity(row.getQuantity());
           cart.add(item);

           if (product.getCategoryId() == VINYL_CATEGORY_ID)
               vinylCount += row.getQuantity();
       }
       // apply the 10% crate deal discount to every vinyl if the user has 3+
        if (vinylCount >= CRATE_DEAL_MIN_VINYL)
        {
            for (ShoppingCartItem item : cart.getItems().values())
            {
                if (item.getProduct().getCategoryId() == VINYL_CATEGORY_ID)
                    item.setDiscountPercent(CRATE_DEAL_DISCOUNT);
            }
        }
        return cart;
    }
    // adds a product to the user's cart with quantity 1 or increments it if already there
    public ShoppingCart addProduct(int userId, int productId)
    {
        // return null for an invalid productId so the controller can send 404
        if (productService.getById(productId) == null)
            return null;
        CartItem existing = shoppingCartRepository.findByUserIdAndProductId(userId, productId);
        if (existing == null)
        {
            // not in cart yet insert a new row starting at quantity 1
            CartItem item = new CartItem();
            item.setUserId(userId);
            item.setProductId(productId);
            item.setQuantity(1);
            shoppingCartRepository.save(item);
        }
        else
        {
            // already in cart, bump the quantity by 1
            existing.setQuantity(existing.getQuantity() + 1);
            shoppingCartRepository.save(existing);
        }
        return getByUserId(userId);
    }
    // sets a new quantity for a product that is already in the user's cart
    public ShoppingCart updateProduct(int userId, int productId, int quantity) {
        // only update items the user already added; return null so the controller sends 404
        CartItem existing = shoppingCartRepository.findByUserIdAndProductId(userId, productId);
        if (existing == null)
            return null;
        if (quantity <= 0) {
            // remove the row instead of saving a 0 or negative quantity
            shoppingCartRepository.delete(existing);
        } else {
            existing.setQuantity(quantity);
            shoppingCartRepository.save(existing);
        }
        return getByUserId(userId);
    }
        // delete every item in the user's cart ( transactional is required for Spring Data deletes)
        @Transactional
        public void clearCart(int userId)
        {
            shoppingCartRepository.deleteByUserId(userId);
        }
    }


