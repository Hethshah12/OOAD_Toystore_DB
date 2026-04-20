package com.pes.toystore.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "orders")
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_email", nullable = false)
    private String userEmail;

    /** Raw cart total before discount */
    @Column(name = "subtotal", nullable = false)
    private double subtotal;

    /** Amount actually saved (0 if no coupon) */
    @Column(name = "discount_amount", nullable = false)
    private double discountAmount;

    /** Final amount charged */
    @Column(name = "total_amount", nullable = false)
    private double totalAmount;

    /** CREDIT_CARD / DEBIT_CARD / UPI / NET_BANKING / PAYPAL */
    @Column(name = "payment_method", nullable = false, length = 30)
    private String paymentMethod;

    @Column(name = "coupon_code", length = 50)
    private String couponCode;

    @Column(name = "placed_at", nullable = false, updatable = false)
    private LocalDateTime placedAt = LocalDateTime.now();

    /** PLACED / PROCESSING / SHIPPED / DELIVERED / CANCELLED */
    @Column(name = "status", nullable = false, length = 20)
    private String status = "PLACED";

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    private List<OrderItem> items = new ArrayList<>();

    // ── Getters & Setters ────────────────────────────────────────────────────

    public Long getId()                          { return id; }

    public String getUserEmail()                 { return userEmail; }
    public void   setUserEmail(String e)         { this.userEmail = e; }

    public double getSubtotal()                  { return subtotal; }
    public void   setSubtotal(double v)          { this.subtotal = v; }

    public double getDiscountAmount()            { return discountAmount; }
    public void   setDiscountAmount(double v)    { this.discountAmount = v; }

    public double getTotalAmount()               { return totalAmount; }
    public void   setTotalAmount(double v)       { this.totalAmount = v; }

    public String getPaymentMethod()             { return paymentMethod; }
    public void   setPaymentMethod(String v)     { this.paymentMethod = v; }

    public String getCouponCode()                { return couponCode; }
    public void   setCouponCode(String v)        { this.couponCode = v; }

    public LocalDateTime getPlacedAt()           { return placedAt; }
    public void          setPlacedAt(LocalDateTime v) { this.placedAt = v; }

    public String getStatus()                    { return status; }
    public void   setStatus(String v)            { this.status = v; }

    public List<OrderItem> getItems()            { return items; }
    public void            setItems(List<OrderItem> v) { this.items = v; }
}
