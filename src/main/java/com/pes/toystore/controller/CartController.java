package com.pes.toystore.controller;

import com.pes.toystore.model.Cart;
import com.pes.toystore.service.CartService;
import jakarta.servlet.http.HttpSession;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/cart")
public class CartController {

    private final CartService cartService;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    private static final String VALID_CODE      = "Marchmadness";
    private static final double DISCOUNT_RATE   = 0.30;

    /** GET /cart — view the current user's cart */
    @GetMapping({"", "/", "/view"})
    public String viewCart(Model model, HttpSession session) {
        String email = getCurrentUserEmail();
        Cart cart = cartService.getOrCreateCartForUser(email);

        boolean discountApplied = Boolean.TRUE.equals(session.getAttribute("discountApplied"));
        String discountMsg      = (String)  session.getAttribute("discountMsg");
        double finalTotal       = cart.getTotalAmount();
        double savings          = 0;

        if (discountApplied) {
            savings    = cart.getTotalAmount() * DISCOUNT_RATE;
            finalTotal = cart.getTotalAmount() - savings;
        }

        model.addAttribute("cart",            cart);
        model.addAttribute("discountApplied", discountApplied);
        model.addAttribute("discountMsg",     discountMsg);
        model.addAttribute("savings",         savings);
        model.addAttribute("finalTotal",      finalTotal);
        return "cart/view";
    }

    /** POST /cart/discount — validate and apply a discount code */
    @PostMapping("/discount")
    public String applyDiscount(@RequestParam String couponCode, HttpSession session) {
        if (VALID_CODE.equals(couponCode.trim())) {
            session.setAttribute("discountApplied", true);
            session.setAttribute("discountMsg", "✅ Code applied! You saved 30%.");
        } else {
            session.setAttribute("discountApplied", false);
            session.setAttribute("discountMsg", "❌ Invalid code. Try again.");
        }
        return "redirect:/cart/view";
    }

    /** POST /cart/remove-discount — let user remove the applied code */
    @PostMapping("/remove-discount")
    public String removeDiscount(HttpSession session) {
        session.removeAttribute("discountApplied");
        session.removeAttribute("discountMsg");
        return "redirect:/cart/view";
    }

    /** POST /cart/add — add a toy to the current user's cart */
    @PostMapping("/add")
    public String addToCart(@RequestParam Long toyId,
                            @RequestParam(defaultValue = "1") int quantity) {
        String email = getCurrentUserEmail();
        cartService.addToCart(email, toyId, quantity);
        return "redirect:/cart/view";
    }

    /** POST /cart/remove — remove a toy from the current user's cart */
    @PostMapping("/remove")
    public String removeFromCart(@RequestParam Long toyId) {
        String email = getCurrentUserEmail();
        cartService.removeFromCart(email, toyId);
        return "redirect:/cart/view";
    }

    /** POST /cart/update — change qty of an item (qty=0 removes it) */
    @PostMapping("/update")
    public String updateQuantity(@RequestParam Long toyId,
                                 @RequestParam int quantity) {
        String email = getCurrentUserEmail();
        cartService.updateQuantity(email, toyId, quantity);
        return "redirect:/cart/view";
    }

    private String getCurrentUserEmail() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return auth.getName();
    }
}
