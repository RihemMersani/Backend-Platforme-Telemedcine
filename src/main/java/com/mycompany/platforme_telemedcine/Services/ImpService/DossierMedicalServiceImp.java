package com.mycompany.platforme_telemedcine.Services.ImpService;

import com.mycompany.platforme_telemedcine.Models.DossierMedical;
import com.mycompany.platforme_telemedcine.Models.Patient;
import com.mycompany.platforme_telemedcine.Repository.DossierMedicalRepository;
import com.mycompany.platforme_telemedcine.dto.DossierMedicalResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DossierMedicalServiceImp {

    @Autowired
    private DossierMedicalRepository dossierMedicalRepository;

    public DossierMedical save(DossierMedical dossier) {
        return dossierMedicalRepository.save(dossier);
    }

    public DossierMedical getDossierMedicalById(Long id) {
        return dossierMedicalRepository.findById(id).orElse(null);
    }

    public List<DossierMedical> getDossiersByPatientId(Long patientId) {
        return dossierMedicalRepository.findByPatient_Id(patientId);
    }

    // ✅ DTO sûr (pas de boucle JSON) + patientName safe
    public List<DossierMedicalResponse> getDossiersByPatientDTO(Long patientId) {
        List<DossierMedical> dossiers = dossierMedicalRepository.findByPatient_Id(patientId);

        return dossiers.stream().map(d -> {
            Patient p = d.getPatient();

            // ✅ Patient hérite de User -> on ne suppose pas nom/prenom
            // On affiche un label sûr
            String patientName = (p != null && p.getId() != null) ? ("Patient #" + p.getId()) : "—";

            return new DossierMedicalResponse(
                    d.getId(),
                    p != null ? p.getId() : null,
                    patientName,
                    d.getMedecin(),
                    d.getDate(),
                    d.getType(),
                    d.getNotes()
            );
        }).toList();
    }
}
