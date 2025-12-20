package com.mycompany.platforme_telemedcine.RestControllers;

import com.mycompany.platforme_telemedcine.Models.DossierMedical;
import com.mycompany.platforme_telemedcine.Models.Patient;
import com.mycompany.platforme_telemedcine.Services.ImpService.DossierMedicalServiceImp;
import com.mycompany.platforme_telemedcine.Services.ImpService.PatientServiceImp;
import com.mycompany.platforme_telemedcine.dto.DossierMedicalRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/dossier-medical")
@CrossOrigin(origins = "http://localhost:3000") // si Vite => 5173
public class DossierMedicalController {

    @Autowired
    private DossierMedicalServiceImp dossierMedicalService;

    @Autowired
    private PatientServiceImp patientService;

    // ✅ PATIENT: charger la liste (DTO)
    @GetMapping("/patient/{patientId}")
    public ResponseEntity<?> getDossiersByPatient(@PathVariable Long patientId) {
        try {
            return ResponseEntity.ok(dossierMedicalService.getDossiersByPatientDTO(patientId));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
        }
    }

    // ✅ PATIENT: créer dossier (stocke réellement)
    @PostMapping
    public ResponseEntity<?> createDossier(@RequestBody DossierMedicalRequest req) {
        try {
            if (req.getPatientId() == null) {
                return ResponseEntity.badRequest().body("patientId est obligatoire");
            }

            Patient patient = patientService.getPatientById(req.getPatientId());
            if (patient == null) {
                return ResponseEntity.badRequest().body("Patient non trouvé: " + req.getPatientId());
            }

            DossierMedical dossier = new DossierMedical();
            dossier.setPatient(patient);

            dossier.setMedecin(req.getMedecin());
            dossier.setType(req.getType());
            dossier.setNotes(req.getNotes());

            LocalDate d = (req.getDate() != null) ? req.getDate() : LocalDate.now();
            dossier.setDate(d);

            // ✅ title obligatoire (généré auto, UI inchangée)
            String safeType = (req.getType() != null && !req.getType().isBlank()) ? req.getType() : "Dossier";
            dossier.setTitle("Dossier - " + safeType + " - " + d);

            dossier.setDescription(req.getNotes());

            DossierMedical saved = dossierMedicalService.save(dossier);
            return ResponseEntity.status(HttpStatus.CREATED).body(saved);

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
        }
    }

    // ✅ PATIENT: modifier dossier
    @PutMapping("/{id}")
    public ResponseEntity<?> updateDossier(@PathVariable Long id, @RequestBody DossierMedicalRequest req) {
        try {
            DossierMedical existing = dossierMedicalService.getDossierMedicalById(id);
            if (existing == null) return ResponseEntity.notFound().build();

            if (req.getMedecin() != null) existing.setMedecin(req.getMedecin());
            if (req.getType() != null) existing.setType(req.getType());
            if (req.getNotes() != null) {
                existing.setNotes(req.getNotes());
                existing.setDescription(req.getNotes());
            }
            if (req.getDate() != null) existing.setDate(req.getDate());

            // ✅ garder title non vide
            if (existing.getTitle() == null || existing.getTitle().isBlank()) {
                String safeType = (existing.getType() != null && !existing.getType().isBlank()) ? existing.getType() : "Dossier";
                LocalDate d = existing.getDate() != null ? existing.getDate() : LocalDate.now();
                existing.setTitle("Dossier - " + safeType + " - " + d);
            }

            DossierMedical saved = dossierMedicalService.save(existing);
            return ResponseEntity.ok(saved);

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
        }
    }
}
