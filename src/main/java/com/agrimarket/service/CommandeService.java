package com.agrimarket.service;

import com.agrimarket.dto.CommandeDTO;
import com.agrimarket.entity.Commande;
import com.agrimarket.entity.LigneCommande;
import com.agrimarket.entity.Produit;
import com.agrimarket.entity.Utilisateur;
import com.agrimarket.enums.StatutCommande;
import com.agrimarket.repository.CommandeRepository;
import com.agrimarket.repository.ProduitRepository;
import com.agrimarket.repository.UtilisateurRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CommandeService {

    private final CommandeRepository commandeRepository;
    private final ProduitRepository produitRepository;
    private final UtilisateurRepository utilisateurRepository;

    @Transactional
    public CommandeDTO.Response passer(CommandeDTO.Request request) {
        Utilisateur consommateur = getUtilisateurConnecte();

        Commande commande = Commande.builder()
                .consommateur(consommateur)
                .adresseLivraison(request.getAdresseLivraison())
                .statut(StatutCommande.EN_ATTENTE)
                .lignes(new ArrayList<>())
                .build();

        BigDecimal total = BigDecimal.ZERO;

        for (CommandeDTO.LigneRequest lr : request.getLignes()) {
            Produit produit = produitRepository.findById(lr.getProduitId())
                    .orElseThrow(() -> new RuntimeException("Produit introuvable : " + lr.getProduitId()));

            if (!produit.getDisponible()) {
                throw new RuntimeException("Produit non disponible : " + produit.getNom());
            }
            if (produit.getQuantiteDisponible() < lr.getQuantite()) {
                throw new RuntimeException("Stock insuffisant pour : " + produit.getNom());
            }

            LigneCommande ligne = LigneCommande.builder()
                    .commande(commande)
                    .produit(produit)
                    .quantite(lr.getQuantite())
                    .prixUnitaire(produit.getPrix())
                    .build();

            commande.getLignes().add(ligne);
            total = total.add(ligne.getSousTotal());

            // Décrémenter le stock
            produit.setQuantiteDisponible(produit.getQuantiteDisponible() - lr.getQuantite());
            produitRepository.save(produit);
        }

        commande.setMontantTotal(total);
        return toResponse(commandeRepository.save(commande));
    }

    public List<CommandeDTO.Response> getMesCommandes() {
        Utilisateur consommateur = getUtilisateurConnecte();
        return commandeRepository.findByConsommateurId(consommateur.getId())
                .stream().map(this::toResponse).collect(Collectors.toList());
    }

    public CommandeDTO.Response getById(Long id) {
        Commande commande = commandeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Commande introuvable : " + id));

        Utilisateur connecte = getUtilisateurConnecte();
        if (!commande.getConsommateur().getId().equals(connecte.getId())) {
            throw new RuntimeException("Accès non autorisé");
        }

        return toResponse(commande);
    }

    public CommandeDTO.Response annuler(Long id) {
        Commande commande = commandeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Commande introuvable : " + id));

        if (commande.getStatut() != StatutCommande.EN_ATTENTE) {
            throw new RuntimeException("Seules les commandes en attente peuvent être annulées");
        }

        // Remettre le stock
        commande.getLignes().forEach(ligne -> {
            Produit produit = ligne.getProduit();
            produit.setQuantiteDisponible(produit.getQuantiteDisponible() + ligne.getQuantite());
            produitRepository.save(produit);
        });

        commande.setStatut(StatutCommande.ANNULEE);
        return toResponse(commandeRepository.save(commande));
    }

    private Utilisateur getUtilisateurConnecte() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return utilisateurRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));
    }

    private CommandeDTO.Response toResponse(Commande c) {
        CommandeDTO.Response r = new CommandeDTO.Response();
        r.setId(c.getId());
        r.setDateCommande(c.getDateCommande());
        r.setStatut(c.getStatut());
        r.setMontantTotal(c.getMontantTotal());
        r.setAdresseLivraison(c.getAdresseLivraison());
        r.setNomConsommateur(c.getConsommateur().getNom() + " " + c.getConsommateur().getPrenom());

        if (c.getLignes() != null) {
            List<CommandeDTO.LigneResponse> lignes = c.getLignes().stream().map(l -> {
                CommandeDTO.LigneResponse lr = new CommandeDTO.LigneResponse();
                lr.setProduitId(l.getProduit().getId());
                lr.setNomProduit(l.getProduit().getNom());
                lr.setQuantite(l.getQuantite());
                lr.setPrixUnitaire(l.getPrixUnitaire());
                lr.setSousTotal(l.getSousTotal());
                return lr;
            }).collect(Collectors.toList());
            r.setLignes(lignes);
        }

        return r;
    }
}
