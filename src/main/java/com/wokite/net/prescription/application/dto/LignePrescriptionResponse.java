package com.wokite.net.prescription.application.dto;

import com.wokite.net.prescription.domain.model.LignePrescription;
import com.wokite.net.shared.persistence.RecordStatus;

import java.util.UUID;

public record LignePrescriptionResponse(
        UUID uuid,
        UUID medicamentUuid,
        String posologie,
        String voieAdministration,
        String frequence,
        String duree,
        String quantite,
        String instructions,
        RecordStatus recordStatus
) {

    public static LignePrescriptionResponse from(LignePrescription ligne) {
        return new LignePrescriptionResponse(
                ligne.getUuid(),
                ligne.getMedicamentUuid(),
                ligne.getPosologie(),
                ligne.getVoieAdministration(),
                ligne.getFrequence(),
                ligne.getDuree(),
                ligne.getQuantite(),
                ligne.getInstructions(),
                ligne.getRecordStatus()
        );
    }
}