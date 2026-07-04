package com.agrimarket.controller;

import com.agrimarket.dto.ProduitDTO;
import com.agrimarket.service.ProduitService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/produits")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class ProduitController {

    private final ProduitService produitService;

    // PUBLIC : voir tous les produits disponibles
    @GetMapping
    public ResponseEntity<List<ProduitDTO.Response>> getTousDisponibles() {
        return ResponseEntity.ok(produitService.getTousDisponibles());
    }

    // PUBLIC : voir un produit par ID
    @GetMapping("/{id}")
    public ResponseEntity<ProduitDTO.Response> getById(@PathVariable Long id) {
        return ResponseEntity.ok(produitService.getById(id));
    }

    // AGRICULTEUR : voir ses propres produits
    @GetMapping("/mes-produits")
    public ResponseEntity<List<ProduitDTO.Response>> getMesProduits() {
        return ResponseEntity.ok(produitService.getMesProduits());
    }

    // AGRICULTEUR : créer un produit
    @PostMapping
    public ResponseEntity<ProduitDTO.Response> creer(@Valid @RequestBody ProduitDTO.Request request) {
        return ResponseEntity.ok(produitService.creer(request));
    }

    // AGRICULTEUR : modifier un produit
    @PutMapping("/{id}")
    public ResponseEntity<ProduitDTO.Response> modifier(
            @PathVariable Long id,
            @Valid @RequestBody ProduitDTO.Request request) {
        return ResponseEntity.ok(produitService.modifier(id, request));
    }

    // AGRICULTEUR : supprimer un produit
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> supprimer(@PathVariable Long id) {
        produitService.supprimer(id);
        return ResponseEntity.noContent().build();
    }
}
