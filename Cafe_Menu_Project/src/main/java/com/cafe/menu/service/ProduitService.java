//package com.cafe.menu.service;
//
//import com.cafe.menu.entity.Produit;
//import com.cafe.menu.repository.ProduitRepository;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.stereotype.Service;
//
//import java.util.List;
//
//@Service
//public class ProduitService {
//    @Autowired
//    private ProduitRepository produitRepository;
//
//    public List<Produit> getAllProduits() {
//        return produitRepository.findAll();
//    }
//
//    public Produit getProduitById(Long idProduit) {
//        return produitRepository.findById(idProduit)
//                .orElseThrow(() -> new RuntimeException("Produit non trouvé avec l'ID : " + idProduit));
//    }
//}

package com.cafe.menu.service;

import com.cafe.menu.entity.Produit;
import com.cafe.menu.repository.ProduitRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class ProduitService {
    @Autowired
    private ProduitRepository produitRepository;

    public List<Produit> getAllProduits() {
        return produitRepository.findAll();
    }

    public List<Produit> getAllProduitsOrderedByName() {
        return produitRepository.findAllOrderedByName();
    }

    public Produit getProduitById(Long idProduit) {
        return produitRepository.findById(idProduit)
                .orElseThrow(() -> new RuntimeException("Produit non trouvé avec l'ID : " + idProduit));
    }

    public List<Produit> searchProduits(String keyword) {
        return produitRepository.findByNomContainingIgnoreCase(keyword);
    }

    public List<Produit> getProduitsByPriceRange(double min, double max) {
        return produitRepository.findByPrixBetween(min, max);
    }

    public List<Produit> getProduitsWithImages() {
        return produitRepository.findByImageUrlIsNotNull();
    }

    public Produit saveProduit(Produit produit) {
        return produitRepository.save(produit);
    }

    public void deleteProduit(Long id) {
        produitRepository.deleteById(id);
    }
}
