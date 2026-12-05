package com.wokite.net.vaccination.application.dto;

import java.time.LocalDate;
import java.util.UUID;

public record VaccinationPatientResponse(
        UUID uuid,
        UUID patientUuid,
        UUID vaccinReferentielUuid,
        String nomVaccin,
        Integer numeroDose,
        LocalDate datePrevue,
        LocalDate dateAdministration,
        UUID etatUuid,
        String etatCode,
        String etatLibelle,
        String numeroLot,
        String siteInjection,
        String remarque
) {
}