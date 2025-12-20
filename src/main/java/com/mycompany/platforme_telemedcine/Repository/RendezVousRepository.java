package com.mycompany.platforme_telemedcine.Repository;

import com.mycompany.platforme_telemedcine.Models.Medecin;
import com.mycompany.platforme_telemedcine.Models.RendezVous;
import com.mycompany.platforme_telemedcine.Models.StatusRendezVous;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface RendezVousRepository extends JpaRepository<RendezVous, Long> {

    RendezVous findRendezVousById(Long id);

    RendezVous findRendezVousByDate(LocalDate date);

    RendezVous findByMedecin(Medecin medecin);

    List<RendezVous> findByPatientId(Long patientId);

    List<RendezVous> findByMedecinId(Long medecinId);

    // ✅ KPI RDV cette semaine
    long countByDateBetween(LocalDate start, LocalDate end);

    // ✅ Nombre de médecins occupés aujourd’hui (au moins 1 RDV)
    @Query("SELECT COUNT(DISTINCT r.medecin.id) FROM RendezVous r WHERE r.date = :date AND r.medecin IS NOT NULL")
    long countDistinctMedecinsByDate(@Param("date") LocalDate date);

    // ✅ Nombre RDV aujourd’hui hors annulés (si besoin)
    long countByDateAndStatusNot(LocalDate date, StatusRendezVous status);

    long countByMedecinIdAndDate(Long medecinId, LocalDate date);
}
