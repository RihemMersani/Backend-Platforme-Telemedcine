package com.mycompany.platforme_telemedcine.Repository;

import com.mycompany.platforme_telemedcine.Models.Paiement;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.List;

@Repository
public interface PaiementRepository extends JpaRepository<Paiement, Long> {

    // ex: "PAID"
    long countByStatusIgnoreCase(String status);

    // datePaiement est bien dans ton entity Paiement (java.util.Date)
    List<Paiement> findByDatePaiementBetween(Date start, Date end);
}
