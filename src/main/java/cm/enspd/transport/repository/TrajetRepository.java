package cm.enspd.transport.repository;

import cm.enspd.transport.model.Trajet;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface TrajetRepository extends JpaRepository<Trajet, Long> {

    List<Trajet> findByChauffeurId(Long chauffeurId);

    List<Trajet> findByStatut(Trajet.StatutTrajet statut);

    @Query("SELECT t FROM Trajet t WHERE t.chauffeur.id = :chauffeurId " +
           "AND t.heureDepart BETWEEN :debut AND :fin ORDER BY t.heureDepart DESC")
    List<Trajet> findByChauffeurAndPeriode(
        @Param("chauffeurId") Long chauffeurId,
        @Param("debut") LocalDateTime debut,
        @Param("fin") LocalDateTime fin
    );

    @Query("SELECT t FROM Trajet t WHERE t.heureDepart BETWEEN :debut AND :fin " +
           "ORDER BY t.heureDepart DESC")
    List<Trajet> findByPeriode(
        @Param("debut") LocalDateTime debut,
        @Param("fin") LocalDateTime fin
    );

    // Recettes totales par chauffeur sur une période
    @Query("SELECT COALESCE(SUM(t.tarif), 0) FROM Trajet t " +
           "WHERE t.chauffeur.id = :chauffeurId AND t.statut = 'TERMINE' " +
           "AND t.heureDepart BETWEEN :debut AND :fin")
    BigDecimal sumRecettesByChauffeurAndPeriode(
        @Param("chauffeurId") Long chauffeurId,
        @Param("debut") LocalDateTime debut,
        @Param("fin") LocalDateTime fin
    );

    // Nombre de trajets par jour (pour dashboard)
    @Query(value = "SELECT DATE(heure_depart) AS jour, COUNT(*) AS nb_trajets, SUM(tarif) AS recettes " +
                   "FROM trajet WHERE statut = 'TERMINE' AND heure_depart BETWEEN :debut AND :fin " +
                   "GROUP BY DATE(heure_depart) ORDER BY jour",
           nativeQuery = true)
    List<Object[]> getTrajetsParJour(
        @Param("debut") LocalDateTime debut,
        @Param("fin") LocalDateTime fin
    );

    // Top chauffeurs par recettes
    @Query("SELECT t.chauffeur.id, CONCAT(t.chauffeur.prenom, ' ', t.chauffeur.nom), " +
           "COUNT(t.id), SUM(t.tarif) FROM Trajet t " +
           "WHERE t.statut = 'TERMINE' AND t.heureDepart BETWEEN :debut AND :fin " +
           "GROUP BY t.chauffeur.id, t.chauffeur.prenom, t.chauffeur.nom " +
           "ORDER BY SUM(t.tarif) DESC")
    List<Object[]> getTopChauffeurs(
        @Param("debut") LocalDateTime debut,
        @Param("fin") LocalDateTime fin
    );

    @Query("SELECT COUNT(t) FROM Trajet t WHERE t.statut = 'EN_COURS'")
    long countTrajetsEnCours();
}
