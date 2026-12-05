package com.wokite.net.vaccination.application.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

public record VaccinationPatientHistoriqueResponse(
        UUID uuid,
        UUID vaccinationPatientUuid,
        UUID ancienEtatUuid,
        String ancienEtatCode,
        String ancienEtatLibelle,
        UUID nouvelEtatUuid,
        String nouvelEtatCode,
        String nouvelEtatLibelle,
        LocalDate datePrevue,
        LocalDate dateAdministration,
        String remarque,
        LocalDateTime dateChangement,
        UUID utilisateurUuid
) {
}