package com.cafe.menu.controller;

import com.cafe.menu.entity.Produit;
import com.cafe.menu.service.ProduitService;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.List;

@Controller
@RequestMapping("/produits")
public class ProduitController {

    private final ProduitService produitService;

    public ProduitController(ProduitService produitService) {
        this.produitService = produitService;
    }

    @GetMapping
    public String listProduits(Model model) {
        List<Produit> produits = produitService.getAllProduitsOrderedByName();
        model.addAttribute("produits", produits);
        return "produits/list";
    }

    @GetMapping("/{id}")
    public String viewProduit(@PathVariable Long id, Model model) {
        Produit produit = produitService.getProduitById(id);
        model.addAttribute("produit", produit);
        return "produits/view";
    }

    @GetMapping("/search")
    public String searchProduits(@RequestParam String keyword, Model model) {
        List<Produit> produits = produitService.searchProduits(keyword);
        model.addAttribute("produits", produits);
        model.addAttribute("keyword", keyword);
        return "produits/list";
    }

    @GetMapping("/filter")
    public String filterByPrice(@RequestParam double min,
                                @RequestParam double max,
                                Model model) {
        List<Produit> produits = produitService.getProduitsByPriceRange(min, max);
        model.addAttribute("produits", produits);
        model.addAttribute("minPrice", min);
        model.addAttribute("maxPrice", max);
        return "produits/list";
    }

    @GetMapping("/test-image")
    @ResponseBody
    public String testImage(@RequestParam String filename) throws IOException {
        Resource resource = new ClassPathResource("static/images/products/" + filename);
        return resource.exists()
                ? "Image found at: " + resource.getURL().toString()
                : "Image not found! Check path: static/images/products/" + filename;
    }
}