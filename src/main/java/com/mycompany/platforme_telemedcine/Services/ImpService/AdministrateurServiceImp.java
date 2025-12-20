package com.mycompany.platforme_telemedcine.Services.ImpService;

import com.mycompany.platforme_telemedcine.Models.Administrateur;
import com.mycompany.platforme_telemedcine.Repository.AdministrateurRepository;
import com.mycompany.platforme_telemedcine.Repository.ConsultationRepository;
import com.mycompany.platforme_telemedcine.Repository.MedecinRepository;
import com.mycompany.platforme_telemedcine.Repository.PatientRepository;
import com.mycompany.platforme_telemedcine.Repository.RendezVousRepository;
import com.mycompany.platforme_telemedcine.Services.AdministrateurService;
import com.mycompany.platforme_telemedcine.dto.AdminDashboardResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;
import java.util.Optional;

@Service
public class AdministrateurServiceImp implements AdministrateurService {

    @Autowired
    private AdministrateurRepository administrateurRepository;

    @Autowired
    private PatientRepository patientRepository;

    @Autowired
    private MedecinRepository medecinRepository;

    @Autowired
    private RendezVousRepository rendezVousRepository;

    @Autowired
    private ConsultationRepository consultationRepository;

    // ===================== CRUD =====================

    @Override
    public Administrateur createAdministrateur(Administrateur administrateur) {
        return administrateurRepository.save(administrateur);
    }

    @Override
    public Administrateur updateAdministrateur(Administrateur administrateur) {
        return administrateurRepository.save(administrateur);
    }

    @Override
    public Administrateur getAdministrateurById(Long id) {
        Optional<Administrateur> admin = administrateurRepository.findById(id);
        return admin.orElse(null);
    }

    @Override
    public void deleteAdministrateurById(Long id) {
        administrateurRepository.deleteById(id);
    }

    @Override
    public Administrateur getAdminByEmail(String email) {
        return administrateurRepository.findByEmail(email);
    }

    // ===================== DASHBOARD (DB) =====================

    @Override
    public AdminDashboardResponse getAdminDashboard() {

        AdminDashboardResponse dashboard = new AdminDashboardResponse();

        // --- Semaine courante (LocalDate)
        LocalDate today = LocalDate.now();
        LocalDate monday = today.with(DayOfWeek.MONDAY);
        LocalDate sunday = monday.plusDays(6);

        // --- Bornes en Date pour Consultation (car Consultation.date est Date chez toi)
        ZoneId zone = ZoneId.systemDefault();
        Date weekStartDate = Date.from(monday.atStartOfDay(zone).toInstant());
        Date weekEndDate = Date.from(sunday.atTime(23, 59, 59).atZone(zone).toInstant());

        // ===== KPI DB =====
        long patientsActifs = patientRepository.count();
        long rdvCetteSemaine = rendezVousRepository.countByDateBetween(monday, sunday);
        long consultationsCetteSemaine = consultationRepository.countByDateBetween(weekStartDate, weekEndDate);

        double tauxPresence = 0.0;
        if (rdvCetteSemaine > 0) {
            tauxPresence = (consultationsCetteSemaine * 100.0) / rdvCetteSemaine;
            if (tauxPresence > 100.0) tauxPresence = 100.0;
        }

        // ===== Disponibilité médecins (DB) وفق بياناتك (7/7، toute la semaine، ...)
        long totalMedecins = medecinRepository.count();
        long medecinsDisponibles = medecinRepository.countMedecinsDisponibles();

        int disponibiliteMedecins = 0;
        if (totalMedecins > 0) {
            disponibiliteMedecins = (int) ((medecinsDisponibles * 100.0) / totalMedecins);
        }

        // satisfaction غير موجودة حاليا => 0.0 (frontend يظهر —)
        dashboard.headerBadges = new AdminDashboardResponse.HeaderBadges(disponibiliteMedecins, 0.0);

        // ===== deltas (DB) مقارنة بالأسبوع السابق =====
        LocalDate prevMon = monday.minusWeeks(1);
        LocalDate prevSun = sunday.minusWeeks(1);
        Date prevStart = Date.from(prevMon.atStartOfDay(zone).toInstant());
        Date prevEnd = Date.from(prevSun.atTime(23, 59, 59).atZone(zone).toInstant());

        long rdvPrev = rendezVousRepository.countByDateBetween(prevMon, prevSun);
        long consultPrev = consultationRepository.countByDateBetween(prevStart, prevEnd);

        String deltaPatients = "0%"; // بدون createdAt ما نجموش نحسبوها صح
        String deltaRdv = percentDelta(rdvPrev, rdvCetteSemaine);

        long prevPresenceRounded = (rdvPrev == 0) ? 0 : Math.round((consultPrev * 100.0) / rdvPrev);
        long curPresenceRounded = (rdvCetteSemaine == 0) ? 0 : Math.round((consultationsCetteSemaine * 100.0) / rdvCetteSemaine);
        String deltaPresence = percentDelta(prevPresenceRounded, curPresenceRounded);

        // Temps moyen غير موجود بدون champ durée
        String tempsMoyen = "—";
        String deltaTemps = "0%";

        dashboard.kpis = List.of(
                new AdminDashboardResponse.Kpi("Patients actifs", String.valueOf(patientsActifs), deltaPatients, "success"),
                new AdminDashboardResponse.Kpi("Rendez-vous cette semaine", String.valueOf(rdvCetteSemaine), deltaRdv, "success"),
                new AdminDashboardResponse.Kpi("Taux de présence", String.format("%.0f%%", tauxPresence), deltaPresence, "success"),
                new AdminDashboardResponse.Kpi("Temps moyen de prise en charge", tempsMoyen, deltaTemps, "warning")
        );

        // Alerts (à rendre DB plus tard si tu veux: paiements, tickets, dossiers)
        dashboard.alerts = List.of(
                new AdminDashboardResponse.Alert("Tickets support ouverts", 0),
                new AdminDashboardResponse.Alert("Paiements en attente", 0),
                new AdminDashboardResponse.Alert("Dossiers incomplets", 0)
        );

        dashboard.upcoming = List.of(
                new AdminDashboardResponse.UpcomingEvent("Staff médical", "11:00", "Coordination hebdo", "Réunion"),
                new AdminDashboardResponse.UpcomingEvent("Audit qualité", "14:30", "Dossiers urgents", "Qualité"),
                new AdminDashboardResponse.UpcomingEvent("Sync produit", "16:00", "Roadmap Q1", "Produit")
        );

        dashboard.performers = List.of(
                new AdminDashboardResponse.Performer("—", "—", 0),
                new AdminDashboardResponse.Performer("—", "—", 0),
                new AdminDashboardResponse.Performer("—", "—", 0)
        );

        dashboard.quickTasks = List.of(
                "Valider les ordonnances en attente",
                "Exporter le rapport hebdomadaire",
                "Envoyer un rappel de paiement aux patients",
                "Synchroniser les plannings des médecins"
        );

        return dashboard;
    }

    private String percentDelta(long prev, long cur) {
        if (prev == 0 && cur == 0) return "0%";
        if (prev == 0) return "+100%";
        double d = ((cur - prev) * 100.0) / prev;
        return String.format("%+.0f%%", d);
    }
}
