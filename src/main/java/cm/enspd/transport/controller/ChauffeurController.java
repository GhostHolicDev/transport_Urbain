package cm.enspd.transport.controller;

import cm.enspd.transport.model.Chauffeur;
import cm.enspd.transport.service.ChauffeurService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/chauffeurs")
@RequiredArgsConstructor
@CrossOrigin(origins = "${app.cors.allowed-origins}")
public class ChauffeurController {

    private final ChauffeurService chauffeurService;

    // GET /api/chauffeurs
    @GetMapping
    public ResponseEntity<List<Chauffeur>> getAll(
            @RequestParam(required = false) String statut,
            @RequestParam(required = false) String q) {

        if (q != null && !q.isBlank()) {
            return ResponseEntity.ok(chauffeurService.search(q));
        }
        if (statut != null) {
            return ResponseEntity.ok(chauffeurService.findByStatut(
                Chauffeur.StatutChauffeur.valueOf(statut.toUpperCase())));
        }
        return ResponseEntity.ok(chauffeurService.findAll());
    }

    // GET /api/chauffeurs/{id}
    @GetMapping("/{id}")
    public ResponseEntity<Chauffeur> getById(@PathVariable Long id) {
        return ResponseEntity.ok(chauffeurService.findById(id));
    }

    // POST /api/chauffeurs
    @PostMapping
    public ResponseEntity<Chauffeur> create(@Valid @RequestBody Chauffeur chauffeur) {
        return ResponseEntity.status(HttpStatus.CREATED)
                             .body(chauffeurService.create(chauffeur));
    }

    // PUT /api/chauffeurs/{id}
    @PutMapping("/{id}")
    public ResponseEntity<Chauffeur> update(@PathVariable Long id,
                                             @Valid @RequestBody Chauffeur chauffeur) {
        return ResponseEntity.ok(chauffeurService.update(id, chauffeur));
    }

    // DELETE /api/chauffeurs/{id}
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        chauffeurService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
