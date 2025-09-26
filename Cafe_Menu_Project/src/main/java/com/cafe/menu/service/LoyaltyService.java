package com.cafe.menu.service;

import com.cafe.menu.entity.PointTransaction;
import com.cafe.menu.entity.Reward;
import com.cafe.menu.repository.PointTransactionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.cafe.menu.repository.UserRepository;
import com.cafe.menu.repository.RewardRepository;
import com.cafe.menu.entity.User;

import java.time.LocalDateTime;

@Service
@Transactional
public class LoyaltyService {
    private final UserRepository userRepository;
    private final RewardRepository rewardRepository;
    private final PointTransactionRepository pointTransactionRepository;

    @Autowired
    public LoyaltyService(UserRepository userRepository,
                          RewardRepository rewardRepository,
                          PointTransactionRepository pointTransactionRepository) {
        this.userRepository = userRepository;
        this.rewardRepository = rewardRepository;
        this.pointTransactionRepository = pointTransactionRepository;
    }

    public String redeemReward(Long userId, Long rewardId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Reward reward = rewardRepository.findById(rewardId)
                .orElseThrow(() -> new RuntimeException("Reward not found"));

        if (user.getLoyaltyPoints() < reward.getPointsRequired()) {
            throw new RuntimeException("Not enough points to redeem this reward");
        }

        // Deduct points
        user.setLoyaltyPoints(user.getLoyaltyPoints() - reward.getPointsRequired());
        userRepository.save(user);

        // Record transaction
        PointTransaction transaction = new PointTransaction(
                user,
                -reward.getPointsRequired(),
                "REDEEM_" + rewardId
        );
        pointTransactionRepository.save(transaction);

        return "Successfully redeemed: " + reward.getName();
    }

    @Transactional
    public void accumulatePoints(Long userId, int points, String reference) {
        // 1. Find the user
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // 2. Add points
        int newPoints = user.getLoyaltyPoints() + points;
        user.setLoyaltyPoints(newPoints);
        userRepository.save(user);

        // 3. Record transaction (optional but recommended)
        PointTransaction transaction = new PointTransaction();
        transaction.setUser(user);
        transaction.setPoints(points);
        transaction.setReference(reference);
        transaction.setTransactionDate(LocalDateTime.now());
        pointTransactionRepository.save(transaction);

        System.out.println("Added {} points to user {} (Reference: {})"+points+ userId+reference);
    }
}