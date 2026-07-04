package com.agrimarket.controller;

import com.agrimarket.dto.PaiementDTO;
import com.agrimarket.service.PaiementService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/paiements")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class PaiementController {

    private final PaiementService paiementService;

    // Consommateur effectue un paiement
    @PostMapping
    public ResponseEntity<PaiementDTO.Response> payer(
            @Valid @RequestBody PaiementDTO.Request request) {
        return ResponseEntity.ok(paiementService.effectuerPaiement(request));
    }

    // Consommateur voit son historique
    @GetMapping("/mon-historique")
    public ResponseEntity<List<PaiementDTO.Response>> getMonHistorique() {
        return ResponseEntity.ok(paiementService.getMonHistorique());
    }

    // Voir un paiement par ID
    @GetMapping("/{id}")
    public ResponseEntity<PaiementDTO.Response> getById(@PathVariable Long id) {
        return ResponseEntity.ok(paiementService.getById(id));
    }

    // Admin voit tous les paiements
    @GetMapping
    public ResponseEntity<List<PaiementDTO.Response>> getTous() {
        return ResponseEntity.ok(paiementService.getTousLesPaiements());
    }
}