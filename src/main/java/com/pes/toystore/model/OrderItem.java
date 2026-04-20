package com.pes.toystore.model;

import jakarta.persistence.*;

@Entity
@Table(name = "order_items")
public class OrderItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", nullable = false)
    private Order order;

    /** Denormalised — survives toy deletions / price changes */
    @Column(name = "toy_id",   nullable = false) private Long   toyId;
    @Column(name = "toy_name", nullable = false) private String toyName;
    @Column(name = "unit_price",nullable = false) private double unitPrice;
    @Column(name = "quantity", nullable = false) private int    quantity;

    public double getSubtotal() { return unitPrice * quantity; }

    // ── Getters & Setters ────────────────────────────────────────────────────
    public Long   getId()                     { return id; }

    public Order  getOrder()                  { return order; }
    public void   setOrder(Order o)           { this.order = o; }

    public Long   getToyId()                  { return toyId; }
    public void   setToyId(Long v)            { this.toyId = v; }

    public String getToyName()                { return toyName; }
    public void   setToyName(String v)        { this.toyName = v; }

    public double getUnitPrice()              { return unitPrice; }
    public void   setUnitPrice(double v)      { this.unitPrice = v; }

    public int    getQuantity()               { return quantity; }
    public void   setQuantity(int v)          { this.quantity = v; }
}
