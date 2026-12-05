package com.wokite.net.referentiel.application.dto;

import com.wokite.net.referentiel.domain.model.Medicament;

import java.util.UUID;

public record MedicamentPrescritResponse(
        UUID uuid,
        String nom,
        String formeGalenique
) {

    public static MedicamentPrescritResponse from(Medicament medicament) {
        return new MedicamentPrescritResponse(
                medicament.getUuid(),
                medicament.getNom(),
                medicament.getFormeGalenique()
        );
    }
}