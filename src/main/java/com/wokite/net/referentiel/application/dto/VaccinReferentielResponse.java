package com.wokite.net.referentiel.application.dto;

import com.wokite.net.referentiel.domain.model.CategorieVaccin;
import com.wokite.net.referentiel.domain.model.UniteAge;

import java.time.LocalDate;
import java.util.UUID;

public record VaccinReferentielResponse(
        UUID uuid,
        String code,
        String libelle,
        Integer numeroDose,
        CategorieVaccin categorie,
        Integer ageRecommande,
        UniteAge uniteAge,
        Integer ordre,
        String versionCalendrier,
        LocalDate dateDebutApplication,
        LocalDate dateFinApplication,
        boolean genereAutomatiquement
) {
}