package com.mycompany.platforme_telemedcine.RestControllers;

import com.mycompany.platforme_telemedcine.Models.Paiement;
import com.mycompany.platforme_telemedcine.Models.Patient;
import com.mycompany.platforme_telemedcine.Models.RapportFinancier;
import com.mycompany.platforme_telemedcine.Services.PaiementService;
import com.mycompany.platforme_telemedcine.Services.PatientService;
import com.mycompany.platforme_telemedcine.Services.RapportFinancierService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:5173"})
@RestController
@RequestMapping("/api/paiement")
public class PaiementRestController {

    @Autowired
    PaiementService paiementService;

    @Autowired
    PatientService patientService;

    @Autowired
    RapportFinancierService rapportFinancierService;

    // DTO SAFE (évite erreurs JSON Hibernate)
    public static class PaiementDTO {
        public Long id;
        public Double montant;
        public Date datePaiement;
        public String status;
        public String factureURL;

        public Long patientId;
        public String patientNomComplet;

        public Long rapportFinancierId;
    }

    private PaiementDTO toDTO(Paiement p) {
        PaiementDTO dto = new PaiementDTO();
        dto.id = p.getId();
        dto.montant = p.getMontant();
        dto.datePaiement = p.getDatePaiement();
        dto.status = p.getStatus();
        dto.factureURL = p.getFactureURL();

        if (p.getPatient() != null) {
            dto.patientId = p.getPatient().getId();
            // Patient extends User => nom/prenom sont souvent dans User
            String prenom = "";
            String nom = "";
            try { prenom = (String) p.getPatient().getClass().getMethod("getPrenom").invoke(p.getPatient()); } catch (Exception ignored) {}
            try { nom = (String) p.getPatient().getClass().getMethod("getNom").invoke(p.getPatient()); } catch (Exception ignored) {}
            String full = (prenom + " " + nom).trim();
            dto.patientNomComplet = full.isEmpty() ? ("Patient #" + dto.patientId) : full;
        }

        if (p.getRapportFinancier() != null) {
            dto.rapportFinancierId = p.getRapportFinancier().getId();
        }

        return dto;
    }

    @PostMapping("/add/{patientId}")
    public ResponseEntity<?> addPaiement(@PathVariable Long patientId, @RequestBody Paiement paiement) {
        try {
            Patient patient = patientService.getPatientById(patientId);
            if (patient == null) return new ResponseEntity<>("Patient introuvable", HttpStatus.NOT_FOUND);

            paiement.setPatient(patient);
            Paiement saved = paiementService.createPaiement(paiement);
            return new ResponseEntity<>(toDTO(saved), HttpStatus.CREATED);

        } catch (Exception e) {
            return new ResponseEntity<>("Erreur serveur: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PostMapping("/add2/{patientId}/{rapportFinancierId}")
    public ResponseEntity<?> addPaiement2(@PathVariable Long patientId,
                                          @PathVariable Long rapportFinancierId,
                                          @RequestBody Paiement paiement) {
        try {
            Patient patient = patientService.getPatientById(patientId);
            if (patient == null) return new ResponseEntity<>("Patient introuvable", HttpStatus.NOT_FOUND);

            RapportFinancier rf = rapportFinancierService.getRapportFinancierById(rapportFinancierId);
            if (rf == null) return new ResponseEntity<>("RapportFinancier introuvable", HttpStatus.NOT_FOUND);

            paiement.setPatient(patient);
            paiement.setRapportFinancier(rf);

            Paiement saved = paiementService.createPaiement(paiement);
            return new ResponseEntity<>(toDTO(saved), HttpStatus.CREATED);

        } catch (Exception e) {
            return new ResponseEntity<>("Erreur serveur: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @GetMapping
    public ResponseEntity<?> getAllPaiements() {
        try {
            List<Paiement> paiements = paiementService.getAllPaiements();
            List<PaiementDTO> dtos = paiements.stream().map(this::toDTO).collect(Collectors.toList());
            return new ResponseEntity<>(dtos, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>("Erreur serveur: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getPaiementById(@PathVariable Long id) {
        try {
            Paiement paiement = paiementService.getPaiementById(id);
            if (paiement == null) return new ResponseEntity<>("Paiement introuvable", HttpStatus.NOT_FOUND);
            return new ResponseEntity<>(toDTO(paiement), HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>("Erreur serveur: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PatchMapping("/{id}")
    public ResponseEntity<?> updatePaiement(@PathVariable Long id, @RequestBody Paiement paiement) {
        try {
            Paiement p1 = paiementService.getPaiementById(id);
            if (p1 == null) return new ResponseEntity<>("Paiement introuvable", HttpStatus.NOT_FOUND);

            if (paiement.getMontant() != null) p1.setMontant(paiement.getMontant());
            if (paiement.getDatePaiement() != null) p1.setDatePaiement(paiement.getDatePaiement());
            if (paiement.getStatus() != null) p1.setStatus(paiement.getStatus());
            if (paiement.getFactureURL() != null) p1.setFactureURL(paiement.getFactureURL());

            Paiement updated = paiementService.updatePaiement(p1);
            return new ResponseEntity<>(toDTO(updated), HttpStatus.OK);

        } catch (Exception e) {
            return new ResponseEntity<>("Erreur serveur: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deletePaiement(@PathVariable Long id) {
        try {
            Paiement p1 = paiementService.getPaiementById(id);
            if (p1 == null) return new ResponseEntity<>("Paiement introuvable", HttpStatus.NOT_FOUND);

            paiementService.deletePaiementById(id);
            return new ResponseEntity<>(HttpStatus.NO_CONTENT);

        } catch (Exception e) {
            return new ResponseEntity<>("Erreur serveur: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}
