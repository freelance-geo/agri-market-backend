package com.agrimarket.dto;

import com.agrimarket.enums.StatutCertification;
import lombok.Data;
import java.time.LocalDateTime;

public class CertificationDTO {

    @Data
    public static class Request {
        private String description;
        private String documentUrl;
    }

    @Data
    public static class DecisionRequest {
        private StatutCertification statut; // APPROUVEE ou REJETEE
        private String commentaireAdmin;
    }

    @Data
    public static class Response {
        private Long id;
        private String description;
        private String documentUrl;
        private StatutCertification statut;
        private String commentaireAdmin;
        private LocalDateTime dateDemande;
        private LocalDateTime dateTraitement;
        private Long agriculteurId;
        private String nomAgriculteur;
    }
}