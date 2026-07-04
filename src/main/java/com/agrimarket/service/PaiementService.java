package com.agrimarket.service;

import com.agrimarket.dto.PaiementDTO;
import com.agrimarket.entity.Commande;
import com.agrimarket.entity.Paiement;
import com.agrimarket.entity.Utilisateur;
import com.agrimarket.enums.StatutCommande;
import com.agrimarket.enums.StatutPaiement;
import com.agrimarket.repository.CommandeRepository;
import com.agrimarket.repository.PaiementRepository;
import com.agrimarket.repository.UtilisateurRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PaiementService {

    private final PaiementRepository paiementRepository;
    private final CommandeRepository commandeRepository;
    private final UtilisateurRepository utilisateurRepository;

    @Transactional
    public PaiementDTO.Response effectuerPaiement(PaiementDTO.Request request) {
        Utilisateur consommateur = getUtilisateurConnecte();

        Commande commande = commandeRepository.findById(request.getCommandeId())
                .orElseThrow(() -> new RuntimeException("Commande introuvable : " + request.getCommandeId()));

        if (!commande.getConsommateur().getId().equals(consommateur.getId())) {
            throw new RuntimeException("Vous n'êtes pas autorisé à payer cette commande");
        }

        if (commande.getStatut() != StatutCommande.EN_ATTENTE) {
            throw new RuntimeException("Cette commande ne peut plus être payée");
        }

        // Générer une référence unique
        String reference = "PAY-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();

        Paiement paiement = Paiement.builder()
                .montant(commande.getMontantTotal())
                .methode(request.getMethode())
                .statut(StatutPaiement.REUSSI)
                .numeroPaiement(request.getNumeroPaiement())
                .reference(reference)
                .commande(commande)
                .consommateur(consommateur)
                .build();

        // Mettre à jour le statut de la commande
        commande.setStatut(StatutCommande.CONFIRMEE);
        commandeRepository.save(commande);

        return toResponse(paiementRepository.save(paiement));
    }

    // Historique des paiements du consommateur
    public List<PaiementDTO.Response> getMonHistorique() {
        Utilisateur consommateur = getUtilisateurConnecte();
        return paiementRepository.findByConsommateurId(consommateur.getId())
                .stream().map(this::toResponse).collect(Collectors.toList());
    }

    // Voir un paiement par ID
    public PaiementDTO.Response getById(Long id) {
        Paiement paiement = paiementRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Paiement introuvable : " + id));
        return toResponse(paiement);
    }

    // Admin voit tous les paiements
    public List<PaiementDTO.Response> getTousLesPaiements() {
        return paiementRepository.findAll()
                .stream().map(this::toResponse).collect(Collectors.toList());
    }

    private Utilisateur getUtilisateurConnecte() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return utilisateurRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));
    }

    private PaiementDTO.Response toResponse(Paiement p) {
        PaiementDTO.Response r = new PaiementDTO.Response();
        r.setId(p.getId());
        r.setMontant(p.getMontant());
        r.setMethode(p.getMethode());
        r.setStatut(p.getStatut());
        r.setNumeroPaiement(p.getNumeroPaiement());
        r.setReference(p.getReference());
        r.setDatePaiement(p.getDatePaiement());
        r.setCommandeId(p.getCommande().getId());
        r.setNomConsommateur(p.getConsommateur().getNom() + " " + p.getConsommateur().getPrenom());
        return r;
    }
}