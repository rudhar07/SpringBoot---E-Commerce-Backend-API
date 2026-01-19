package com.example.ecommerce.service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.ecommerce.model.CartItem;
import com.example.ecommerce.model.Order;
import com.example.ecommerce.model.OrderItem;
import com.example.ecommerce.model.Product;
import com.example.ecommerce.repository.OrderRepository;

@Service
public class OrderService {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private CartService cartService;

    @Autowired
    private ProductService productService;

    @Autowired
    private PaymentService paymentService;

    public List<Order> getAllOrders() {
        return orderRepository.findAll();
    }

    public List<Order> getOrdersByUser(String userId) {
        return orderRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }

    public Optional<Order> getOrderById(String id) {
        return orderRepository.findById(id);
    }

    public Order createOrder(String userId, String shippingAddress) {
        List<CartItem> cartItems = cartService.getCartItems(userId);
        if (cartItems.isEmpty()) {
            throw new RuntimeException("Cart is empty");
        }

        // Convert cart items to order items
        List<OrderItem> orderItems = cartItems.stream()
                .map(cartItem -> {
                    Optional<Product> product = productService.getProductById(cartItem.getProductId());
                    if (product.isEmpty()) {
                        throw new RuntimeException("Product not found: " + cartItem.getProductId());
                    }
                    return new OrderItem(
                            cartItem.getProductId(),
                            product.get().getName(),
                            cartItem.getQuantity(),
                            cartItem.getPrice()
                    );
                })
                .collect(Collectors.toList());

        // Calculate total
        BigDecimal totalAmount = cartItems.stream()
                .map(CartItem::getTotalPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // Check stock availability
        for (CartItem cartItem : cartItems) {
            if (!productService.isProductAvailable(cartItem.getProductId(), cartItem.getQuantity())) {
                throw new RuntimeException("Insufficient stock for product: " + cartItem.getProductId());
            }
        }

        // Create order
        Order order = new Order(userId, orderItems, totalAmount, shippingAddress);
        Order savedOrder = orderRepository.save(order);

        // Reduce stock
        for (CartItem cartItem : cartItems) {
            productService.reduceStock(cartItem.getProductId(), cartItem.getQuantity());
        }

        // Clear cart
        cartService.clearCart(userId);

        return savedOrder;
    }

    public Order updateOrderStatus(String orderId, String status) {
        Optional<Order> optionalOrder = orderRepository.findById(orderId);
        if (optionalOrder.isPresent()) {
            Order order = optionalOrder.get();
            order.setStatus(status);
            order.setUpdatedAt(java.time.LocalDateTime.now());
            return orderRepository.save(order);
        }
        throw new RuntimeException("Order not found");
    }

    public void cancelOrder(String orderId) {
        Optional<Order> optionalOrder = orderRepository.findById(orderId);
        if (optionalOrder.isPresent()) {
            Order order = optionalOrder.get();
            if ("PENDING".equals(order.getStatus()) || "CONFIRMED".equals(order.getStatus())) {
                // Restore stock
                for (OrderItem item : order.getItems()) {
                    Optional<Product> product = productService.getProductById(item.getProductId());
                    if (product.isPresent()) {
                        Product p = product.get();
                        p.setStockQuantity(p.getStockQuantity() + item.getQuantity());
                        productService.updateProduct(p.getId(), p);
                    }
                }
                updateOrderStatus(orderId, "CANCELLED");
            } else {
                throw new RuntimeException("Order cannot be cancelled");
            }
        } else {
            throw new RuntimeException("Order not found");
        }
    }

    public List<Order> getOrdersByStatus(String status) {
        return orderRepository.findByStatus(status);
    }
}