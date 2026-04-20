package com.pes.toystore.config;

import com.pes.toystore.model.*;
import com.pes.toystore.repository.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Seeds the database with sample data on application startup.
 * Only runs if the toys table is empty (prevents duplicate inserts on restarts).
 */
@Component
public class DataSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    private final ToyRepository   toyRepository;
    private final UserRepository  userRepository;
    private final CartRepository  cartRepository;
    private final OrderRepository orderRepository;
    private final PasswordEncoder passwordEncoder;

    public DataSeeder(ToyRepository toyRepository,
                      UserRepository userRepository,
                      CartRepository cartRepository,
                      OrderRepository orderRepository,
                      PasswordEncoder passwordEncoder) {
        this.toyRepository   = toyRepository;
        this.userRepository  = userRepository;
        this.cartRepository  = cartRepository;
        this.orderRepository = orderRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (toyRepository.count() > 0) {
            log.info("Database already seeded — skipping.");
            return;
        }

        log.info("Seeding database with sample data...");

        // ── 1. User ──────────────────────────────────────────────────────────
        User user = new User();
        user.setFullName("hethshah");
        user.setEmail("hethshah12@gmail.com");
        user.setPassword(passwordEncoder.encode("hethshah12"));
        user.setRole(Role.CUSTOMER);
        user.setEmailVerified(true);
        user.setEnabled(true);
        user = userRepository.save(user);

        // ── 2. Toys (15) ────────────────────────────────────────────────────
        Toy t1  = saveToy("LEGO City Police Station",        59.99, 4.7, 25, "Build your own police station with 3 minifigures and a police car.");
        Toy t2  = saveToy("Hot Wheels 20-Car Pack",          21.99, 4.5, 40, "Collection of 20 die-cast vehicles in 1:64 scale.");
        Toy t3  = saveToy("Barbie Dreamhouse",              199.99, 4.8, 10, "3-story dollhouse with 10 rooms, pool, slide, and 75+ accessories.");
        Toy t4  = saveToy("Nerf Elite 2.0 Blaster",          29.99, 4.3, 30, "Motorized blaster with 24-dart drum for rapid fire action.");
        Toy t5  = saveToy("Play-Doh Mega Pack (36 cans)",    19.99, 4.6, 50, "Non-toxic modeling compound in 36 vibrant colors.");
        Toy t6  = saveToy("Rubiks Cube 3x3",                  9.99, 4.4, 60, "Classic 3x3 speed cube with smooth rotation mechanism.");
        Toy t7  = saveToy("Marvel Spider-Man Action Figure",  14.99, 4.5, 35, "6-inch poseable figure with web accessories.");
        Toy t8  = saveToy("Monopoly Classic Board Game",      24.99, 4.2, 20, "The classic property trading board game for 2-8 players.");
        Toy t9  = saveToy("RC Monster Truck",                 44.99, 4.1, 15, "2.4GHz remote control truck with all-terrain tires.");
        Toy t10 = saveToy("UNO Card Game",                    7.99, 4.7, 70, "Classic card game with 112 cards. Fun for family game night.");
        Toy t11 = saveToy("Teddy Bear Plush (18 inch)",      16.99, 4.9, 45, "Super soft stuffed teddy bear, perfect for cuddling.");
        Toy t12 = saveToy("Wooden Train Set (60 pieces)",    39.99, 4.6, 20, "Compatible with all major brands. Includes tracks, trains, and trees.");
        Toy t13 = saveToy("Minecraft LEGO The Creeper Mine", 84.99, 4.8, 18, "Build the Creeper Mine with Steve, a creeper, and TNT launcher.");
        Toy t14 = saveToy("Baby Shark Singing Plush",        12.99, 4.0, 55, "Press the belly to hear the Baby Shark song. Soft and cuddly.");
        Toy t15 = saveToy("Chemistry Lab Science Kit",       34.99, 4.3, 22, "Perform 150+ experiments. Includes goggles and instruction book.");

        // ── 3. Cart (3 items for the user) ──────────────────────────────────
        Cart cart = new Cart();
        cart.setUserEmail("hethshah12@gmail.com");

        CartItem ci1 = new CartItem(); ci1.setToy(t1);  ci1.setQuantity(1); ci1.setCart(cart);
        CartItem ci2 = new CartItem(); ci2.setToy(t10); ci2.setQuantity(2); ci2.setCart(cart);
        CartItem ci3 = new CartItem(); ci3.setToy(t6);  ci3.setQuantity(1); ci3.setCart(cart);
        cart.setItems(List.of(ci1, ci2, ci3));

        // totalAmount = 59.99 + (7.99*2) + 9.99 = 85.96
        cart.setTotalAmount(59.99 + 15.98 + 9.99);
        cartRepository.save(cart);

        // ── 4. Orders (15 past orders) ──────────────────────────────────────
        String email = "hethshah12@gmail.com";

        placeSeededOrder(email, 59.99,   0.00,  59.99, "CREDIT_CARD", null,           "2026-03-01T10:15", "DELIVERED",   List.of(oi(t1, 1)));
        placeSeededOrder(email, 21.99,   0.00,  21.99, "UPI",         null,           "2026-03-05T14:30", "DELIVERED",   List.of(oi(t2, 1)));
        placeSeededOrder(email, 199.99, 60.00, 139.99, "CREDIT_CARD", "Marchmadness", "2026-03-10T09:00", "DELIVERED",   List.of(oi(t3, 1)));
        placeSeededOrder(email, 44.98,   0.00,  44.98, "DEBIT_CARD",  null,           "2026-03-12T16:45", "DELIVERED",   List.of(oi(t4, 1), oi(t7, 1)));
        placeSeededOrder(email, 29.99,   9.00,  20.99, "PAYPAL",      "Marchmadness", "2026-03-15T11:20", "SHIPPED",     List.of(oi(t4, 1)));
        placeSeededOrder(email, 39.99,   0.00,  39.99, "NET_BANKING", null,           "2026-03-18T08:30", "SHIPPED",     List.of(oi(t12, 1)));
        placeSeededOrder(email, 16.99,   0.00,  16.99, "UPI",         null,           "2026-03-20T19:00", "PROCESSING",  List.of(oi(t11, 1)));
        placeSeededOrder(email, 84.99,  25.50,  59.49, "CREDIT_CARD", "Marchmadness", "2026-03-22T13:10", "PROCESSING",  List.of(oi(t13, 1)));
        placeSeededOrder(email, 24.99,   0.00,  24.99, "DEBIT_CARD",  null,           "2026-03-25T10:00", "PLACED",      List.of(oi(t8, 1)));
        placeSeededOrder(email, 34.99,   0.00,  34.99, "UPI",         null,           "2026-03-28T15:30", "PLACED",      List.of(oi(t15, 1)));
        placeSeededOrder(email, 12.99,   0.00,  12.99, "PAYPAL",      null,           "2026-04-01T09:45", "PLACED",      List.of(oi(t14, 1)));
        placeSeededOrder(email, 54.98,   0.00,  54.98, "CREDIT_CARD", null,           "2026-04-03T12:00", "CANCELLED",   List.of(oi(t9, 1), oi(t6, 1)));
        placeSeededOrder(email, 74.98,  22.49,  52.49, "NET_BANKING", "Marchmadness", "2026-04-05T17:20", "DELIVERED",   List.of(oi(t12, 1), oi(t15, 1)));
        placeSeededOrder(email, 27.98,   0.00,  27.98, "UPI",         null,           "2026-04-08T11:15", "SHIPPED",     List.of(oi(t7, 1), oi(t14, 1)));
        placeSeededOrder(email, 54.98,   0.00,  54.98, "DEBIT_CARD",  null,           "2026-04-10T14:00", "PLACED",      List.of(oi(t9, 1), oi(t6, 1)));

        log.info("Database seeding complete: 1 user, 15 toys, 1 cart, 15 orders.");
    }

    // ── Helper: create & save a Toy ──────────────────────────────────────────

    private Toy saveToy(String name, double price, double rating, int stock, String desc) {
        Toy t = new Toy();
        t.setName(name);
        t.setPrice(price);
        t.setRating(rating);
        t.setStock(stock);
        t.setDescription(desc);
        t.setImageUrl("/images/" + name.toLowerCase().replaceAll("[^a-z0-9]", "_") + ".jpg");
        return toyRepository.save(t);
    }

    // ── Helper: build an OrderItem snapshot ──────────────────────────────────

    private OrderItem oi(Toy toy, int qty) {
        OrderItem item = new OrderItem();
        item.setToyId(toy.getId());
        item.setToyName(toy.getName());
        item.setUnitPrice(toy.getPrice());
        item.setQuantity(qty);
        return item;
    }

    // ── Helper: create a seeded historical order ─────────────────────────────

    private void placeSeededOrder(String email, double subtotal, double discount,
                                  double total, String paymentMethod, String coupon,
                                  String placedAt, String status, List<OrderItem> items) {
        Order order = new Order();
        order.setUserEmail(email);
        order.setSubtotal(subtotal);
        order.setDiscountAmount(discount);
        order.setTotalAmount(total);
        order.setPaymentMethod(paymentMethod);
        order.setCouponCode(coupon);
        order.setPlacedAt(LocalDateTime.parse(placedAt));
        order.setStatus(status);

        for (OrderItem item : items) {
            item.setOrder(order);
            order.getItems().add(item);
        }

        orderRepository.save(order);
    }
}
