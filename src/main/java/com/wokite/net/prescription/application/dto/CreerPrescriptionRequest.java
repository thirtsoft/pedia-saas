package com.wokite.net.prescription.application.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public record CreerPrescriptionRequest(
        @NotNull UUID patientUuid,
        @NotNull UUID consultationUuid,
        @NotNull LocalDateTime datePrescription,
        @NotEmpty @Valid List<CreerLignePrescriptionRequest> lignes
) {

    public CreerPrescriptionRequest {
        lignes = List.copyOf(lignes);
    }
}