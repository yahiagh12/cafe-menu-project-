package com.cafe.menu.dto;

import com.cafe.menu.entity.Reward;
import com.cafe.menu.entity.User;
import java.util.List;

public class LoyaltyDashboardDTO {
    private Long userId;
    private String name;
    private String email;
    private int loyaltyPoints;
    private List<Reward> availableRewards;

    public LoyaltyDashboardDTO(User user, List<Reward> rewards) {
        this.userId = user.getId();
        this.name = user.getName();
        this.email = user.getEmail();
        this.loyaltyPoints = user.getLoyaltyPoints();
        this.availableRewards = rewards;
    }

    // Getters
    public Long getUserId() {
        return userId;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public int getLoyaltyPoints() {
        return loyaltyPoints;
    }

    public List<Reward> getAvailableRewards() {
        return availableRewards;
    }
}