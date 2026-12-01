package com.wokite.net.consultation.application.dto;

import com.wokite.net.consultation.domain.model.StatutConsultation;
import com.wokite.net.consultation.domain.model.TypeConsultation;
import com.wokite.net.shared.persistence.RecordStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public record ConsultationResponse(

        UUID uuid,

        UUID patientUuid,

        UUID medecinUuid,

        UUID rendezVousUuid,

        LocalDateTime dateConsultation,

        TypeConsultation typeConsultation,

        StatutConsultation statut,

        String motif,

        String anamnese,

        String examenClinique,

        String diagnostic,

        String conduiteATenir,

        BigDecimal poidsKg,

        BigDecimal tailleCm,

        BigDecimal perimetreCranienCm,

        BigDecimal temperatureCelsius,

        RecordStatus recordStatus
) {
}