package cm.enspd.transport.repository;

import cm.enspd.transport.model.Chauffeur;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ChauffeurRepository extends JpaRepository<Chauffeur, Long> {

    List<Chauffeur> findByStatut(Chauffeur.StatutChauffeur statut);

    Optional<Chauffeur> findByTelephone(String telephone);

    Optional<Chauffeur> findByNumeroPermis(String numeroPermis);

    boolean existsByTelephone(String telephone);

    boolean existsByNumeroPermis(String numeroPermis);

    @Query("SELECT c FROM Chauffeur c WHERE LOWER(c.nom) LIKE LOWER(CONCAT('%', :q, '%')) " +
           "OR LOWER(c.prenom) LIKE LOWER(CONCAT('%', :q, '%')) " +
           "OR c.telephone LIKE CONCAT('%', :q, '%')")
    List<Chauffeur> search(@Param("q") String query);
}
