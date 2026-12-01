package com.wokite.net.consultation.application.dto;

import com.wokite.net.consultation.domain.model.TypeConsultation;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public record CreerConsultationRequest(

        @NotNull(message = "Le patient est obligatoire.")
        UUID patientUuid,

        UUID rendezVousUuid,

        @NotNull(message = "La date de consultation est obligatoire.")
        LocalDateTime dateConsultation,

        @NotNull(message = "Le type de consultation est obligatoire.")
        TypeConsultation typeConsultation,

        @NotBlank(message = "Le motif de consultation est obligatoire.")
        @Size(max = 250)
        String motif,

        String anamnese,

        String examenClinique,

        String diagnostic,

        String conduiteATenir,

        @DecimalMin(
                value = "0.1",
                message = "Le poids doit être supérieur à 0."
        )
        @DecimalMax(
                value = "999.99",
                message = "Le poids est invalide."
        )
        BigDecimal poidsKg,

        @DecimalMin(
                value = "1.0",
                message = "La taille doit être supérieure à 0."
        )
        @DecimalMax(
                value = "999.9",
                message = "La taille est invalide."
        )
        BigDecimal tailleCm,

        @DecimalMin(
                value = "1.0",
                message = "Le périmètre crânien doit être supérieur à 0."
        )
        @DecimalMax(
                value = "999.9",
                message = "Le périmètre crânien est invalide."
        )
        BigDecimal perimetreCranienCm,

        @DecimalMin(
                value = "20.0",
                message = "La température est invalide."
        )
        @DecimalMax(
                value = "45.0",
                message = "La température est invalide."
        )
        BigDecimal temperatureCelsius
) {
}