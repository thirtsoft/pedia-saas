package com.wokite.net.referentiel.application.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ModifierMedicamentRequest(

        @NotBlank(message = "Le nom du médicament est obligatoire.")
        @Size(max = 200, message = "Le nom du médicament ne doit pas dépasser 200 caractères.")
        String nom,

        @NotBlank(message = "La forme galénique est obligatoire.")
        @Size(max = 100, message = "La forme galénique ne doit pas dépasser 100 caractères.")
        String formeGalenique
) {
}