package tn.esprit.autoloc.autoloc.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import tn.esprit.autoloc.autoloc.domain.Contrat;
import tn.esprit.autoloc.autoloc.domain.StatutReservation;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface ContratRepository extends JpaRepository<Contrat, Long> {

    @Query("SELECT c FROM Contrat c JOIN c.reservation r " +
           "WHERE c.valide = true " +
           "AND r.statut <> :statutExclu " +
           "AND r.dateFin BETWEEN :dateDebut AND :dateFin")
    List<Contrat> findContratsArrivantAEcheance(@Param("dateDebut") LocalDate dateDebut,
                                                @Param("dateFin") LocalDate dateFin,
                                                @Param("statutExclu") StatutReservation statutExclu);
}


