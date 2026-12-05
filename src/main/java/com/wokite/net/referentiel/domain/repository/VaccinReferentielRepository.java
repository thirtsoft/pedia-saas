package com.wokite.net.referentiel.domain.repository;

import com.wokite.net.referentiel.domain.model.VaccinReferentiel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface VaccinReferentielRepository extends JpaRepository<VaccinReferentiel, Long> {

    Optional<VaccinReferentiel> findByUuid(UUID uuid);

    boolean existsByCodeAndVersionCalendrier(String code, String versionCalendrier);

    boolean existsByCodeAndVersionCalendrierAndUuidNot(String code, String versionCalendrier, UUID uuid);

    @Query("""
            SELECT v
            FROM VaccinReferentiel v
            WHERE v.genereAutomatiquement = true
              AND v.dateDebutApplication <= :dateNaissance
              AND (v.dateFinApplication IS NULL OR v.dateFinApplication >= :dateNaissance)
            ORDER BY v.ordre ASC
            """)
    List<VaccinReferentiel> rechercherApplicables(@Param("dateNaissance") LocalDate dateNaissance);

    List<VaccinReferentiel> findAllByOrderByOrdreAsc();
}