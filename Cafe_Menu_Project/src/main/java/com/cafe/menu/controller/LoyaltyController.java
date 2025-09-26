package com.cafe.menu.controller;

import com.cafe.menu.entity.Reward;
import com.cafe.menu.entity.User;
import com.cafe.menu.repository.RewardRepository;
import com.cafe.menu.repository.UserRepository;
import com.cafe.menu.service.LoyaltyService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/loyalty")
public class LoyaltyController {

    private final UserRepository userRepository;
    private final RewardRepository rewardRepository;
    private final LoyaltyService loyaltyService;

    @Autowired
    public LoyaltyController(UserRepository userRepository,
                             RewardRepository rewardRepository,
                             LoyaltyService loyaltyService) {
        this.userRepository = userRepository;
        this.rewardRepository = rewardRepository;
        this.loyaltyService = loyaltyService;
    }

    @GetMapping("/rewards")
    public String showRewardsPage(Model model,
                                  @AuthenticationPrincipal UserDetails userDetails) {
        // Get authenticated user
        User user = userRepository.findByEmail(userDetails.getUsername())
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));

        // Get all available rewards
        List<Reward> rewards = rewardRepository.findAll();

        // Add to model
        model.addAttribute("user", user);
        model.addAttribute("rewards", rewards);

        return "rewards";  // This matches the template name (rewards.html)
    }

    @PostMapping("/redeem")
    @ResponseBody
    public ResponseEntity<String> redeemReward(
            @RequestParam Long rewardId,
            @AuthenticationPrincipal UserDetails userDetails) {

        try {
            User user = userRepository.findByEmail(userDetails.getUsername())
                    .orElseThrow(() -> new UsernameNotFoundException("User not found"));

            String result = loyaltyService.redeemReward(user.getId(), rewardId);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(e.getMessage());
        }
    }
}