package com.cafe.menu;

import com.cafe.menu.entity.Produit;
import com.cafe.menu.repository.ProduitRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import java.util.Map;

@SpringBootApplication
public class CafeMenuApplication {
    public static void main(String[] args) {
        SpringApplication.run(CafeMenuApplication.class, args);
    }

    @Bean
    public CommandLineRunner initProduits(ProduitRepository produitRepository) {
        return args -> {
            // Map product names to their image filenames
            Map<String, String> productImages = Map.of(
                    "Croissant", "croissant.jpg",
                    "Café Espresso", "espresso.jpg",
                    "Café Latte", "latte.jpg",
                    "Thé Vert", "the vert.jpg",
                    "Pain au Chocolat", "pain chocolat.jpg",
                    "Eau minérale", "eau.jpg",
                    "Jus d orange", "jus.jpg",
                    "Cappuccino", "Cappucino.jpg"
                    // Add all other products here
            );

            // Update each product
            productImages.forEach((nom, imageUrl) -> {
                Produit produit = produitRepository.findByNom(nom);
                if (produit != null) {
                    produit.setImageUrl(imageUrl);
                    produitRepository.save(produit);
                    System.out.println("Updated image for product: " + nom);
                } else {
                    System.out.println("Product not found: " + nom);
                }
            });
        };
    }
}