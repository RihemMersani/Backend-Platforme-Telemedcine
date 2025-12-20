package com.mycompany.platforme_telemedcine.Services.ImpService;

import com.mycompany.platforme_telemedcine.Models.DossierMedical;
import com.mycompany.platforme_telemedcine.Models.Patient;
import com.mycompany.platforme_telemedcine.Repository.DossierMedicalRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@Service
public class DossierMedicalServiceImp {

    @Autowired
    private DossierMedicalRepository dossierMedicalRepository;

    // ✅ NOUVEAU: utilisé par GET /api/dossier-medical
    public List<DossierMedical> getAllDossiers() {
        return dossierMedicalRepository.findAll();
    }

    // ✅ NOUVEAU: utilisé par POST/PUT (save)
    public DossierMedical save(DossierMedical dossier) {
        return dossierMedicalRepository.save(dossier);
    }

    // ✅ EXISTANT: dossiers par patient
    public List<DossierMedical> getDossiersByPatientId(Long patientId) {
        return dossierMedicalRepository.findByPatientId(patientId);
    }

    // ✅ EXISTANT: get by id
    public DossierMedical getDossierMedicalById(Long id) {
        return dossierMedicalRepository.findById(id).orElse(null);
    }

    // ✅ EXISTANT: delete
    public void deleteDossierMedical(Long id) {
        dossierMedicalRepository.deleteById(id);
    }

    // ✅ EXISTANT: count
    public long getDocumentCountByPatient(Long patientId) {
        return dossierMedicalRepository.countByPatientId(patientId);
    }

    // ✅ EXISTANT: upload (tu as déjà une logique, je la laisse "standard")
    // ⚠️ adapte selon ton entity (fileName/fileType/bytes/path/etc.)
    public DossierMedical uploadDocumentMedical(Patient patient, MultipartFile file, String title, String description) throws IOException {
        DossierMedical dossier = new DossierMedical();
        dossier.setPatient(patient);

        // Champs "métier" liés au fichier (adapte)
        dossier.setTitle(title);
        dossier.setDescription(description);

        // Exemple stockage bytes en DB (adapte si tu stockes sur disque)
        dossier.setFileName(file.getOriginalFilename());
        dossier.setFileType(file.getContentType());
        dossier.setFileData(file.getBytes());

        return dossierMedicalRepository.save(dossier);
    }

    // ✅ EXISTANT: download
    // ⚠️ adapte selon ta méthode de stockage (db/disque)
    public byte[] getDocumentFile(String filename) throws IOException {
        DossierMedical dossier = dossierMedicalRepository.findFirstByFileName(filename);
        if (dossier == null) return null;
        return dossier.getFileData();
    }
}
