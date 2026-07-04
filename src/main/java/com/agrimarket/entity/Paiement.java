package com.agrimarket.entity;

import com.agrimarket.enums.MethodePaiement;
import com.agrimarket.enums.StatutPaiement;
import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "paiements")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Paiement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private BigDecimal montant;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private MethodePaiement methode;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatutPaiement statut;

    @Column
    private String numeroPaiement; // numéro Orange Money ou Mobile Money

    @Column
    private String reference; // référence de la transaction

    @Column(nullable = false)
    private LocalDateTime datePaiement;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "commande_id", nullable = false)
    private Commande commande;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "consommateur_id", nullable = false)
    private Utilisateur consommateur;

    @PrePersist
    public void prePersist() {
        this.datePaiement = LocalDateTime.now();
        if (this.statut == null) this.statut = StatutPaiement.EN_ATTENTE;
    }
}