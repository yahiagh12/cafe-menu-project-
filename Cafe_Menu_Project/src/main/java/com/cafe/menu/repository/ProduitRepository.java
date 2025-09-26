package com.cafe.menu.repository;

import com.cafe.menu.entity.Produit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;

public interface ProduitRepository extends JpaRepository<Produit, Long> {

    // Find all products ordered by name (ascending)
    @Query("SELECT p FROM Produit p ORDER BY p.nom ASC")
    List<Produit> findAllOrderedByName();

    // Search products by name (case-insensitive)
    List<Produit> findByNomContainingIgnoreCase(String searchTerm);

    // Find products within price range
    List<Produit> findByPrixBetween(double minPrice, double maxPrice);

    // Find products with images
    List<Produit> findByImageUrlIsNotNull();

    Produit findByNom(String nom);
}