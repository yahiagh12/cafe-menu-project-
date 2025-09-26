//
//package com.cafe.menu.service;
//
//import com.cafe.menu.entity.Commande;
//import com.cafe.menu.repository.CommandeRepository;
//import jakarta.transaction.Transactional;
//import org.hibernate.Hibernate;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.stereotype.Service;
//
//import java.util.List;
//
//@Service
//public class CommandeService {
//
//    @Autowired
//    private CommandeRepository commandeRepository;
//
//    @Transactional
//    public Commande save(Commande commande) {
//        return commandeRepository.save(commande);
//    }
//
//    @Transactional
//    public List<Commande> getAll() {
//        return commandeRepository.findAll();
//    }
//
//
//
//    @Transactional
//    public List<Commande> getCommandesNonServies() {
//        return commandeRepository.findByServieFalse();
//    }
//
//    @Transactional
//    public List<Commande> getCommandesServies() {
//        return commandeRepository.findByServieTrue();
//    }
//
//    @Transactional
//    public void marquerCommeServie(Long id) {
//        Commande commande = commandeRepository.findById(id)
//                .orElseThrow(() -> new RuntimeException("Commande non trouvée"));
//        commande.setServie(true);
//        commandeRepository.save(commande);
//    }
//
//
//    @Transactional
//    public List<Commande> getCommandesAvecProduits() {
//        List<Commande> commandes = commandeRepository.findAll();
//        commandes.forEach(commande -> {
//            Hibernate.initialize(commande.getLignes());
//            commande.getLignes().forEach(ligne -> {
//                Hibernate.initialize(ligne.getProduit());
//            });
//        });
//        return commandes;
//    }
//}
//

package com.cafe.menu.service;

import com.cafe.menu.entity.Commande;
import com.cafe.menu.repository.CommandeRepository;
import jakarta.transaction.Transactional;
import org.hibernate.Hibernate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.cafe.menu.service.ReceiptService;

import java.util.List;

@Service
public class CommandeService {

    @Autowired
    private CommandeRepository commandeRepository;
    @Autowired
    private ReceiptService receiptService;
    @Autowired
    private  LoyaltyService loyaltyService;

    @Autowired
    public CommandeService(CommandeRepository commandeRepository,
                           LoyaltyService loyaltyService) {
        this.commandeRepository = commandeRepository;
        this.loyaltyService = loyaltyService;
    }
    @Transactional
    public Commande save(Commande commande) {
        // For new orders, initialize points_processed
        if (commande.getId() == null) {
            commande.setPointsProcessed(false);
        }

        Commande savedCommande = commandeRepository.save(commande);

        // Add points when order is marked served and not processed
        if (savedCommande.isServie() && !savedCommande.isPointsProcessed()) {
            addLoyaltyPoints(savedCommande);
        }

        return savedCommande;
    }

    private void addLoyaltyPoints(Commande commande) {
        System.out.println("[DEBUG] Starting point processing for order: " + commande.getId());

        try {
            double orderTotal = receiptService.calculateTotalAmount(commande);
            int pointsEarned = (int) Math.floor(orderTotal);

            System.out.println("[DEBUG] Order total: " + orderTotal + " -> Points: " + pointsEarned);

            try {
                loyaltyService.accumulatePoints(
                        commande.getUser().getId(),
                        pointsEarned,
                        "ORDER_" + commande.getId()
                );
            } catch (Exception e) {
                System.out.println("Failed to add loyalty points for order {}: {}"+ commande.getId()+ e.getMessage());
                // Continue with order processing even if points fail
            }

            commande.setPointsProcessed(true);
            commandeRepository.save(commande);
            System.out.println("[DEBUG] Successfully processed points for order: " + commande.getId());
        } catch (Exception e) {
            System.err.println("[ERROR] Failed to process points: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @Transactional
    public List<Commande> getAll() {
        return commandeRepository.findAll();
    }



    @Transactional
    public List<Commande> getCommandesNonServies() {
        return commandeRepository.findByServieFalse();
    }

    @Transactional
    public List<Commande> getCommandesServies() {
        return commandeRepository.findByServieTrue();
    }

    @Transactional
    public void marquerCommeServie(Long id) {
        Commande commande = commandeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Commande non trouvée"));

        if (!commande.isServie()) {
            commande.setServie(true);
            commande = commandeRepository.save(commande); // Important to reassign

            if (!commande.isPointsProcessed()) {
                addLoyaltyPoints(commande);
            }
        }
    }

    @Transactional
    public Commande getById(Long id) {
        return commandeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Commande non trouvée"));
    }


    @Transactional
    public List<Commande> getCommandesAvecProduits() {
        List<Commande> commandes = commandeRepository.findAll();
        commandes.forEach(commande -> {
            Hibernate.initialize(commande.getLignes());
            commande.getLignes().forEach(ligne -> {
                Hibernate.initialize(ligne.getProduit());
            });
        });
        return commandes;
    }
}

