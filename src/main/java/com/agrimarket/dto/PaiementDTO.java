package com.agrimarket.dto;

import com.agrimarket.enums.MethodePaiement;
import com.agrimarket.enums.StatutPaiement;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public class PaiementDTO {

    @Data
    public static class Request {
        @NotNull
        private Long commandeId;

        @NotNull
        private MethodePaiement methode; // ORANGE_MONEY ou MOBILE_MONEY

        @NotNull
        private String numeroPaiement; // numéro de téléphone
    }

    @Data
    public static class Response {
        private Long id;
        private BigDecimal montant;
        private MethodePaiement methode;
        private StatutPaiement statut;
        private String numeroPaiement;
        private String reference;
        private LocalDateTime datePaiement;
        private Long commandeId;
        private String nomConsommateur;
    }
}
