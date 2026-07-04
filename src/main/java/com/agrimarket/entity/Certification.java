package com.agrimarket.entity;

import com.agrimarket.enums.StatutCertification;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "certifications")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Certification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column
    private String documentUrl;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatutCertification statut;

    @Column
    private String commentaireAdmin;

    @Column(nullable = false)
    private LocalDateTime dateDemande;

    @Column
    private LocalDateTime dateTraitement;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "agriculteur_id", nullable = false)
    private Utilisateur agriculteur;

    @PrePersist
    public void prePersist() {
        this.dateDemande = LocalDateTime.now();
        if (this.statut == null) this.statut = StatutCertification.EN_ATTENTE;
    }
}