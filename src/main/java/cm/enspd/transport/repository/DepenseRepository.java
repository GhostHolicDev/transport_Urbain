package cm.enspd.transport.repository;

import cm.enspd.transport.model.Depense;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Repository
public interface DepenseRepository extends JpaRepository<Depense, Long> {

    List<Depense> findByChauffeurId(Long chauffeurId);

    List<Depense> findByChauffeurIdAndDateDepenseBetween(Long chauffeurId, LocalDate debut, LocalDate fin);

    @Query("SELECT COALESCE(SUM(d.montant), 0) FROM Depense d " +
           "WHERE d.chauffeur.id = :chauffeurId AND d.dateDepense BETWEEN :debut AND :fin")
    BigDecimal sumDepensesByChauffeurAndPeriode(
        @Param("chauffeurId") Long chauffeurId,
        @Param("debut") LocalDate debut,
        @Param("fin") LocalDate fin
    );

    @Query("SELECT COALESCE(SUM(d.montant), 0) FROM Depense d WHERE d.dateDepense BETWEEN :debut AND :fin")
    BigDecimal sumDepensesTotal(@Param("debut") LocalDate debut, @Param("fin") LocalDate fin);

    @Query("SELECT d.typeDepense, SUM(d.montant) FROM Depense d " +
           "WHERE d.dateDepense BETWEEN :debut AND :fin GROUP BY d.typeDepense")
    List<Object[]> sumDepensesParType(@Param("debut") LocalDate debut, @Param("fin") LocalDate fin);
}
