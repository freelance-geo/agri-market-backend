package com.agrimarket.controller;

import com.agrimarket.dto.CommandeDTO;
import com.agrimarket.service.CommandeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/commandes")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class CommandeController {

    private final CommandeService commandeService;

    // Passer une commande
    @PostMapping
    public ResponseEntity<CommandeDTO.Response> passer(@Valid @RequestBody CommandeDTO.Request request) {
        return ResponseEntity.ok(commandeService.passer(request));
    }

    // Voir ses commandes
    @GetMapping
    public ResponseEntity<List<CommandeDTO.Response>> getMesCommandes() {
        return ResponseEntity.ok(commandeService.getMesCommandes());
    }

    // Voir une commande par ID
    @GetMapping("/{id}")
    public ResponseEntity<CommandeDTO.Response> getById(@PathVariable Long id) {
        return ResponseEntity.ok(commandeService.getById(id));
    }

    // Annuler une commande
    @PutMapping("/{id}/annuler")
    public ResponseEntity<CommandeDTO.Response> annuler(@PathVariable Long id) {
        return ResponseEntity.ok(commandeService.annuler(id));
    }
}
