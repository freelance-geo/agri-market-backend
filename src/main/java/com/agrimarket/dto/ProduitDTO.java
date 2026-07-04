package com.agrimarket.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import lombok.Data;

import java.math.BigDecimal;

public class ProduitDTO {

    @Data
    public static class Request {
        @NotBlank private String nom;
        private String description;
        @Positive private BigDecimal prix;
        @Positive private Double quantiteDisponible;
        private String unite;
        private String categorie;
        private String imageUrl;
    }

    @Data
    public static class Response {
        private Long id;
        private String nom;
        private String description;
        private BigDecimal prix;
        private Double quantiteDisponible;
        private String unite;
        private String categorie;
        private String imageUrl;
        private Boolean disponible;
        private Long agriculteurId;
        private String nomAgriculteur;
    }
}
