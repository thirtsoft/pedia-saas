package com.wokite.net.patient.application.dto;

import com.wokite.net.patient.domain.model.GroupeSanguin;
import com.wokite.net.patient.domain.model.Sexe;
import com.wokite.net.patient.domain.model.StatutPatient;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;

public record CreerPatientRequest(

        @NotBlank(message = "Le nom du patient est obligatoire.")
        @Size(max = 100)
        String nom,

        @NotBlank(message = "Le prénom du patient est obligatoire.")
        @Size(max = 100)
        String prenom,

        @NotNull(message = "La date de naissance est obligatoire.")
        LocalDate dateNaissance,

        @NotNull(message = "Le sexe est obligatoire.")
        Sexe sexe,

        @DecimalMin(
                value = "0.01",
                message = "Le poids de naissance doit être supérieur à 0."
        )
        BigDecimal poidsNaissanceKg,

        GroupeSanguin groupeSanguin,

        StatutPatient statutSuivi,

        LocalDate dateChangementStatut,

        @Size(max = 250)
        String motifStatut,

        Set<@NotBlank(message = "Une allergie ne peut pas être vide.")
        @Size(max = 150)
        String> allergies,

        Set<@NotBlank(message = "Un antécédent néonatal ne peut pas être vide.")
        @Size(max = 150)
         String> antecedentsNeonataux,

        @NotEmpty(message = "Le patient doit avoir au moins un parent ou tuteur.")
        List<@Valid CreerParentPatientRequest> parents
) {

    public CreerPatientRequest {
        allergies = allergies == null ? Set.of() : Set.copyOf(allergies);

        antecedentsNeonataux = antecedentsNeonataux == null ? Set.of() : Set.copyOf(antecedentsNeonataux);

        parents = parents == null ? List.of() : List.copyOf(parents);
    }
}