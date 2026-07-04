package com.agrimarket.service;

import com.agrimarket.dto.CertificationDTO;
import com.agrimarket.entity.Certification;
import com.agrimarket.entity.Utilisateur;
import com.agrimarket.enums.StatutCertification;
import com.agrimarket.repository.CertificationRepository;
import com.agrimarket.repository.UtilisateurRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CertificationService {

    private final CertificationRepository certificationRepository;
    private final UtilisateurRepository utilisateurRepository;

    // Agriculteur soumet une demande
    public CertificationDTO.Response soumettreDemande(CertificationDTO.Request request) {
        Utilisateur agriculteur = getUtilisateurConnecte();

        // Vérifier si une demande est déjà en attente
        certificationRepository.findByAgriculteurIdAndStatut(
                        agriculteur.getId(), StatutCertification.EN_ATTENTE)
                .ifPresent(c -> { throw new RuntimeException("Une demande est déjà en attente"); });

        Certification certification = Certification.builder()
                .description(request.getDescription())
                .documentUrl(request.getDocumentUrl())
                .statut(StatutCertification.EN_ATTENTE)
                .agriculteur(agriculteur)
                .build();

        return toResponse(certificationRepository.save(certification));
    }

    // Admin traite la demande
    public CertificationDTO.Response traiterDemande(Long id, CertificationDTO.DecisionRequest request) {
        Certification certification = certificationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Certification introuvable : " + id));

        certification.setStatut(request.getStatut());
        certification.setCommentaireAdmin(request.getCommentaireAdmin());
        certification.setDateTraitement(LocalDateTime.now());

        return toResponse(certificationRepository.save(certification));
    }

    // Voir toutes les demandes (Admin)
    public List<CertificationDTO.Response> getToutesLesDemandes() {
        return certificationRepository.findAll()
                .stream().map(this::toResponse).collect(Collectors.toList());
    }

    // Voir les demandes en attente (Admin)
    public List<CertificationDTO.Response> getDemandesEnAttente() {
        return certificationRepository.findByStatut(StatutCertification.EN_ATTENTE)
                .stream().map(this::toResponse).collect(Collectors.toList());
    }

    // Voir ses propres demandes (Agriculteur)
    public List<CertificationDTO.Response> getMesDemandes() {
        Utilisateur agriculteur = getUtilisateurConnecte();
        return certificationRepository.findByAgriculteurId(agriculteur.getId())
                .stream().map(this::toResponse).collect(Collectors.toList());
    }

    private Utilisateur getUtilisateurConnecte() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return utilisateurRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));
    }

    private CertificationDTO.Response toResponse(Certification c) {
        CertificationDTO.Response r = new CertificationDTO.Response();
        r.setId(c.getId());
        r.setDescription(c.getDescription());
        r.setDocumentUrl(c.getDocumentUrl());
        r.setStatut(c.getStatut());
        r.setCommentaireAdmin(c.getCommentaireAdmin());
        r.setDateDemande(c.getDateDemande());
        r.setDateTraitement(c.getDateTraitement());
        r.setAgriculteurId(c.getAgriculteur().getId());
        r.setNomAgriculteur(c.getAgriculteur().getNom() + " " + c.getAgriculteur().getPrenom());
        return r;
    }
}