package com.wokite.net.patient.application.dto;


import com.wokite.net.patient.domain.model.GroupeSanguin;
import com.wokite.net.patient.domain.model.Sexe;
import com.wokite.net.patient.domain.model.StatutPatient;
import com.wokite.net.shared.persistence.RecordStatus;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import java.util.UUID;

public record PatientResponse(

        UUID uuid,

        String nom,

        String prenom,

        LocalDate dateNaissance,

        Sexe sexe,

        BigDecimal poidsNaissanceKg,

        GroupeSanguin groupeSanguin,

        StatutPatient statutSuivi,

        LocalDate dateChangementStatut,

        String motifStatut,

        Set<String> allergies,

        Set<String> antecedentsNeonataux,

        RecordStatus recordStatus,

        List<RelationParentPatientResponse> parents

) {

    public PatientResponse {

        allergies = allergies == null ? Set.of() : Set.copyOf(allergies);

        antecedentsNeonataux = antecedentsNeonataux == null ? Set.of() : Set.copyOf(antecedentsNeonataux);

        parents = parents == null ? List.of() : List.copyOf(parents);
    }
}