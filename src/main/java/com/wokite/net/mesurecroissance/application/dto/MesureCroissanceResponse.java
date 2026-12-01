package com.wokite.net.mesurecroissance.application.dto;

import com.wokite.net.mesurecroissance.domain.model.MesureCroissance;
import com.wokite.net.shared.persistence.RecordStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public record MesureCroissanceResponse(
        UUID uuid,
        UUID patientUuid,
        LocalDateTime dateMesure,
        BigDecimal poidsKg,
        BigDecimal tailleCm,
        BigDecimal perimetreCranienCm,
        RecordStatus recordStatus
) {

    public static MesureCroissanceResponse from(MesureCroissance mesure) {
        return new MesureCroissanceResponse(
                mesure.getUuid(),
                mesure.getPatientUuid(),
                mesure.getDateMesure(),
                mesure.getPoidsKg(),
                mesure.getTailleCm(),
                mesure.getPerimetreCranienCm(),
                mesure.getRecordStatus()
        );
    }
}