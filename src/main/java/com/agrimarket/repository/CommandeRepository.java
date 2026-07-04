package com.agrimarket.repository;

import com.agrimarket.entity.Commande;
import com.agrimarket.enums.StatutCommande;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CommandeRepository extends JpaRepository<Commande, Long> {
    List<Commande> findByConsommateurId(Long consommateurId);
    List<Commande> findByStatut(StatutCommande statut);
    List<Commande> findByConsommateurIdAndStatut(Long consommateurId, StatutCommande statut);
}
