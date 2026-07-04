package com.agrimarket.dto;

import com.agrimarket.enums.StatutCommande;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Positive;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public class CommandeDTO {

    @Data
    public static class LigneRequest {
        private Long produitId;
        @Positive private Double quantite;
    }

    @Data
    public static class Request {
        @NotEmpty private List<LigneRequest> lignes;
        private String adresseLivraison;
    }

    @Data
    public static class LigneResponse {
        private Long produitId;
        private String nomProduit;
        private Double quantite;
        private BigDecimal prixUnitaire;
        private BigDecimal sousTotal;
    }

    @Data
    public static class Response {
        private Long id;
        private LocalDateTime dateCommande;
        private StatutCommande statut;
        private BigDecimal montantTotal;
        private String adresseLivraison;
        private String nomConsommateur;
        private List<LigneResponse> lignes;
    }
}
