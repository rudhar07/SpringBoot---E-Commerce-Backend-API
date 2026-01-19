package com.example.ecommerce.service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.ecommerce.model.CartItem;
import com.example.ecommerce.model.Product;
import com.example.ecommerce.repository.CartItemRepository;

@Service
public class CartService {

    @Autowired
    private CartItemRepository cartItemRepository;

    @Autowired
    private ProductService productService;

    public List<CartItem> getCartItems(String userId) {
        return cartItemRepository.findByUserId(userId);
    }

    public CartItem addToCart(String userId, String productId, int quantity) {
        Optional<CartItem> existingItem = cartItemRepository.findByUserIdAndProductId(userId, productId);

        if (existingItem.isPresent()) {
            CartItem cartItem = existingItem.get();
            cartItem.setQuantity(cartItem.getQuantity() + quantity);
            return cartItemRepository.save(cartItem);
        } else {
            Optional<Product> product = productService.getProductById(productId);
            if (product.isPresent() && product.get().isAvailable() && product.get().getStockQuantity() >= quantity) {
                CartItem cartItem = new CartItem(userId, productId, quantity, product.get().getPrice());
                return cartItemRepository.save(cartItem);
            } else {
                throw new RuntimeException("Product not available or insufficient stock");
            }
        }
    }

    public CartItem updateCartItem(String userId, String productId, int quantity) {
        Optional<CartItem> existingItem = cartItemRepository.findByUserIdAndProductId(userId, productId);
        if (existingItem.isPresent()) {
            CartItem cartItem = existingItem.get();
            if (quantity <= 0) {
                cartItemRepository.delete(cartItem);
                return null;
            } else {
                Optional<Product> product = productService.getProductById(productId);
                if (product.isPresent() && product.get().getStockQuantity() >= quantity) {
                    cartItem.setQuantity(quantity);
                    return cartItemRepository.save(cartItem);
                } else {
                    throw new RuntimeException("Insufficient stock");
                }
            }
        }
        throw new RuntimeException("Cart item not found");
    }

    public void removeFromCart(String userId, String productId) {
        cartItemRepository.deleteByUserIdAndProductId(userId, productId);
    }

    public void clearCart(String userId) {
        cartItemRepository.deleteByUserId(userId);
    }

    public BigDecimal getCartTotal(String userId) {
        List<CartItem> cartItems = getCartItems(userId);
        return cartItems.stream()
                .map(CartItem::getTotalPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public int getCartItemCount(String userId) {
        List<CartItem> cartItems = getCartItems(userId);
        return cartItems.stream().mapToInt(CartItem::getQuantity).sum();
    }
}