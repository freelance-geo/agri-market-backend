package com.agrimarket.service;

import com.agrimarket.dto.ProduitDTO;
import com.agrimarket.entity.Produit;
import com.agrimarket.entity.Utilisateur;
import com.agrimarket.enums.Role;
import com.agrimarket.repository.ProduitRepository;
import com.agrimarket.repository.UtilisateurRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ProduitService {

    private final ProduitRepository produitRepository;
    private final UtilisateurRepository utilisateurRepository;

    public ProduitDTO.Response creer(ProduitDTO.Request request) {
        Utilisateur agriculteur = getUtilisateurConnecte();
        if (agriculteur.getRole() != Role.AGRICULTEUR) {
            throw new RuntimeException("Seul un agriculteur peut créer un produit");
        }

        Produit produit = Produit.builder()
                .nom(request.getNom())
                .description(request.getDescription())
                .prix(request.getPrix())
                .quantiteDisponible(request.getQuantiteDisponible())
                .unite(request.getUnite())
                .categorie(request.getCategorie())
                .imageUrl(request.getImageUrl())
                .disponible(true)
                .agriculteur(agriculteur)
                .build();

        return toResponse(produitRepository.save(produit));
    }

    public List<ProduitDTO.Response> getTousDisponibles() {
        return produitRepository.findByDisponibleTrue()
                .stream().map(this::toResponse).collect(Collectors.toList());
    }

    public List<ProduitDTO.Response> getMesProduits() {
        Utilisateur agriculteur = getUtilisateurConnecte();
        return produitRepository.findByAgriculteurId(agriculteur.getId())
                .stream().map(this::toResponse).collect(Collectors.toList());
    }

    public ProduitDTO.Response getById(Long id) {
        Produit produit = produitRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Produit introuvable : " + id));
        return toResponse(produit);
    }

    public ProduitDTO.Response modifier(Long id, ProduitDTO.Request request) {
        Produit produit = produitRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Produit introuvable : " + id));

        Utilisateur connecte = getUtilisateurConnecte();
        if (!produit.getAgriculteur().getId().equals(connecte.getId())) {
            throw new RuntimeException("Vous n'êtes pas autorisé à modifier ce produit");
        }

        produit.setNom(request.getNom());
        produit.setDescription(request.getDescription());
        produit.setPrix(request.getPrix());
        produit.setQuantiteDisponible(request.getQuantiteDisponible());
        produit.setUnite(request.getUnite());
        produit.setCategorie(request.getCategorie());
        produit.setImageUrl(request.getImageUrl());

        return toResponse(produitRepository.save(produit));
    }

    public void supprimer(Long id) {
        Produit produit = produitRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Produit introuvable : " + id));

        Utilisateur connecte = getUtilisateurConnecte();
        if (!produit.getAgriculteur().getId().equals(connecte.getId())) {
            throw new RuntimeException("Vous n'êtes pas autorisé à supprimer ce produit");
        }

        produitRepository.delete(produit);
    }

    private Utilisateur getUtilisateurConnecte() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return utilisateurRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));
    }

    private ProduitDTO.Response toResponse(Produit p) {
        ProduitDTO.Response r = new ProduitDTO.Response();
        r.setId(p.getId());
        r.setNom(p.getNom());
        r.setDescription(p.getDescription());
        r.setPrix(p.getPrix());
        r.setQuantiteDisponible(p.getQuantiteDisponible());
        r.setUnite(p.getUnite());
        r.setCategorie(p.getCategorie());
        r.setImageUrl(p.getImageUrl());
        r.setDisponible(p.getDisponible());
        r.setAgriculteurId(p.getAgriculteur().getId());
        r.setNomAgriculteur(p.getAgriculteur().getNom() + " " + p.getAgriculteur().getPrenom());
        return r;
    }
}
