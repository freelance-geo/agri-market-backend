package com.agrimarket.repository;

import com.agrimarket.entity.Produit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProduitRepository extends JpaRepository<Produit, Long> {
    List<Produit> findByAgriculteurId(Long agriculteurId);
    List<Produit> findByDisponibleTrue();
    List<Produit> findByCategorieIgnoreCase(String categorie);
    List<Produit> findByNomContainingIgnoreCase(String nom);
}
