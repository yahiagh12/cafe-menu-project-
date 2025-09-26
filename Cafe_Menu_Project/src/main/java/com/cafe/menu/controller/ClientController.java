//package com.cafe.menu.controller;
//
//import com.cafe.menu.entity.Commande;
//import com.cafe.menu.entity.Receipt;
//import com.cafe.menu.service.CommandeService;
//import com.cafe.menu.service.ProduitService;
//import com.cafe.menu.service.ReceiptService;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.stereotype.Controller;
//import org.springframework.transaction.annotation.Transactional;
//import org.springframework.ui.Model;
//import org.springframework.web.bind.annotation.GetMapping;
//import org.springframework.web.bind.annotation.ModelAttribute;
//import org.springframework.web.bind.annotation.PathVariable;
//import org.springframework.web.bind.annotation.PostMapping;
//
//import java.util.List;
//
//
//@Controller
//public class ClientController {
//    @Autowired
//    private ProduitService produitService;
//
//    @Autowired  // Add this annotation
//    private CommandeService commandeService;
//
//    @Autowired
//    private ReceiptService receiptService;
//
//
//    @GetMapping("/menu")
//    public String afficherMenu(Model model) {
//        model.addAttribute("produits", produitService.getAllProduits());
//        return "menu";
//    }
//
//    @GetMapping("/order-auth")
//    public String orderAuth() {
//        return "redirect:/login"; // This will redirect to your login page
//    }
//
//
//    @GetMapping("/commande")
//    public String showCommandeForm(Model model) {
//        model.addAttribute("produits", produitService.getAllProduits());
//        model.addAttribute("commande", new Commande());
//        return "commande";
//    }
//
//    @PostMapping("/commande")
//    @Transactional  // Add this for database operations
//    public String submitCommande(@ModelAttribute Commande commande) {
//        commandeService.save(commande);
//        return "redirect:/menu";
//    }
//
//    @GetMapping("/receipts")
//    public String getClientReceipts(@PathVariable Long userId, Model model) {
//        List<Receipt> receipts = receiptService.getReceiptsByUserId(userId);
//        model.addAttribute("receipts", receipts);
//        return "receipt-list"; // This is the Thymeleaf template path
//    }
//
//
//}

package com.cafe.menu.controller;

import com.cafe.menu.entity.Commande;
import com.cafe.menu.entity.Receipt;
import com.cafe.menu.entity.User;
import com.cafe.menu.repository.UserRepository;
import com.cafe.menu.service.CommandeService;
import com.cafe.menu.service.ProduitService;
import com.cafe.menu.service.ReceiptService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
public class ClientController {
    @Autowired
    private ProduitService produitService;

    @Autowired
    private CommandeService commandeService;

    @Autowired
    private ReceiptService receiptService;

    @Autowired
    private UserRepository userRepository;

    @GetMapping("/menu")
    public String afficherMenu(Model model,
                               @AuthenticationPrincipal UserDetails userDetails) {
        // Add products to model (public access)
        model.addAttribute("produits", produitService.getAllProduits());

        // Add user info if authenticated
        if (userDetails != null) {
            User user = userRepository.findByEmail(userDetails.getUsername())
                    .orElseThrow(() -> new RuntimeException("User not found"));
            model.addAttribute("user", user);
        }

        return "menu";
    }

    @GetMapping("/order-auth")
    public String orderAuth() {
        return "redirect:/login";
    }

    @GetMapping("/commande")
    public String showCommandeForm(Model model,
                                   @AuthenticationPrincipal UserDetails userDetails) {
        if (userDetails == null) {
            return "redirect:/login";
        }

        model.addAttribute("produits", produitService.getAllProduits());
        model.addAttribute("commande", new Commande());
        return "commande";
    }

    @PostMapping("/commande")
    @Transactional
    public String submitCommande(@ModelAttribute Commande commande,
                                 @AuthenticationPrincipal UserDetails userDetails) {
        if (userDetails == null) {
            return "redirect:/login";
        }

        // Associate command with logged-in user
        User user = userRepository.findByEmail(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("User not found"));
        commande.setUser(user);

        commandeService.save(commande);
        return "redirect:/menu";
    }

    @GetMapping("/receipts/{userId}")
    public String getClientReceipts(@PathVariable Long userId,
                                    Model model,
                                    @AuthenticationPrincipal UserDetails userDetails) {
        // Security check - ensure user can only view their own receipts
        if (userDetails == null || !userRepository.findByEmail(userDetails.getUsername())
                .orElseThrow().getId().equals(userId)) {
            return "redirect:/login";
        }

        List<Receipt> receipts = receiptService.getReceiptsByUserId(userId);
        model.addAttribute("receipts", receipts);
        return "receipt-list";
    }
}