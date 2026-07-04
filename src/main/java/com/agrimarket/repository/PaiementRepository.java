package com.agrimarket.repository;

import com.agrimarket.entity.Paiement;
import com.agrimarket.enums.StatutPaiement;
import com.agrimarket.enums.MethodePaiement;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface PaiementRepository extends JpaRepository<Paiement, Long> {
    List<Paiement> findByConsommateurId(Long consommateurId);
    List<Paiement> findByCommandeId(Long commandeId);
    List<Paiement> findByStatut(StatutPaiement statut);
    List<Paiement> findByMethode(MethodePaiement methode);
    Optional<Paiement> findByReference(String reference);
}
