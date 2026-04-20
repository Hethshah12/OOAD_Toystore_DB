package com.pes.toystore.controller;

import com.pes.toystore.model.Cart;
import com.pes.toystore.model.Order;
import com.pes.toystore.service.CartService;
import com.pes.toystore.service.OrderService;
import jakarta.servlet.http.HttpSession;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Set;

@Controller
public class OrderController {

    private static final double DISCOUNT_RATE = 0.30;
    private static final String VALID_CODE    = "Marchmadness";

    /** Allowed payment method values — acts as a server-side whitelist */
    private static final Set<String> ALLOWED_METHODS =
            Set.of("CREDIT_CARD", "DEBIT_CARD", "UPI", "NET_BANKING", "PAYPAL", "COD");

    private final CartService  cartService;
    private final OrderService orderService;

    public OrderController(CartService cartService, OrderService orderService) {
        this.cartService  = cartService;
        this.orderService = orderService;
    }

    /** GET /checkout — show payment page */
    @GetMapping("/checkout")
    public String checkoutPage(Model model, HttpSession session) {
        String email = email();
        Cart   cart  = cartService.getOrCreateCartForUser(email);

        if (cart.getItems().isEmpty()) {
            return "redirect:/cart/view";
        }

        boolean discountApplied = Boolean.TRUE.equals(session.getAttribute("discountApplied"));
        double  savings         = discountApplied ? cart.getTotalAmount() * DISCOUNT_RATE : 0;
        double  finalTotal      = cart.getTotalAmount() - savings;

        model.addAttribute("cart",            cart);
        model.addAttribute("discountApplied", discountApplied);
        model.addAttribute("savings",         savings);
        model.addAttribute("finalTotal",      finalTotal);
        return "checkout/payment";
    }

    /**
     * POST /checkout/pay — process payment and place order.
     *
     * Server-side validation:
     *   1. Payment method must be one of the allowed values.
     *   2. Cart must not be empty (race condition guard).
     *   3. For non-COD methods, the relevant form fields must be present and non-blank.
     */
    @PostMapping("/checkout/pay")
    public String processPayment(@RequestParam String paymentMethod,
                                 @RequestParam(required = false) String cardName,
                                 @RequestParam(required = false) String cardNumber,
                                 @RequestParam(required = false) String cardExpiry,
                                 @RequestParam(required = false) String cardCvv,
                                 @RequestParam(required = false) String debitName,
                                 @RequestParam(required = false) String debitNumber,
                                 @RequestParam(required = false) String debitExpiry,
                                 @RequestParam(required = false) String debitCvv,
                                 @RequestParam(required = false) String upiId,
                                 @RequestParam(required = false) String bankName,
                                 @RequestParam(required = false) String bankUser,
                                 @RequestParam(required = false) String bankPass,
                                 @RequestParam(required = false) String paypalEmail,
                                 @RequestParam(required = false) String paypalPass,
                                 HttpSession session,
                                 RedirectAttributes redirectAttrs) {

        String email = email();
        Cart   cart  = cartService.getOrCreateCartForUser(email);

        // ── Failsafe 1: Empty cart guard ─────────────────────────────────────
        if (cart.getItems().isEmpty()) {
            return "redirect:/cart/view";
        }

        // ── Failsafe 2: Valid payment method ─────────────────────────────────
        if (paymentMethod == null || !ALLOWED_METHODS.contains(paymentMethod.trim())) {
            redirectAttrs.addFlashAttribute("paymentError",
                    "Invalid payment method selected. Please try again.");
            return "redirect:/checkout";
        }

        // ── Failsafe 3: Payment-method-specific field validation ─────────────
        String validationError = validatePaymentFields(paymentMethod,
                cardName, cardNumber, cardExpiry, cardCvv,
                debitName, debitNumber, debitExpiry, debitCvv,
                upiId, bankName, bankUser, bankPass,
                paypalEmail, paypalPass);

        if (validationError != null) {
            redirectAttrs.addFlashAttribute("paymentError", validationError);
            return "redirect:/checkout";
        }

        // ── All validations passed — place the order ─────────────────────────
        boolean discountApplied = Boolean.TRUE.equals(session.getAttribute("discountApplied"));
        double  savings         = discountApplied ? cart.getTotalAmount() * DISCOUNT_RATE : 0;
        double  finalTotal      = cart.getTotalAmount() - savings;
        String  coupon          = discountApplied ? VALID_CODE : null;

        Order order = orderService.placeOrder(email, cart, savings, finalTotal, coupon, paymentMethod);

        // Clear discount from session now that order is placed
        session.removeAttribute("discountApplied");
        session.removeAttribute("discountMsg");

        return "redirect:/order/confirmation/" + order.getId();
    }

    /** GET /order/confirmation/{id} — order placed success page (with ownership check) */
    @GetMapping("/order/confirmation/{id}")
    public String confirmationPage(@PathVariable Long id, Model model) {
        Order order = orderService.getOrderById(id);

        // Failsafe: only the order owner can view their confirmation
        if (!order.getUserEmail().equals(email())) {
            return "redirect:/orders";
        }

        model.addAttribute("order", order);
        return "checkout/confirmation";
    }

    // ── Server-side payment field validation ─────────────────────────────────

    private String validatePaymentFields(String method,
                                         String cardName, String cardNumber, String cardExpiry, String cardCvv,
                                         String debitName, String debitNumber, String debitExpiry, String debitCvv,
                                         String upiId,
                                         String bankName, String bankUser, String bankPass,
                                         String paypalEmail, String paypalPass) {
        return switch (method) {
            case "CREDIT_CARD" -> {
                if (isBlank(cardName))   yield "Cardholder name is required for credit card payment.";
                if (isBlank(cardNumber)) yield "Card number is required.";
                String digits = cardNumber.replaceAll("\\D", "");
                if (digits.length() < 13 || digits.length() > 16)
                    yield "Card number must be 13-16 digits.";
                if (isBlank(cardExpiry)) yield "Expiry date is required.";
                if (isBlank(cardCvv) || cardCvv.replaceAll("\\D", "").length() < 3)
                    yield "A valid CVV (3-4 digits) is required.";
                yield null; // all good
            }
            case "DEBIT_CARD" -> {
                if (isBlank(debitName))   yield "Cardholder name is required for debit card payment.";
                if (isBlank(debitNumber)) yield "Card number is required.";
                String digits = debitNumber.replaceAll("\\D", "");
                if (digits.length() < 13 || digits.length() > 16)
                    yield "Card number must be 13-16 digits.";
                if (isBlank(debitExpiry)) yield "Expiry date is required.";
                if (isBlank(debitCvv) || debitCvv.replaceAll("\\D", "").length() < 3)
                    yield "A valid CVV (3-4 digits) is required.";
                yield null;
            }
            case "UPI" -> {
                if (isBlank(upiId))        yield "UPI ID is required.";
                if (!upiId.contains("@"))  yield "Please enter a valid UPI ID (e.g., name@upi).";
                yield null;
            }
            case "NET_BANKING" -> {
                if (isBlank(bankName)) yield "Please select a bank.";
                if (isBlank(bankUser)) yield "Net banking username is required.";
                if (isBlank(bankPass)) yield "Net banking password is required.";
                yield null;
            }
            case "PAYPAL" -> {
                if (isBlank(paypalEmail)) yield "PayPal email is required.";
                if (!paypalEmail.contains("@")) yield "Please enter a valid PayPal email.";
                if (isBlank(paypalPass))  yield "PayPal password is required.";
                yield null;
            }
            case "COD" -> null; // No fields needed for Cash on Delivery
            default -> "Unsupported payment method.";
        };
    }

    private boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }

    private String email() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return auth.getName();
    }
}
