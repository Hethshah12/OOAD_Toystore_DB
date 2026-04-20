package com.pes.toystore.service;

import com.pes.toystore.model.*;
import com.pes.toystore.repository.*;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Optional;

@Service
public class CartService {

    private final CartRepository cartRepository;
    private final ToyRepository toyRepository;

    public CartService(CartRepository cartRepository, ToyRepository toyRepository) {
        this.cartRepository = cartRepository;
        this.toyRepository = toyRepository;
    }

    /**
     * Get or create a cart for the given user email.
     * This replaces the old cartId-based approach entirely.
     */
    public Cart getOrCreateCartForUser(String email) {
        return cartRepository.findByUserEmail(email)
                .orElseGet(() -> {
                    Cart newCart = new Cart();
                    newCart.setUserEmail(email);
                    newCart.setItems(new ArrayList<>());
                    return cartRepository.save(newCart);
                });
    }

    /**
     * Add a toy to the user's cart (or increment qty if already present).
     */
    public Cart addToCart(String email, Long toyId, int quantity) {
        Cart cart = getOrCreateCartForUser(email);

        Toy toy = toyRepository.findById(toyId)
                .orElseThrow(() -> new RuntimeException("Toy not found: " + toyId));

        if (cart.getItems() == null) {
            cart.setItems(new ArrayList<>());
        }

        Optional<CartItem> existingItem = cart.getItems()
                .stream()
                .filter(i -> i.getToy().getId().equals(toyId))
                .findFirst();

        if (existingItem.isPresent()) {
            CartItem item = existingItem.get();
            int newQty = item.getQuantity() + quantity;
            // Cap at available stock
            item.setQuantity(Math.min(newQty, toy.getStock()));
        } else {
            CartItem item = new CartItem();
            item.setToy(toy);
            item.setQuantity(Math.min(quantity, toy.getStock()));
            item.setCart(cart);
            cart.getItems().add(item);
        }

        updateTotal(cart);
        return cartRepository.save(cart);
    }

    /**
     * Remove a specific toy from the user's cart.
     */
    public Cart removeFromCart(String email, Long toyId) {
        Cart cart = getOrCreateCartForUser(email);
        cart.getItems().removeIf(item -> item.getToy().getId().equals(toyId));
        updateTotal(cart);
        return cartRepository.save(cart);
    }

    /**
     * Update the quantity of a specific item. If qty <= 0, remove it.
     */
    public Cart updateQuantity(String email, Long toyId, int quantity) {
        Cart cart = getOrCreateCartForUser(email);
        if (quantity <= 0) {
            return removeFromCart(email, toyId);
        }
        cart.getItems().stream()
                .filter(i -> i.getToy().getId().equals(toyId))
                .findFirst()
                .ifPresent(item -> {
                    Toy toy = item.getToy();
                    item.setQuantity(Math.min(quantity, toy.getStock()));
                });
        updateTotal(cart);
        return cartRepository.save(cart);
    }

    private void updateTotal(Cart cart) {
        double total = cart.getItems()
                .stream()
                .mapToDouble(CartItem::getSubtotal)
                .sum();
        cart.setTotalAmount(total);
    }
}
