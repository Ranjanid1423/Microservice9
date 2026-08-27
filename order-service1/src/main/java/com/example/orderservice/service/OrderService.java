package com.example.orderservice.service;

import org.springframework.stereotype.Service;

import com.example.orderservice.dto.UserResponse;
import com.example.orderservice.model.Order;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;

@Service
public class OrderService {

    private final PaymentClient paymentClient;

    public OrderService(PaymentClient paymentClient) {
        this.paymentClient = paymentClient;
    }

    // =========================================================
    // GET ORDER
    // =========================================================

    public Order getOrderById(Long orderId) {

        if (orderId == null) {
            return null;
        }

        if (orderId.equals(101L)) {

            Order order = new Order();

            order.setOrderId(101L);
            order.setUserId(1L);

            return order;
        }

        return null;
    }

    // =========================================================
    // GET USER
    // =========================================================

    public UserResponse getUserFromUserService(Long userId) {

        if (userId != null && userId.equals(1L)) {

            return new UserResponse(
                    1L,
                    "John",
                    "john@example.com"
            );
        }

        return null;
    }

    // =========================================================
    // NORMAL PAYMENT + CIRCUIT BREAKER
    // =========================================================

    @CircuitBreaker(
            name = "paymentService",
            fallbackMethod = "paymentFallback"
    )
    public String getPayment(Long paymentId) {

        return paymentClient.getPayment(paymentId);
    }

    // =========================================================
    // SLOW PAYMENT
    // =========================================================

    public String getSlowPayment(int seconds) {

        return paymentClient.getSlowPayment(seconds);
    }

    // =========================================================
    // RETRY PAYMENT
    // =========================================================

    public String retryPayment() {

        return paymentClient.retryPayment();
    }

    // =========================================================
    // FAIL PAYMENT
    // =========================================================

    public String failPayment() {

        return paymentClient.failPayment();
    }

    // =========================================================
    // PAYMENT HEALTH
    // =========================================================

    public String paymentHealth() {

        return paymentClient.healthCheck();
    }

    // =========================================================
    // CIRCUIT BREAKER FALLBACK
    // =========================================================

    public String paymentFallback(
            Long paymentId,
            Exception exception) {

        System.out.println(
                "Payment Service fallback executed. "
                + "Payment ID: "
                + paymentId
                + ", Error: "
                + exception.getClass().getSimpleName()
        );

        return "Payment Service is currently unavailable. "
                + "Please try again later.";
    }
}