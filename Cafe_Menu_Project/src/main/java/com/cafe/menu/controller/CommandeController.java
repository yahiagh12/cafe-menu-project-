//package com.cafe.menu.controller;
//
//import com.cafe.menu.entity.Commande;
//import com.cafe.menu.entity.LigneCommande;
//import com.cafe.menu.service.CommandeService;
//import com.cafe.menu.entity.Produit;
//import com.cafe.menu.service.ProduitService;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.stereotype.Controller;
//import org.springframework.ui.Model;
//import org.springframework.web.bind.annotation.*;
//
//import java.util.List;
//import java.util.Map;
//
//@Controller
//@RequestMapping("/commandes")
//public class CommandeController {
//
//    @Autowired
//    private CommandeService commandeService;
//
//    @Autowired
//    private ProduitService produitService; // Ajoutez ce service pour récupérer les produits
//
//    @GetMapping("/nouveau")
//    public String passerCommandeForm(Model model) {
//        List<Produit> produits = produitService.getAllProduits();
//        model.addAttribute("commande", new Commande());
//        model.addAttribute("produits", produits);
//        return "commande_form"; // La page Thymeleaf pour le formulaire de commande
//    }
//
//
//
//
//    @PostMapping
//    public String ajouterCommande(
//            @RequestParam(name = "produitsSelectionnes", required = false) List<Long> produitsSelectionnes,
//            @RequestParam Map<String, String> allParams,
//            Model model) {
//
//        if (produitsSelectionnes == null || produitsSelectionnes.isEmpty()) {
//            model.addAttribute("produits", produitService.getAllProduits());
//            model.addAttribute("erreur", "Veuillez sélectionner au moins un produit.");
//            return "commande_form";
//        }
//
//        Commande commande = new Commande();
//
//        for (Long idProduit : produitsSelectionnes) {
//            Produit produit = produitService.getProduitById(idProduit);
//            String quantiteStr = allParams.get("quantite__" + idProduit);
//            int quantite = (quantiteStr != null) ? Integer.parseInt(quantiteStr) : 1;
//
//            LigneCommande ligne = new LigneCommande();
//            ligne.setProduit(produit);
//            ligne.setQuantite(quantite);
//            ligne.setCommande(commande);
//            commande.getLignes().add(ligne);
//        }
//
//        commandeService.save(commande);
//        return "redirect:/menu";
//    }
//
//
//
//    // Affichage de toutes les commandes
//    @GetMapping
//    public String getAllCommandes(Model model) {
//        List<Commande> commandes = commandeService.getAll();
//        model.addAttribute("commandes", commandes);
//        return "commandes_liste"; // La page Thymeleaf pour afficher la liste des commandes
//    }
//
//
//
//
//
//
//
//}

package com.cafe.menu.controller;

import com.cafe.menu.entity.*;
import com.cafe.menu.repository.UserRepository;
import com.cafe.menu.service.CommandeService;
import com.cafe.menu.service.ProduitService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import com.cafe.menu.service.ReceiptService;


import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/commandes")
public class CommandeController {

    @Autowired
    private CommandeService commandeService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ReceiptService receiptService;

    @Autowired
    private ProduitService produitService; // Ajoutez ce service pour récupérer les produits

    @GetMapping("/nouveau")
    public String passerCommandeForm(Model model) {
        List<Produit> produits = produitService.getAllProduits();
        model.addAttribute("commande", new Commande());
        model.addAttribute("produits", produits);
        return "commande_form"; // La page Thymeleaf pour le formulaire de commande
    }




    @PostMapping
    public String ajouterCommande(
            @RequestParam(name = "produitsSelectionnes", required = false) List<Long> produitsSelectionnes,
            @RequestParam Map<String, String> allParams,
            Model model) {

        // First validate products
        if (produitsSelectionnes == null || produitsSelectionnes.isEmpty()) {
            model.addAttribute("produits", produitService.getAllProduits());
            model.addAttribute("erreur", "Veuillez sélectionner au moins un produit.");
            return "commande_form";
        }

        // Get the current authenticated user FIRST
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String email = authentication.getName();
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Create the command and associate the user IMMEDIATELY
        Commande commande = new Commande();
        commande.setUser(user);  // This is the critical fix

        // Add products to the command
        for (Long idProduit : produitsSelectionnes) {
            Produit produit = produitService.getProduitById(idProduit);
            String quantiteStr = allParams.get("quantite__" + idProduit);
            int quantite = (quantiteStr != null) ? Integer.parseInt(quantiteStr) : 1;

            LigneCommande ligne = new LigneCommande();
            ligne.setProduit(produit);
            ligne.setQuantite(quantite);
            ligne.setCommande(commande);
            commande.getLignes().add(ligne);
        }

        // Save the command (now with user association)
        commandeService.save(commande);

        // Create receipt
        receiptService.createReceiptForCommande(commande, user);

        return "redirect:/commandes/receipts/" + commande.getId();
    }




    // Affichage de toutes les commandes
    @GetMapping
    public String getAllCommandes(Model model) {
        List<Commande> commandes = commandeService.getAll();
        model.addAttribute("commandes", commandes);
        return "commandes_liste"; // La page Thymeleaf pour afficher la liste des commandes
    }

    @GetMapping("/receipts/{commandeId}")
    public String afficherRecu(@PathVariable Long commandeId, Model model) {
        Receipt receipt = receiptService.getReceiptByCommandeId(commandeId);
        model.addAttribute("receipt", receipt);
        return "receipt_detail";
    }

    @GetMapping("/historique-receipts")
    public String afficherHistoriqueReceipts(Model model) {
        // Get the current authenticated user
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String email = authentication.getName(); // Assuming the username is the email

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Fetch all receipts for this user
        List<Receipt> receipts = receiptService.getReceiptsByUserId(user.getId());

        // Add them to the model
        model.addAttribute("receipts", receipts);
        return "historique_receipts";
    }







}

