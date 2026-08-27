package com.skilldev.storefront.domain;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

/**
 * A submitted order, mapped to `customer_order`.
 *
 * The table is not called `order`: ORDER is a reserved word in SQL, and an
 * unquoted `create table order` fails on both H2 and PostgreSQL. This is the kind
 * of detail that only shows up when the lab is actually run.
 *
 * The id is a server-generated string rather than a database sequence, because it
 * appears in the Location header of the 201 response (Lesson 7) and a client
 * should not be able to guess the next one.
 */
@Entity
@Table(name = "customer_order")
public class OrderEntity {

    @Id
    @Column(length = 36)
    private String id;

    @Column(name = "customer_email", nullable = false)
    private String customerEmail;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal total;

    /*
     * EnumType.STRING, not the default ORDINAL. The default stores 0 and 1, so
     * inserting a constant into the middle of OrderStatus would silently change
     * what every existing row means. STRING costs a few bytes and cannot do that.
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private OrderStatus status;

    @Column(name = "placed_at", nullable = false)
    private Instant placedAt;

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL,
               orphanRemoval = true, fetch = FetchType.EAGER)
    private List<OrderLineEntity> lines = new ArrayList<>();

    protected OrderEntity() {
    }

    public OrderEntity(String id, String customerEmail, Instant placedAt) {
        this.id = id;
        this.customerEmail = customerEmail;
        this.placedAt = placedAt;
        this.total = BigDecimal.ZERO;
        this.status = OrderStatus.ACCEPTED;
    }

    public void addLine(OrderLineEntity line) {
        line.setOrder(this);
        this.lines.add(line);
        this.total = this.total.add(line.lineTotal());
    }

    public String getId() {
        return id;
    }

    public String getCustomerEmail() {
        return customerEmail;
    }

    public BigDecimal getTotal() {
        return total;
    }

    public OrderStatus getStatus() {
        return status;
    }

    /**
     * Move this order to CANCELLED and return it, so a caller can use it as the
     * result of an expression.
     *
     * There is deliberately no general setStatus(OrderStatus). Exposing one would
     * let any caller put an order into any state, and the rule about which
     * transitions are legal would then live nowhere. It lives in
     * OrderService.cancel, in one switch.
     */
    public OrderEntity markCancelled() {
        this.status = OrderStatus.CANCELLED;
        return this;
    }

    public Instant getPlacedAt() {
        return placedAt;
    }

    public List<OrderLineEntity> getLines() {
        return lines;
    }
}
