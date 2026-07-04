package com.agrimarket.dto;

import com.agrimarket.enums.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

public class AuthDTO {

    @Data
    public static class InscriptionRequest {
        @NotBlank private String nom;
        @NotBlank private String prenom;
        @Email @NotBlank private String email;
        @NotBlank private String motDePasse;
        private String telephone;
        private String adresse;
        @NotNull private Role role;
    }

    @Data
    public static class ConnexionRequest {
        @Email @NotBlank private String email;
        @NotBlank private String motDePasse;
    }

    @Data
    public static class AuthResponse {
        private String token;
        private String email;
        private String nom;
        private String prenom;
        private String role;

        public AuthResponse(String token, String email, String nom, String prenom, String role) {
            this.token = token;
            this.email = email;
            this.nom = nom;
            this.prenom = prenom;
            this.role = role;
        }
    }
}
