package cm.enspd.transport.controller;

import cm.enspd.transport.repository.ChauffeurRepository;
import cm.enspd.transport.repository.DepenseRepository;
import cm.enspd.transport.repository.TrajetRepository;
import cm.enspd.transport.repository.VehiculeRepository;
import cm.enspd.transport.model.Chauffeur;
import cm.enspd.transport.model.Vehicule;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.TemporalAdjusters;
import java.util.*;

@RestController
@RequestMapping("/dashboard")
@RequiredArgsConstructor
@CrossOrigin(origins = "${app.cors.allowed-origins}")
public class DashboardController {

    private final ChauffeurRepository chauffeurRepository;
    private final VehiculeRepository vehiculeRepository;
    private final TrajetRepository trajetRepository;
    private final DepenseRepository depenseRepository;

    @GetMapping
    public ResponseEntity<Map<String, Object>> getDashboard() {
        Map<String, Object> data = new LinkedHashMap<>();

        // Compteurs
        data.put("totalChauffeurs", chauffeurRepository.count());
        data.put("chauffeursActifs",
            chauffeurRepository.findByStatut(Chauffeur.StatutChauffeur.ACTIF).size());
        data.put("totalVehicules", vehiculeRepository.count());
        data.put("vehiculesEnService",
            vehiculeRepository.findByStatut(Vehicule.StatutVehicule.EN_SERVICE).size());
        data.put("trajetsEnCours", trajetRepository.countTrajetsEnCours());

        // Recettes du mois en cours
        LocalDateTime debutMois = LocalDate.now().with(TemporalAdjusters.firstDayOfMonth()).atStartOfDay();
        LocalDateTime finMois   = LocalDate.now().with(TemporalAdjusters.lastDayOfMonth()).atTime(23,59,59);

        // Recettes journalières (aujourd'hui)
        LocalDateTime debutJour = LocalDate.now().atStartOfDay();
        LocalDateTime finJour   = LocalDate.now().atTime(23, 59, 59);

        // Agrégats depuis les 7 derniers jours
        LocalDateTime debut7j = LocalDateTime.now().minusDays(7);
        List<Object[]> parJour = trajetRepository.getTrajetsParJour(debut7j, finJour);
        List<Map<String, Object>> recettes7j = new ArrayList<>();
        BigDecimal totalMois = BigDecimal.ZERO;

        for (Object[] row : parJour) {
            Map<String, Object> entry = new HashMap<>();
            entry.put("date", row[0].toString());
            entry.put("nbTrajets", ((Number) row[1]).longValue());
            entry.put("recettes", row[2] != null ? new BigDecimal(row[2].toString()) : BigDecimal.ZERO);
            recettes7j.add(entry);
            totalMois = totalMois.add(row[2] != null ? new BigDecimal(row[2].toString()) : BigDecimal.ZERO);
        }
        data.put("recettes7Jours", recettes7j);
        data.put("recettesMois", totalMois);

        // Dépenses du mois
        BigDecimal depensesMois = depenseRepository.sumDepensesTotal(debutMois.toLocalDate(), finMois.toLocalDate());
        data.put("depensesMois", depensesMois);
        data.put("beneficeNet", totalMois.subtract(depensesMois));

        // Top 5 chauffeurs
        List<Object[]> topRaw = trajetRepository.getTopChauffeurs(debutMois, finMois);
        List<Map<String, Object>> topChauffeurs = new ArrayList<>();
        for (Object[] row : topRaw) {
            Map<String, Object> c = new HashMap<>();
            c.put("chauffeurId", row[0]);
            c.put("nomComplet",  row[1]);
            c.put("nbTrajets",   ((Number) row[2]).longValue());
            c.put("recettes",    row[3] != null ? new BigDecimal(row[3].toString()) : BigDecimal.ZERO);
            topChauffeurs.add(c);
            if (topChauffeurs.size() >= 5) break;
        }
        data.put("topChauffeurs", topChauffeurs);

        // Dépenses par type
        List<Object[]> depTypesRaw = depenseRepository.sumDepensesParType(debutMois.toLocalDate(), finMois.toLocalDate());
        List<Map<String, Object>> depTypes = new ArrayList<>();
        for (Object[] row : depTypesRaw) {
            Map<String, Object> d = new HashMap<>();
            d.put("type",    row[0].toString());
            d.put("montant", row[1] != null ? new BigDecimal(row[1].toString()) : BigDecimal.ZERO);
            depTypes.add(d);
        }
        data.put("depensesParType", depTypes);

        return ResponseEntity.ok(data);
    }
}
