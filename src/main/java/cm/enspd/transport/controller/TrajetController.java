package cm.enspd.transport.controller;

import cm.enspd.transport.model.Trajet;
import cm.enspd.transport.service.TrajetService;
import jakarta.validation.Valid;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/trajets")
@RequiredArgsConstructor
@CrossOrigin(origins = "${app.cors.allowed-origins}")
public class TrajetController {

    private final TrajetService trajetService;

    @GetMapping
    public ResponseEntity<List<Trajet>> getAll(
            @RequestParam(required = false) Long chauffeurId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime debut,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fin) {

        if (chauffeurId != null && debut != null && fin != null) {
            return ResponseEntity.ok(trajetService.findByChauffeurAndPeriode(chauffeurId, debut, fin));
        }
        if (debut != null && fin != null) {
            return ResponseEntity.ok(trajetService.findByPeriode(debut, fin));
        }
        if (chauffeurId != null) {
            return ResponseEntity.ok(trajetService.findByChauffeur(chauffeurId));
        }
        return ResponseEntity.ok(trajetService.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Trajet> getById(@PathVariable Long id) {
        return ResponseEntity.ok(trajetService.findById(id));
    }

    @PostMapping
    public ResponseEntity<Trajet> create(@Valid @RequestBody Trajet trajet) {
        return ResponseEntity.status(HttpStatus.CREATED).body(trajetService.create(trajet));
    }

    @PostMapping("/demarrer")
    public ResponseEntity<Trajet> demarrer(@RequestBody DemarrerTrajetRequest req) {
        Trajet trajet = trajetService.demarrerTrajet(
            req.getChauffeurId(), req.getVehiculeId(),
            req.getLieuDepart(), req.getLieuArrivee(),
            req.getNombrePassagers(), req.getTarif(), req.getDistanceKm()
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(trajet);
    }

    @PutMapping("/{id}/terminer")
    public ResponseEntity<Trajet> terminer(@PathVariable Long id) {
        return ResponseEntity.ok(trajetService.terminerTrajet(id));
    }

    @PutMapping("/{id}/annuler")
    public ResponseEntity<Trajet> annuler(@PathVariable Long id) {
        return ResponseEntity.ok(trajetService.annulerTrajet(id));
    }

    @Data
    static class DemarrerTrajetRequest {
        private Long chauffeurId;
        private Long vehiculeId;
        private String lieuDepart;
        private String lieuArrivee;
        private int nombrePassagers;
        private BigDecimal tarif;
        private BigDecimal distanceKm;
    }
}
