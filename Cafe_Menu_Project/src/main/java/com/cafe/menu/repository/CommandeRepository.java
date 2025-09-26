package com.cafe.menu.repository;

import com.cafe.menu.entity.Commande;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface CommandeRepository extends JpaRepository<Commande, Long> {
    @Query("SELECT c FROM Commande c JOIN FETCH c.lignes l JOIN FETCH l.produit WHERE c.servie = false")
    List<Commande> findCommandesNonServiesWithProduits();

    @Query("SELECT DISTINCT c FROM Commande c LEFT JOIN FETCH c.lignes l LEFT JOIN FETCH l.produit WHERE c.servie = false")
    List<Commande> findCommandesNonServies();

    @Query("SELECT DISTINCT c FROM Commande c LEFT JOIN FETCH c.lignes l LEFT JOIN FETCH l.produit WHERE c.servie = true")
    List<Commande> findCommandesServies();

    @EntityGraph(attributePaths = {"lignes", "lignes.produit"})
    List<Commande> findByServieFalse();

    @EntityGraph(attributePaths = {"lignes", "lignes.produit"})
    List<Commande> findByServieTrue();

}
