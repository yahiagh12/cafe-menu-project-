//package com.cafe.menu.service;
//
//import com.cafe.menu.entity.Receipt;
//import com.cafe.menu.entity.Commande;
//import com.cafe.menu.entity.User;
//import com.cafe.menu.repository.ReceiptRepository;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.stereotype.Service;
//
//import java.util.List;
//
//@Service
//public class ReceiptService {
//
//    @Autowired
//    private ReceiptRepository receiptRepository;
//
//    public Receipt generateReceipt(Commande commande, User user, double totalAmount) {
//        Receipt receipt = new Receipt();
//        receipt.setCommande(commande);
//        receipt.setUser(user);
//        receipt.setTotalAmount(totalAmount);
//        return receiptRepository.save(receipt);
//    }
//
//    public List<Receipt> getReceiptsByUserId(Long userId) {
//        return receiptRepository.findByUserId(userId);
//    }
//
//    public List<Receipt> getReceiptsByCommandeId(Long commandeId) {
//        return receiptRepository.findByCommandeId(commandeId);
//    }
//}

package com.cafe.menu.service;

import com.cafe.menu.entity.Receipt;
import com.cafe.menu.entity.Commande;
import com.cafe.menu.entity.User;
import com.cafe.menu.repository.ReceiptRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ReceiptService {

    @Autowired
    private ReceiptRepository receiptRepository;

    public Receipt createReceiptForCommande(Commande commande, User user) {
        double totalAmount = calculateTotalAmount(commande);
        Receipt receipt = new Receipt();
        receipt.setCommande(commande);
        receipt.setUser(user); // Assuming user is logged in and passed from the controller
        receipt.setTotalAmount(totalAmount);
        return receiptRepository.save(receipt);
    }



    // Fetch all receipts for a given user
    public List<Receipt> getReceiptsByUserId(Long userId) {
        return receiptRepository.findByUserId(userId);
    }

    @Transactional
    public Receipt getReceiptByCommandeId(Long commandeId) {
        List<Receipt> results = receiptRepository.findByCommandeId(commandeId);
        if (results.isEmpty()) return null;

        Receipt receipt = results.get(0);

        // Force lazy loading while session is open
        if (receipt.getCommande() != null) {
            receipt.getCommande().getLignes().size(); // Initialize lignes
        }

        return receipt;
    }




    // Optional: Calculate the total amount from the commande lines (if not provided)
    public double calculateTotalAmount(Commande commande) {
        return commande.getLignes().stream()
                .mapToDouble(ligne -> ligne.getProduit().getPrix() * ligne.getQuantite())
                .sum();
    }
}
