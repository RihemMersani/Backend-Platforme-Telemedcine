package com.mycompany.platforme_telemedcine.RestControllers;

import com.mycompany.platforme_telemedcine.Models.DossierMedical;
import com.mycompany.platforme_telemedcine.Models.Patient;
import com.mycompany.platforme_telemedcine.Services.ImpService.DossierMedicalServiceImp;
import com.mycompany.platforme_telemedcine.Services.ImpService.PatientServiceImp;
import com.mycompany.platforme_telemedcine.dto.DossierMedicalRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/dossier-medical")
public class DossierMedicalController {

    @Autowired
    private DossierMedicalServiceImp dossierMedicalService;

    @Autowired
    private PatientServiceImp patientService;

    // ✅ NOUVEAU: récupérer tous les dossiers (pour remplir le tableau React)
    @GetMapping
    public ResponseEntity<List<DossierMedical>> getAllDossiers() {
        try {
            List<DossierMedical> dossiers = dossierMedicalService.getAllDossiers();
            return ResponseEntity.ok(dossiers);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    // ✅ NOUVEAU: créer un dossier sans fichier (via formulaire React)
    @PostMapping
    public ResponseEntity<?> createDossier(@RequestBody DossierMedicalRequest req) {
        try {
            if (req.getPatientId() == null) {
                return ResponseEntity.badRequest().body("patientId est obligatoire");
            }

            Patient patient = patientService.getPatientById(req.getPatientId());
            if (patient == null) {
                return ResponseEntity.badRequest().body("Patient non trouvé");
            }

            DossierMedical dossier = new DossierMedical();

            // ⚠️ adapte ces setters selon ton entity réelle si noms différents
            dossier.setPatient(patient);
            dossier.setMedecin(req.getMedecin());
            dossier.setType(req.getType());
            dossier.setNotes(req.getNotes());

            LocalDate date = (req.getDate() != null) ? req.getDate() : LocalDate.now();
            dossier.setDate(date);

            DossierMedical saved = dossierMedicalService.save(dossier);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Dossier créé avec succès");
            response.put("dossier", saved);

            return ResponseEntity.status(HttpStatus.CREATED).body(response);

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Erreur: " + e.getMessage());
        }
    }

    // ✅ NOUVEAU: modifier un dossier (bouton Modifier)
    @PutMapping("/{id}")
    public ResponseEntity<?> updateDossier(@PathVariable Long id, @RequestBody DossierMedicalRequest req) {
        try {
            DossierMedical existing = dossierMedicalService.getDossierMedicalById(id);
            if (existing == null) return ResponseEntity.notFound().build();

            // ⚠️ adapte selon ton entity réelle si noms différents
            if (req.getMedecin() != null) existing.setMedecin(req.getMedecin());
            if (req.getType() != null) existing.setType(req.getType());
            if (req.getNotes() != null) existing.setNotes(req.getNotes());
            if (req.getDate() != null) existing.setDate(req.getDate());

            DossierMedical saved = dossierMedicalService.save(existing);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Dossier modifié avec succès");
            response.put("dossier", saved);

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Erreur: " + e.getMessage());
        }
    }

    // ✅ EXISTANT
    @GetMapping("/patient/{patientId}")
    public ResponseEntity<List<DossierMedical>> getDossiersByPatient(@PathVariable Long patientId) {
        try {
            List<DossierMedical> dossiers = dossierMedicalService.getDossiersByPatientId(patientId);
            return ResponseEntity.ok(dossiers);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    // ✅ EXISTANT
    @GetMapping("/{id}")
    public ResponseEntity<DossierMedical> getDossierMedical(@PathVariable Long id) {
        try {
            DossierMedical dossier = dossierMedicalService.getDossierMedicalById(id);
            if (dossier != null) {
                return ResponseEntity.ok(dossier);
            } else {
                return ResponseEntity.notFound().build();
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    // ✅ EXISTANT (Upload fichier)
    @PostMapping("/upload")
    public ResponseEntity<?> uploadDocument(
            @RequestParam("patientId") Long patientId,
            @RequestParam("file") MultipartFile file,
            @RequestParam("title") String title,
            @RequestParam(value = "description", required = false) String description) {

        try {
            Patient patient = patientService.getPatientById(patientId);
            if (patient == null) {
                return ResponseEntity.badRequest().body("Patient non trouvé");
            }

            if (file.isEmpty()) {
                return ResponseEntity.badRequest().body("Fichier vide");
            }

            DossierMedical dossier = dossierMedicalService.uploadDocumentMedical(
                    patient, file, title, description);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Document uploadé avec succès");
            response.put("dossier", dossier);

            return ResponseEntity.ok(response);

        } catch (IOException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Erreur d'upload: " + e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Erreur: " + e.getMessage());
        }
    }

    // ✅ EXISTANT (Download)
    @GetMapping("/files/{filename}")
    public ResponseEntity<byte[]> downloadFile(@PathVariable String filename) {
        try {
            System.out.println("Download request for file: " + filename);

            byte[] fileContent = dossierMedicalService.getDocumentFile(filename);

            if (fileContent == null || fileContent.length == 0) {
                System.out.println("File not found or empty: " + filename);
                return ResponseEntity.notFound().build();
            }

            System.out.println("File found, size: " + fileContent.length + " bytes");

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
            headers.setContentDispositionFormData("attachment", filename);
            headers.setContentLength(fileContent.length);

            return new ResponseEntity<>(fileContent, headers, HttpStatus.OK);

        } catch (IOException e) {
            System.out.println("Error downloading file: " + e.getMessage());
            return ResponseEntity.notFound().build();
        }
    }

    // ✅ EXISTANT (Delete)
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteDossierMedical(@PathVariable Long id) {
        try {
            dossierMedicalService.deleteDossierMedical(id);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Document supprimé avec succès");

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Erreur lors de la suppression: " + e.getMessage());
        }
    }

    // ✅ EXISTANT (Count)
    @GetMapping("/patient/{patientId}/count")
    public ResponseEntity<Long> getDocumentCount(@PathVariable Long patientId) {
        try {
            long count = dossierMedicalService.getDocumentCountByPatient(patientId);
            return ResponseEntity.ok(count);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
}
