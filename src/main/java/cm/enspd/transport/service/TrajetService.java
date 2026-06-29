package cm.enspd.transport.service;

import cm.enspd.transport.model.Chauffeur;
import cm.enspd.transport.model.Trajet;
import cm.enspd.transport.model.Vehicule;
import cm.enspd.transport.repository.ChauffeurRepository;
import cm.enspd.transport.repository.TrajetRepository;
import cm.enspd.transport.repository.VehiculeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.LinkedHashMap;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class TrajetService {

    private final TrajetRepository trajetRepository;
    private final ChauffeurRepository chauffeurRepository;
    private final VehiculeRepository vehiculeRepository;

    public List<Trajet> findAll() {
        return trajetRepository.findAll();
    }

    public Trajet findById(Long id) {
        return trajetRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Trajet introuvable : " + id));
    }

    public List<Trajet> findByChauffeur(Long chauffeurId) {
        return trajetRepository.findByChauffeurId(chauffeurId);
    }

    public List<Trajet> findByPeriode(LocalDateTime debut, LocalDateTime fin) {
        return trajetRepository.findByPeriode(debut, fin);
    }

    public List<Trajet> findByChauffeurAndPeriode(Long chauffeurId, LocalDateTime debut, LocalDateTime fin) {
        return trajetRepository.findByChauffeurAndPeriode(chauffeurId, debut, fin);
    }

    @Transactional
    public Trajet demarrerTrajet(Long chauffeurId, Long vehiculeId,
                                  String lieuDepart, String lieuArrivee,
                                  int nombrePassagers, BigDecimal tarif, BigDecimal distanceKm) {

        Chauffeur chauffeur = chauffeurRepository.findById(chauffeurId)
            .orElseThrow(() -> new RuntimeException("Chauffeur introuvable"));
        Vehicule vehicule = vehiculeRepository.findById(vehiculeId)
            .orElseThrow(() -> new RuntimeException("Véhicule introuvable"));

        // Mettre le véhicule en service
        vehicule.setStatut(Vehicule.StatutVehicule.EN_SERVICE);
        vehiculeRepository.save(vehicule);

        Trajet trajet = Trajet.builder()
            .chauffeur(chauffeur)
            .vehicule(vehicule)
            .lieuDepart(lieuDepart)
            .lieuArrivee(lieuArrivee)
            .heureDepart(LocalDateTime.now())
            .nombrePassagers(nombrePassagers)
            .tarif(tarif)
            .distanceKm(distanceKm)
            .statut(Trajet.StatutTrajet.EN_COURS)
            .build();

        return trajetRepository.save(trajet);
    }

    @Transactional
    public Trajet terminerTrajet(Long trajetId) {
        Trajet trajet = findById(trajetId);
        if (trajet.getStatut() != Trajet.StatutTrajet.EN_COURS) {
            throw new RuntimeException("Ce trajet n'est pas en cours.");
        }
        trajet.setHeureArrivee(LocalDateTime.now());
        trajet.setStatut(Trajet.StatutTrajet.TERMINE);

        // Remettre le véhicule disponible
        Vehicule vehicule = trajet.getVehicule();
        vehicule.setStatut(Vehicule.StatutVehicule.DISPONIBLE);
        vehiculeRepository.save(vehicule);

        return trajetRepository.save(trajet);
    }

    @Transactional
    public Trajet annulerTrajet(Long trajetId) {
        Trajet trajet = findById(trajetId);
        trajet.setStatut(Trajet.StatutTrajet.ANNULE);
        Vehicule vehicule = trajet.getVehicule();
        vehicule.setStatut(Vehicule.StatutVehicule.DISPONIBLE);
        vehiculeRepository.save(vehicule);
        return trajetRepository.save(trajet);
    }

    @Transactional
    public Trajet create(Trajet trajet) {
        return trajetRepository.save(trajet);
    }

    public long countEnCours() {
        return trajetRepository.countTrajetsEnCours();
    }

    // Recettes par chauffeur sur une période
    public BigDecimal getRecettesChauffeur(Long chauffeurId, LocalDateTime debut, LocalDateTime fin) {
        return trajetRepository.sumRecettesByChauffeurAndPeriode(chauffeurId, debut, fin);
    }

    // Recettes des 7 derniers jours (pour graphique)
    public List<Object[]> getTrajetsParJour(LocalDateTime debut, LocalDateTime fin) {
        return trajetRepository.getTrajetsParJour(debut, fin);
    }

    public List<Object[]> getTopChauffeurs(LocalDateTime debut, LocalDateTime fin) {
        return trajetRepository.getTopChauffeurs(debut, fin);
    }
}
