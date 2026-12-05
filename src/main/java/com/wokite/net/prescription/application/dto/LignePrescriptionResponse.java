package com.wokite.net.prescription.application.dto;

import com.wokite.net.shared.persistence.RecordStatus;

import java.util.UUID;

public record LignePrescriptionResponse(
        UUID uuid,
        UUID medicamentUuid,
        String medicamentNom,
        String medicamentFormeGalenique,
        String posologie,
        String voieAdministration,
        String frequence,
        String duree,
        String quantite,
        String instructions,
        RecordStatus recordStatus
) {

}