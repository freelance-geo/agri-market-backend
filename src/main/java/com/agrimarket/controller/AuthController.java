package com.agrimarket.controller;

import com.agrimarket.dto.AuthDTO;
import com.agrimarket.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class AuthController {

    private final AuthService authService;

    @PostMapping("/inscription")
    public ResponseEntity<AuthDTO.AuthResponse> inscrire(@Valid @RequestBody AuthDTO.InscriptionRequest request) {
        return ResponseEntity.ok(authService.inscrire(request));
    }

    @PostMapping("/connexion")
    public ResponseEntity<AuthDTO.AuthResponse> connecter(@Valid @RequestBody AuthDTO.ConnexionRequest request) {
        return ResponseEntity.ok(authService.connecter(request));
    }
}
