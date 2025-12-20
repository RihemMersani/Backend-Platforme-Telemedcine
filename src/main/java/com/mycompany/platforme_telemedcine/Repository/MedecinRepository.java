package com.mycompany.platforme_telemedcine.Repository;

import com.mycompany.platforme_telemedcine.Models.Medecin;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface MedecinRepository extends JpaRepository<Medecin, Long> {

    // ✅ utilisé par MedecinServiceImp.getMedecinByEmail(...)
    Medecin findMedecinByEmail(String email);

    // ✅ utilisé par Admin dashboard: disponibilité (7/7, toute la semaine, etc.)
    @Query("""
        SELECT COUNT(m)
        FROM Medecin m
        WHERE m.disponibilite IS NOT NULL
          AND TRIM(m.disponibilite) <> ''
    """)
    long countMedecinsDisponibles();
}
