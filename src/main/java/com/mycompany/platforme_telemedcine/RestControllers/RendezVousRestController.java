package com.mycompany.platforme_telemedcine.RestControllers;

import com.mycompany.platforme_telemedcine.Models.*;
import com.mycompany.platforme_telemedcine.Services.ConsultationService;
import com.mycompany.platforme_telemedcine.Services.MedecinService;
import com.mycompany.platforme_telemedcine.Services.PatientService;
import com.mycompany.platforme_telemedcine.Services.RendezVousService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/rendezvous")
public class RendezVousRestController {

    @Autowired
    private RendezVousService rendezVousService;

    @Autowired
    private PatientService patientService;

    @Autowired
    private MedecinService medecinService;

    @Autowired
    private ConsultationService consultationService;

    @Autowired
    private NotificationController notificationController;

    // =========================
    // PATIENT: Create RDV
    // =========================
    @PostMapping("/add/{patientId}/{medecinId}")
    public ResponseEntity<RendezVous> addRendezVous(
            @RequestBody RendezVous rendezVous,
            @PathVariable Long patientId,
            @PathVariable Long medecinId) {

        if (rendezVous.getDate() == null) {
            return ResponseEntity.badRequest().build();
        }

        try {
            Patient patient = patientService.getPatientById(patientId);
            Medecin medecin = medecinService.getMedecinById(medecinId);

            if (patient == null || medecin == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
            }

            rendezVous.setPatient(patient);
            rendezVous.setMedecin(medecin);

            RendezVous saved = rendezVousService.createRendezvous(rendezVous);

            String message = "Nouveau rendez-vous demandé par " + patient.getName();
            System.out.println("Rendez-vous créé - Patient: " + patient.getName() + " (ID: " + patientId + ")");
            System.out.println("Médecin ID: " + medecinId);
            System.out.println("Envoi de notification...");
            notificationController.sendNotificationToMedecin(medecinId, message);

            return new ResponseEntity<>(saved, HttpStatus.CREATED);

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    // =========================
    // (OPTIONNEL) RDV avec Consultation existante
    // =========================
    @PostMapping("/add2/{patientId}/{medecinId}/{consultationId}")
    public ResponseEntity<RendezVous> addRendezVousWithConsultation(
            @RequestBody RendezVous rendezVous,
            @PathVariable Long consultationId,
            @PathVariable Long patientId,
            @PathVariable Long medecinId) {

        try {
            Patient patient = patientService.getPatientById(patientId);
            Medecin medecin = medecinService.getMedecinById(medecinId);
            Consultation consultation = consultationService.getConsultationById(consultationId);

            if (patient == null || medecin == null || consultation == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
            }

            rendezVous.setConsultation(consultation);
            rendezVous.setPatient(patient);
            rendezVous.setMedecin(medecin);

            RendezVous saved = rendezVousService.createRendezvous(rendezVous);

            String message = "Nouveau rendez-vous avec consultation demandé par " + patient.getName();
            notificationController.sendNotificationToMedecin(medecinId, message);

            return new ResponseEntity<>(saved, HttpStatus.CREATED);

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    // =========================
    // LIST / GET
    // =========================
    @GetMapping
    public ResponseEntity<List<RendezVous>> getAllRendezVous() {
        List<RendezVous> rendezVousList = rendezVousService.getAllRendezVous();
        if (rendezVousList.isEmpty()) {
            return new ResponseEntity<>(HttpStatus.NO_CONTENT);
        }
        return new ResponseEntity<>(rendezVousList, HttpStatus.OK);
    }

    @GetMapping("/patient/{patientId}")
    public ResponseEntity<List<RendezVous>> getByPatient(@PathVariable Long patientId) {
        List<RendezVous> list = rendezVousService.getByPatient(patientId);
        return list.isEmpty()
                ? new ResponseEntity<>(HttpStatus.NO_CONTENT)
                : new ResponseEntity<>(list, HttpStatus.OK);
    }

    @GetMapping("/{id}")
    public ResponseEntity<RendezVous> getRendezVousById(@PathVariable Long id) {
        RendezVous rendezVous = rendezVousService.getRendezVousById(id);
        if (rendezVous != null) {
            return new ResponseEntity<>(rendezVous, HttpStatus.OK);
        } else {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }

    @GetMapping("/medecin/{medecinId}")
    public ResponseEntity<List<RendezVous>> getRDVsByMedecin(@PathVariable Long medecinId) {
        try {
            System.out.println("Fetching RDVs for medecin ID: " + medecinId);
            List<RendezVous> rdvs = rendezVousService.getRendezVousByMedecinId(medecinId);
            System.out.println("Found " + rdvs.size() + " RDVs for medecin " + medecinId);

            for (RendezVous rdv : rdvs) {
                System.out.println("RDV ID: " + rdv.getId() +
                        ", Patient: " + (rdv.getPatient() != null ? rdv.getPatient().getName() : "null") +
                        ", Date: " + rdv.getDate() +
                        ", Status: " + rdv.getStatus());
            }

            return ResponseEntity.ok(rdvs);
        } catch (Exception e) {
            System.err.println("Error fetching RDVs for medecin " + medecinId + ": " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    // ============================================================
    // ✅ FIX 1: endpoint simple /status (pour corriger ton 404)
    // PATCH /api/rendezvous/{id}/status
    // Body: { "status": "APPROVED" }
    // ============================================================
    @PatchMapping("/{id}/status")
    public ResponseEntity<?> updateStatusSimple(
            @PathVariable Long id,
            @RequestBody Map<String, String> body
    ) {
        try {
            String statusString = body.get("status");
            if (statusString == null || statusString.isBlank()) {
                return new ResponseEntity<>("Missing status", HttpStatus.BAD_REQUEST);
            }

            StatusRendezVous newStatus = StatusRendezVous.valueOf(statusString.toUpperCase());

            RendezVous rdv = rendezVousService.getRendezVousById(id);
            if (rdv == null) {
                return new ResponseEntity<>("Rendez-vous not found", HttpStatus.NOT_FOUND);
            }

            rdv.setStatus(newStatus);
            RendezVous updated = rendezVousService.createRendezvous(rdv);
            return new ResponseEntity<>(updated, HttpStatus.OK);

        } catch (IllegalArgumentException e) {
            return new ResponseEntity<>("Invalid status value", HttpStatus.BAD_REQUEST);
        } catch (Exception e) {
            e.printStackTrace();
            return new ResponseEntity<>("Server error", HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    // ============================================================
    // ✅ FIX 2: endpoint simple PATCH /{id}
    // PATCH /api/rendezvous/{id}
    // Body: { "status": "APPROVED" }
    // ============================================================
    @PatchMapping("/{id}")
    public ResponseEntity<?> updateStatusPatchId(
            @PathVariable Long id,
            @RequestBody Map<String, String> body
    ) {
        // On accepte que PATCH /{id} serve aussi pour le status
        return updateStatusSimple(id, body);
    }

    // =========================
    // MEDECIN: Update Status (Confirm/Refuse)
    // PATCH /api/rendezvous/{id}/status/medecin/{medecinId}
    // =========================
    @PatchMapping("/{id}/status/medecin/{medecinId}")
    public ResponseEntity<RendezVous> updateStatusByMedecin(
            @PathVariable Long id,
            @PathVariable Long medecinId,
            @RequestBody Map<String, String> body) {

        try {
            String statusString = body.get("status");
            if (statusString == null || statusString.isBlank()) {
                return ResponseEntity.badRequest().build();
            }

            StatusRendezVous newStatus = StatusRendezVous.valueOf(statusString.toUpperCase());

            RendezVous rdv = rendezVousService.getRendezVousById(id);
            if (rdv == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
            }

            if (rdv.getMedecin() == null || rdv.getMedecin().getId() == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
            }

            // ✅ Empêche un autre médecin de confirmer un RDV qui n'est pas le sien
            if (!rdv.getMedecin().getId().equals(medecinId)) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
            }

            rdv.setStatus(newStatus);
            RendezVous updated = rendezVousService.createRendezvous(rdv);

            if (newStatus == StatusRendezVous.APPROVED) {
                try {
                    Long patientId = rdv.getPatient() != null ? rdv.getPatient().getId() : null;
                    if (patientId != null) {
                        medecinService.addPatientToMedecin(medecinId, patientId);
                        System.out.println("Patient " + patientId + " added to medecin " + medecinId);
                    }
                } catch (Exception e) {
                    System.err.println("Could not add patient to medecin list: " + e.getMessage());
                }
            }

            return ResponseEntity.ok(updated);

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    // =========================
    // MEDECIN: Update RDV (optionnel)
    // PUT /api/rendezvous/{id}/medecin/{medecinId}
    // =========================
    @PutMapping("/{id}/medecin/{medecinId}")
    public ResponseEntity<?> updateRendezVousByMedecin(
            @PathVariable Long id,
            @PathVariable Long medecinId,
            @RequestBody RendezVous updatedData) {

        try {
            RendezVous rdv = rendezVousService.getRendezVousById(id);

            if (rdv == null) {
                return new ResponseEntity<>("Rendez-vous not found", HttpStatus.NOT_FOUND);
            }

            if (rdv.getMedecin() == null || rdv.getMedecin().getId() == null) {
                return new ResponseEntity<>("Rendez-vous has no medecin", HttpStatus.BAD_REQUEST);
            }

            if (!rdv.getMedecin().getId().equals(medecinId)) {
                return new ResponseEntity<>("Forbidden", HttpStatus.FORBIDDEN);
            }

            if (updatedData.getDate() != null) rdv.setDate(updatedData.getDate());
            if (updatedData.getTime() != null) rdv.setTime(updatedData.getTime());
            if (updatedData.getDescription() != null) rdv.setDescription(updatedData.getDescription());

            RendezVous saved = rendezVousService.createRendezvous(rdv);
            return new ResponseEntity<>(saved, HttpStatus.OK);

        } catch (Exception e) {
            e.printStackTrace();
            return new ResponseEntity<>("Error updating RDV", HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    // =========================
    // MEDECIN: Delete RDV (optionnel)
    // DELETE /api/rendezvous/{id}/medecin/{medecinId}
    // =========================
    @DeleteMapping("/{id}/medecin/{medecinId}")
    public ResponseEntity<HttpStatus> deleteRendezVousByMedecin(
            @PathVariable Long id,
            @PathVariable Long medecinId) {

        try {
            RendezVous rdv = rendezVousService.getRendezVousById(id);

            if (rdv == null) {
                return new ResponseEntity<>(HttpStatus.NOT_FOUND);
            }

            if (rdv.getMedecin() == null || rdv.getMedecin().getId() == null) {
                return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
            }

            if (!rdv.getMedecin().getId().equals(medecinId)) {
                return new ResponseEntity<>(HttpStatus.FORBIDDEN);
            }

            rendezVousService.deleteRendezVous(id);
            return new ResponseEntity<>(HttpStatus.NO_CONTENT);

        } catch (Exception e) {
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}
