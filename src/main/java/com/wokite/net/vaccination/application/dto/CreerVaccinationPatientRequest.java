package com.wokite.net.vaccination.application.dto;

import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.util.UUID;

public record CreerVaccinationPatientRequest(
        @NotNull
        UUID patientUuid,

        UUID vaccinReferentielUuid,

        String nomVaccin,

        Integer numeroDose,

        @NotNull
        LocalDate datePrevue,

        LocalDate dateAdministration,

        @NotNull
        UUID etatUuid,

        String numeroLot,

        String siteInjection,

        String remarque
) {
}