package com.mycompany.platforme_telemedcine.RestControllers;

import com.mycompany.platforme_telemedcine.Models.RapportFinancier;
import com.mycompany.platforme_telemedcine.Services.RapportFinancierService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/rapports-financiers")
@CrossOrigin(origins = "*")
public class RapportFinancierRestController {

    @Autowired
    private RapportFinancierService rapportFinancierService;

    @PostMapping
    public ResponseEntity<RapportFinancier> create(@RequestBody RapportFinancier rf) {
        return ResponseEntity.ok(rapportFinancierService.createRapportFinancier(rf));
    }

    @GetMapping("/{id}")
    public ResponseEntity<RapportFinancier> getById(@PathVariable Long id) {
        RapportFinancier rf = rapportFinancierService.getRapportFinancierById(id);
        if (rf == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(rf);
    }

    @GetMapping
    public ResponseEntity<List<RapportFinancier>> getAll() {
        return ResponseEntity.ok(rapportFinancierService.getAllRapportFinanciers());
    }

    @PutMapping("/{id}")
    public ResponseEntity<RapportFinancier> update(@PathVariable Long id, @RequestBody RapportFinancier rf) {
        RapportFinancier existing = rapportFinancierService.getRapportFinancierById(id);
        if (existing == null) return ResponseEntity.notFound().build();

        rf.setId(id);
        return ResponseEntity.ok(rapportFinancierService.updateRapportFinancier(rf));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        rapportFinancierService.deleteRapportFinancier(id);
        return ResponseEntity.noContent().build();
    }
}
