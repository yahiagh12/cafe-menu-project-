package com.cafe.menu.repository;

import com.cafe.menu.entity.LigneCommande;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;

public interface LigneCommandeRepository extends JpaRepository<LigneCommande, Long> {
    @Query("SELECT lc FROM LigneCommande lc JOIN FETCH lc.produit")
    List<LigneCommande> findAllWithProduits();
}