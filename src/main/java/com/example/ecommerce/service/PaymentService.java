package com.example.ecommerce.service;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.ecommerce.model.Order;
import com.example.ecommerce.model.Payment;
import com.example.ecommerce.repository.PaymentRepository;

@Service
public class PaymentService {

    @Autowired
    private PaymentRepository paymentRepository;

    @Autowired
    private OrderService orderService;

    public List<Payment> getAllPayments() {
        return paymentRepository.findAll();
    }

    public List<Payment> getPaymentsByUser(String userId) {
        return paymentRepository.findByUserId(userId);
    }

    public Optional<Payment> getPaymentById(String id) {
        return paymentRepository.findById(id);
    }

    public Optional<Payment> getPaymentByOrderId(String orderId) {
        return paymentRepository.findByOrderId(orderId);
    }

    public Payment processPayment(String orderId, String paymentMethod) {
        Optional<Order> optionalOrder = orderService.getOrderById(orderId);
        if (optionalOrder.isEmpty()) {
            throw new RuntimeException("Order not found");
        }

        Order order = optionalOrder.get();

        // Check if payment already exists
        if (paymentRepository.findByOrderId(orderId).isPresent()) {
            throw new RuntimeException("Payment already exists for this order");
        }

        // Create payment
        Payment payment = new Payment(orderId, order.getUserId(), order.getTotalAmount(), paymentMethod);
        Payment savedPayment = paymentRepository.save(payment);

        // Simulate payment processing
        boolean paymentSuccess = processPaymentWithGateway(savedPayment);

        if (paymentSuccess) {
            savedPayment.setStatus("COMPLETED");
            savedPayment.setTransactionId("TXN_" + System.currentTimeMillis());
            order.setPaymentId(savedPayment.getId());
            orderService.updateOrderStatus(orderId, "CONFIRMED");
        } else {
            savedPayment.setStatus("FAILED");
        }

        savedPayment.setUpdatedAt(java.time.LocalDateTime.now());
        return paymentRepository.save(savedPayment);
    }

    private boolean processPaymentWithGateway(Payment payment) {
        // Simulate payment gateway integration
        // In a real application, this would integrate with Stripe, PayPal, etc.
        return Math.random() > 0.1; // 90% success rate for simulation
    }

    public Payment refundPayment(String paymentId) {
        Optional<Payment> optionalPayment = paymentRepository.findById(paymentId);
        if (optionalPayment.isPresent()) {
            Payment payment = optionalPayment.get();
            if ("COMPLETED".equals(payment.getStatus())) {
                payment.setStatus("REFUNDED");
                payment.setUpdatedAt(java.time.LocalDateTime.now());
                return paymentRepository.save(payment);
            } else {
                throw new RuntimeException("Payment cannot be refunded");
            }
        }
        throw new RuntimeException("Payment not found");
    }

    public List<Payment> getPaymentsByStatus(String status) {
        return paymentRepository.findByStatus(status);
    }
}