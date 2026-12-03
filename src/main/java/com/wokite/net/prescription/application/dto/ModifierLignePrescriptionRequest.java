package com.wokite.net.prescription.application.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.UUID;

public record ModifierLignePrescriptionRequest(

        @NotNull(message = "Le médicament est obligatoire.")
        UUID medicamentUuid,

        @NotNull(message = "La posologie est obligatoire.")
        @Size(max = 250, message = "La posologie ne doit pas dépasser 250 caractères.")
        String posologie,

        @Size(max = 100, message = "La voie d'administration ne doit pas dépasser 100 caractères.")
        String voieAdministration,

        @Size(max = 100, message = "La fréquence ne doit pas dépasser 100 caractères.")
        String frequence,

        @Size(max = 100, message = "La durée ne doit pas dépasser 100 caractères.")
        String duree,

        @Size(max = 100, message = "La quantité ne doit pas dépasser 100 caractères.")
        String quantite,

        @Size(max = 500, message = "Les instructions ne doivent pas dépasser 500 caractères.")
        String instructions
) {
}