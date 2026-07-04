package com.agrimarket.controller;

import com.agrimarket.dto.CertificationDTO;
import com.agrimarket.service.CertificationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/certifications")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class CertificationController {

    private final CertificationService certificationService;

    // Agriculteur soumet une demande
    @PostMapping
    public ResponseEntity<CertificationDTO.Response> soumettre(
            @RequestBody CertificationDTO.Request request) {
        return ResponseEntity.ok(certificationService.soumettreDemande(request));
    }

    // Agriculteur voit ses demandes
    @GetMapping("/mes-demandes")
    public ResponseEntity<List<CertificationDTO.Response>> getMesDemandes() {
        return ResponseEntity.ok(certificationService.getMesDemandes());
    }

    // Admin voit toutes les demandes
    @GetMapping
    public ResponseEntity<List<CertificationDTO.Response>> getToutesLesDemandes() {
        return ResponseEntity.ok(certificationService.getToutesLesDemandes());
    }

    // Admin voit les demandes en attente
    @GetMapping("/en-attente")
    public ResponseEntity<List<CertificationDTO.Response>> getEnAttente() {
        return ResponseEntity.ok(certificationService.getDemandesEnAttente());
    }

    // Admin approuve ou rejette
    @PutMapping("/{id}/decision")
    public ResponseEntity<CertificationDTO.Response> traiter(
            @PathVariable Long id,
            @RequestBody CertificationDTO.DecisionRequest request) {
        return ResponseEntity.ok(certificationService.traiterDemande(id, request));
    }
}