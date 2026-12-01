package com.wokite.net.mesurecroissance.application.dto;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public record CreerMesureCroissanceRequest(

        @NotNull
        UUID patientUuid,

        @NotNull
        LocalDateTime dateMesure,

        BigDecimal poidsKg,

        BigDecimal tailleCm,

        BigDecimal perimetreCranienCm
) {

    @AssertTrue(message = "Au moins une mesure de croissance doit être renseignée.")
    public boolean contientUneMesure() {
        return poidsKg != null
                || tailleCm != null
                || perimetreCranienCm != null;
    }
}