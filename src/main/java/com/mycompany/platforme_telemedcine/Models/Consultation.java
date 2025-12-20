package com.mycompany.platforme_telemedcine.Models;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;

import java.util.Date;

@Entity
@Table(name = "consultation")
public class Consultation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "date")
    private Date date;

    @Column(name = "notes")
    private String notes;

    // Dans la table c'est "videourl"
    @Column(name = "videourl")
    private String videoURL;

    // ===== Option B: lien direct vers médecin =====
    @ManyToOne
    @JoinColumn(name = "medecin_id")
    private Medecin medecin;

    @JsonIgnore
    @OneToOne
    @JoinColumn(name = "rendez_vous_id")
    private RendezVous rendezVous;

    @JsonIgnore
    @OneToOne
    @JoinColumn(name = "ordonance_id")
    private Ordonance ordonance;

    // ===== getters/setters =====
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Date getDate() { return date; }
    public void setDate(Date date) { this.date = date; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public String getVideoURL() { return videoURL; }
    public void setVideoURL(String videoURL) { this.videoURL = videoURL; }

    public Medecin getMedecin() { return medecin; }
    public void setMedecin(Medecin medecin) { this.medecin = medecin; }

    public RendezVous getRendezVous() { return rendezVous; }
    public void setRendezVous(RendezVous rendezVous) { this.rendezVous = rendezVous; }

    public Ordonance getOrdonance() { return ordonance; }
    public void setOrdonance(Ordonance ordonance) { this.ordonance = ordonance; }
}
