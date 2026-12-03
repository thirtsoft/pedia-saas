package com.wokite.net.referentiel.application.dto;

import com.wokite.net.referentiel.domain.model.Medicament;
import com.wokite.net.shared.persistence.RecordStatus;

import java.util.UUID;

public record MedicamentResponse(
        UUID uuid,
        String nom,
        String formeGalenique,
        RecordStatus recordStatus
) {

    public static MedicamentResponse from(Medicament medicament) {
        return new MedicamentResponse(
                medicament.getUuid(),
                medicament.getNom(),
                medicament.getFormeGalenique(),
                medicament.getRecordStatus()
        );
    }
}