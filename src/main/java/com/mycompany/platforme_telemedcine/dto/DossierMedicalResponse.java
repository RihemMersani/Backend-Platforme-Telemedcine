package com.mycompany.platforme_telemedcine.dto;

import java.time.LocalDate;

public class DossierMedicalResponse {
    private Long id;
    private Long patientId;
    private String patientName;
    private String medecin;
    private LocalDate date;
    private String type;
    private String notes;

    public DossierMedicalResponse() {}

    public DossierMedicalResponse(Long id, Long patientId, String patientName,
                                  String medecin, LocalDate date, String type, String notes) {
        this.id = id;
        this.patientId = patientId;
        this.patientName = patientName;
        this.medecin = medecin;
        this.date = date;
        this.type = type;
        this.notes = notes;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getPatientId() { return patientId; }
    public void setPatientId(Long patientId) { this.patientId = patientId; }

    public String getPatientName() { return patientName; }
    public void setPatientName(String patientName) { this.patientName = patientName; }

    public String getMedecin() { return medecin; }
    public void setMedecin(String medecin) { this.medecin = medecin; }

    public LocalDate getDate() { return date; }
    public void setDate(LocalDate date) { this.date = date; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
}
