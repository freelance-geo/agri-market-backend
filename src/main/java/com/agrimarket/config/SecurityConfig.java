package com.agrimarket.config;

import com.agrimarket.repository.UtilisateurRepository;
import com.agrimarket.security.JwtAuthFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    private final JwtAuthFilter jwtAuthFilter;
    private final UtilisateurRepository utilisateurRepository;

    public SecurityConfig(JwtAuthFilter jwtAuthFilter,
                          UtilisateurRepository utilisateurRepository) {
        this.jwtAuthFilter = jwtAuthFilter;
        this.utilisateurRepository = utilisateurRepository;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public UserDetailsService userDetailsService() {
        return email -> utilisateurRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("Utilisateur non trouvé : " + email));
    }

    @Bean
    public AuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
        provider.setUserDetailsService(userDetailsService());
        provider.setPasswordEncoder(passwordEncoder());
        return provider;
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(AbstractHttpConfigurer::disable)
                .formLogin(AbstractHttpConfigurer::disable)
                .httpBasic(AbstractHttpConfigurer::disable)
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/api/auth/**").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/produits/**").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/produits/**").hasRole("AGRICULTEUR")
                        .requestMatchers(HttpMethod.PUT, "/api/produits/**").hasRole("AGRICULTEUR")
                        .requestMatchers(HttpMethod.DELETE, "/api/produits/**").hasRole("AGRICULTEUR")
                        .requestMatchers("/api/commandes/**").hasRole("CONSOMMATEUR")
                        .requestMatchers(HttpMethod.POST, "/api/certifications/**").hasRole("AGRICULTEUR")
                        .requestMatchers(HttpMethod.GET, "/api/certifications/mes-demandes").hasRole("AGRICULTEUR")
                        .requestMatchers(HttpMethod.GET, "/api/certifications/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/api/certifications/**").hasRole("ADMIN")
                        // Paiements
                        .requestMatchers(HttpMethod.POST, "/api/paiements/**").hasAnyRole("CONSOMMATEUR")
                        .requestMatchers(HttpMethod.GET, "/api/paiements/mon-historique").hasRole("CONSOMMATEUR")
                        .requestMatchers(HttpMethod.GET, "/api/paiements/**").hasRole("ADMIN")
                        .anyRequest().authenticated()
                )
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authenticationProvider(authenticationProvider())
                .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}