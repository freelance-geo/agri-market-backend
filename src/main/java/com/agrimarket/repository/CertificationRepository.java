package com.agrimarket.repository;

import com.agrimarket.entity.Certification;
import com.agrimarket.enums.StatutCertification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface CertificationRepository extends JpaRepository<Certification, Long> {
    List<Certification> findByAgriculteurId(Long agriculteurId);
    List<Certification> findByStatut(StatutCertification statut);
    Optional<Certification> findByAgriculteurIdAndStatut(Long agriculteurId, StatutCertification statut);
}