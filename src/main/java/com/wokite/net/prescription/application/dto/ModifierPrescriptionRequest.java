package com.wokite.net.prescription.application.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;
import java.util.List;

public record ModifierPrescriptionRequest(
        @NotNull LocalDateTime datePrescription,
        @NotEmpty @Valid List<ModifierLignePrescriptionRequest> lignes
) {

    public ModifierPrescriptionRequest {
        lignes = List.copyOf(lignes);
    }
}