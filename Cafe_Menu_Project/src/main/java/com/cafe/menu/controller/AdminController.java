
package com.cafe.menu.controller;

import com.cafe.menu.entity.Commande;
import com.cafe.menu.entity.User;
import com.cafe.menu.service.CommandeService;
import com.cafe.menu.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/admin")
public class AdminController {

    @Autowired
    private CommandeService commandeService;

    @Autowired
    private UserService userService;


@GetMapping("/try-user-page")
public String tryUserPage() {
    // This will automatically redirect due to security rules
    return "redirect:/admin";
}

    @GetMapping
    public String adminDashboard(Model model) {
        System.out.println("DEBUG: Loading admin dashboard");

        List<Commande> unserved = commandeService.getCommandesNonServies();
        List<Commande> served = commandeService.getCommandesServies();
        List<User> usersRanking = userService.getUsersRankedByPoints();

        model.addAttribute("commandes", unserved);
        model.addAttribute("commandesServies", served);
        model.addAttribute("usersRanking", usersRanking);

        return "admin";
    }



    @PostMapping("/servir/{id}")
    @ResponseBody
    public ResponseEntity<String> marquerServie(@PathVariable Long id) {
        try {
            commandeService.marquerCommeServie(id);
            return ResponseEntity.ok("Commande marquée comme servie");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Erreur: " + e.getMessage());
        }
    }


}