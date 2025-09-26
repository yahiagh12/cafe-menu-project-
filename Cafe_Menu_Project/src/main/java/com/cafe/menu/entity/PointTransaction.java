
package com.cafe.menu.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "point_transactions")
public class PointTransaction {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(nullable = false)
    private int points;

    @Column(nullable = false)
    private String reference; // "ORDER_123", "REDEEM_456"

    @Column(nullable = false)
    private LocalDateTime transactionDate = LocalDateTime.now();

    // Constructors
    public PointTransaction() {}

    public PointTransaction(User user, int points, String reference) {
        this.user = user;
        this.points = points;
        this.reference = reference;
    }

    // Getters and setters
    public Long getId() { return id; }
    public User getUser() { return user; }
    public int getPoints() { return points; }
    public String getReference() { return reference; }
    public LocalDateTime getTransactionDate() { return transactionDate; }

    public void setId(Long id) { this.id = id; }
    public void setUser(User user) { this.user = user; }
    public void setPoints(int points) { this.points = points; }
    public void setReference(String reference) { this.reference = reference; }
    public void setTransactionDate(LocalDateTime transactionDate) { this.transactionDate = transactionDate; }
}