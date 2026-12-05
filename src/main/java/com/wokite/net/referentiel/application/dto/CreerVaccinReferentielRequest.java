package com.wokite.net.referentiel.application.dto;

import com.wokite.net.referentiel.domain.model.CategorieVaccin;
import com.wokite.net.referentiel.domain.model.UniteAge;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record CreerVaccinReferentielRequest(
        @NotBlank
        String code,

        @NotBlank
        String libelle,

        Integer numeroDose,

        @NotNull
        CategorieVaccin categorie,

        @NotNull
        Integer ageRecommande,

        @NotNull
        UniteAge uniteAge,

        @NotNull
        Integer ordre,

        @NotBlank
        String versionCalendrier,

        @NotNull
        LocalDate dateDebutApplication,

        LocalDate dateFinApplication,

        @NotNull
        Boolean genereAutomatiquement
) {
}