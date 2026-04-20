package com.pes.toystore.controller;

import com.pes.toystore.model.Order;
import com.pes.toystore.model.Toy;
import com.pes.toystore.model.User;
import com.pes.toystore.service.CartService;
import com.pes.toystore.service.OrderService;
import com.pes.toystore.service.ToyService;
import com.pes.toystore.service.UserService;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * DashboardController – routes authenticated users to their role-specific views.
 */
@Controller
public class DashboardController {

    private final UserService  userService;
    private final ToyService   toyService;
    private final OrderService orderService;
    private final CartService  cartService;

    public DashboardController(UserService userService, ToyService toyService,
                               OrderService orderService, CartService cartService) {
        this.userService  = userService;
        this.toyService   = toyService;
        this.orderService = orderService;
        this.cartService  = cartService;
    }



    @GetMapping("/")
    public String rootRedirect() {
        return "redirect:/dashboard";
    }



    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String email = auth.getName();

        User user = userService.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Authenticated user not found"));

        model.addAttribute("user", user);

        return switch (user.getRole()) {
            case ADMIN -> "dashboard/admin";
            case MANAGER -> "dashboard/manager";
            case CUSTOMER -> {
                model.addAttribute("toys", toyService.findAll());
                model.addAttribute("deals", toyService.findDealsOfTheDay());
                yield "home/index";
            }
        };
    }



    @GetMapping("/search")
    public String searchToys(
            @RequestParam("query") String query,
            @RequestParam(value = "sort", required = false) String sort,
            Model model) {

        List<Toy> results = toyService.searchByName(query, sort);

        model.addAttribute("results", results);
        model.addAttribute("query", query);
        model.addAttribute("sort", sort);

        return "home/search";
    }



    @GetMapping("/product/{id}")
    public String productDetail(@PathVariable Long id, Model model) {
        Toy toy = toyService.findById(id)
                .orElseThrow(() -> new RuntimeException("Toy not found with id: " + id));

        model.addAttribute("toy", toy);

        // Suggest related toys (same top-rated toys, excluding current)
        List<Toy> related = toyService.findDealsOfTheDay()
                .stream()
                .filter(t -> !t.getId().equals(id))
                .limit(4)
                .toList();
        model.addAttribute("relatedToys", related);

        return "home/product";
    }

    // ── Profile Page ─────────────────────────────────────────────────────────

    @GetMapping("/profile")
    public String profilePage(Model model) {
        String email = currentEmail();
        User user = userService.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Gather stats for the profile page
        var cart   = cartService.getOrCreateCartForUser(email);
        var orders = orderService.getOrdersForUser(email);
        long delivered = orders.stream().filter(o -> "DELIVERED".equals(o.getStatus())).count();
        double totalSpent = orders.stream()
                .filter(o -> !"CANCELLED".equals(o.getStatus()))
                .mapToDouble(Order::getTotalAmount)
                .sum();

        model.addAttribute("user", user);
        model.addAttribute("cartItemCount", cart.getItems().size());
        model.addAttribute("totalOrders", orders.size());
        model.addAttribute("deliveredOrders", delivered);
        model.addAttribute("totalSpent", totalSpent);

        return "profile/view";
    }

    // ── My Orders Page ───────────────────────────────────────────────────────

    @GetMapping("/orders")
    public String ordersPage(Model model) {
        String email = currentEmail();
        User user = userService.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        List<Order> orders = orderService.getOrdersForUser(email);

        model.addAttribute("user", user);
        model.addAttribute("orders", orders);

        return "orders/list";
    }

    // ── Helper ───────────────────────────────────────────────────────────────

    private String currentEmail() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return auth.getName();
    }
}
