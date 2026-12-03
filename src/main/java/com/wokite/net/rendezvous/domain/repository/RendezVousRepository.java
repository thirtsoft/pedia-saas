package com.wokite.net.rendezvous.domain.repository;

import com.wokite.net.rendezvous.domain.model.RendezVous;
import com.wokite.net.rendezvous.domain.model.TypeRendezVous;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

public interface RendezVousRepository extends JpaRepository<RendezVous, Long> {

    Optional<RendezVous> findByUuid(UUID uuid);

    @Query(value = """
            SELECT EXISTS (
                SELECT 1
                FROM pediasaas.rendez_vous rv
                WHERE rv.entreprise_uuid = :entrepriseUuid
                  AND rv.medecin_uuid = :medecinUuid
                  AND rv.uuid <> :rendezVousUuid
                  AND rv.date_heure_debut < :dateHeureFin
                  AND (
                      rv.date_heure_debut
                      + (rv.duree_minutes * INTERVAL '1 minute')
                  ) > :dateHeureDebut
            )
            """, nativeQuery = true)
    boolean existsConflitMedecin(
            @Param("entrepriseUuid") UUID entrepriseUuid,
            @Param("medecinUuid") UUID medecinUuid,
            @Param("dateHeureDebut") LocalDateTime dateHeureDebut,
            @Param("dateHeureFin") LocalDateTime dateHeureFin,
            @Param("rendezVousUuid") UUID rendezVousUuid
    );

    @Query(value = """
            SELECT EXISTS (
                SELECT 1
                FROM pediasaas.rendez_vous rv
                WHERE rv.entreprise_uuid = :entrepriseUuid
                  AND rv.patient_uuid = :patientUuid
                  AND rv.uuid <> :rendezVousUuid
                  AND rv.date_heure_debut < :dateHeureFin
                  AND (
                      rv.date_heure_debut
                      + (rv.duree_minutes * INTERVAL '1 minute')
                  ) > :dateHeureDebut
            )
            """, nativeQuery = true)
    boolean existsConflitPatient(
            @Param("entrepriseUuid") UUID entrepriseUuid,
            @Param("patientUuid") UUID patientUuid,
            @Param("dateHeureDebut") LocalDateTime dateHeureDebut,
            @Param("dateHeureFin") LocalDateTime dateHeureFin,
            @Param("rendezVousUuid") UUID rendezVousUuid
    );

    @Query("""
            SELECT rv
            FROM RendezVous rv
            WHERE rv.entrepriseUuid = :entrepriseUuid
              AND rv.patientUuid = :patientUuid
              AND (:etatUuid IS NULL OR rv.etatUuid = :etatUuid)
              AND (:typeRendezVous IS NULL OR rv.typeRendezVous = :typeRendezVous)
              AND (:mois IS NULL OR MONTH(rv.dateHeureDebut) = :mois)
              AND (:annee IS NULL OR YEAR(rv.dateHeureDebut) = :annee)
            ORDER BY rv.dateHeureDebut DESC
            """)
    Page<RendezVous> rechercherParPatient(
            @Param("entrepriseUuid") UUID entrepriseUuid,
            @Param("patientUuid") UUID patientUuid,
            @Param("etatUuid") UUID etatUuid,
            @Param("typeRendezVous") TypeRendezVous typeRendezVous,
            @Param("mois") Integer mois,
            @Param("annee") Integer annee,
            Pageable pageable
    );

    @Query("""
            SELECT rv
            FROM RendezVous rv
            WHERE rv.entrepriseUuid = :entrepriseUuid
              AND (:etatUuid IS NULL OR rv.etatUuid = :etatUuid)
              AND (:medecinUuid IS NULL OR rv.medecinUuid = :medecinUuid)
              AND (:typeRendezVous IS NULL OR rv.typeRendezVous = :typeRendezVous)
              AND (:mois IS NULL OR MONTH(rv.dateHeureDebut) = :mois)
              AND (:annee IS NULL OR YEAR(rv.dateHeureDebut) = :annee)
            ORDER BY rv.dateHeureDebut DESC
            """)
    Page<RendezVous> rechercher(
            @Param("entrepriseUuid") UUID entrepriseUuid,
            @Param("etatUuid") UUID etatUuid,
            @Param("medecinUuid") UUID medecinUuid,
            @Param("typeRendezVous") TypeRendezVous typeRendezVous,
            @Param("mois") Integer mois,
            @Param("annee") Integer annee,
            Pageable pageable
    );
}