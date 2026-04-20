package com.pes.toystore.service;

import com.pes.toystore.model.*;
import com.pes.toystore.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class OrderService {

    private final OrderRepository  orderRepository;
    private final CartRepository   cartRepository;
    private final ToyRepository    toyRepository;

    public OrderService(OrderRepository orderRepository,
                        CartRepository cartRepository,
                        ToyRepository toyRepository) {
        this.orderRepository = orderRepository;
        this.cartRepository  = cartRepository;
        this.toyRepository   = toyRepository;
    }

    /**
     * Converts the user's active cart into a persisted Order, then clears the cart.
     * Also decrements toy stock for each item ordered.
     *
     * @param email          logged-in user email
     * @param cart           the user's current cart (items must be loaded)
     * @param discountAmount rupee savings already calculated by CartController
     * @param finalTotal     amount actually charged
     * @param couponCode     null if no coupon was used
     * @param paymentMethod  e.g. "CREDIT_CARD"
     * @return the saved Order
     * @throws RuntimeException if any toy has insufficient stock
     */
    @Transactional
    public Order placeOrder(String email,
                            Cart cart,
                            double discountAmount,
                            double finalTotal,
                            String couponCode,
                            String paymentMethod) {

        // ── Failsafe: verify stock availability before placing the order ─────
        for (CartItem ci : cart.getItems()) {
            Toy toy = ci.getToy();
            if (toy.getStock() < ci.getQuantity()) {
                throw new RuntimeException(
                        "Insufficient stock for \"" + toy.getName() + "\". " +
                        "Available: " + toy.getStock() + ", requested: " + ci.getQuantity());
            }
        }

        Order order = new Order();
        order.setUserEmail(email);
        order.setSubtotal(cart.getTotalAmount());
        order.setDiscountAmount(discountAmount);
        order.setTotalAmount(finalTotal);
        order.setCouponCode(couponCode);
        order.setPaymentMethod(paymentMethod);
        order.setStatus("PLACED");

        // Snapshot every cart item into an OrderItem (denormalised)
        // and decrement toy stock
        for (CartItem ci : cart.getItems()) {
            OrderItem oi = new OrderItem();
            oi.setOrder(order);
            oi.setToyId(ci.getToy().getId());
            oi.setToyName(ci.getToy().getName());
            oi.setUnitPrice(ci.getToy().getPrice());
            oi.setQuantity(ci.getQuantity());
            order.getItems().add(oi);

            // Decrement stock
            Toy toy = ci.getToy();
            toy.setStock(toy.getStock() - ci.getQuantity());
            toyRepository.save(toy);
        }

        Order saved = orderRepository.save(order);

        // Clear the cart
        cart.getItems().clear();
        cart.setTotalAmount(0);
        cartRepository.save(cart);

        return saved;
    }

    public List<Order> getOrdersForUser(String email) {
        return orderRepository.findByUserEmailOrderByPlacedAtDesc(email);
    }

    public Order getOrderById(Long id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Order not found: " + id));
    }
}
