package com.wokite.net.consultation.application.dto;

import com.wokite.net.consultation.domain.model.StatutConsultation;
import com.wokite.net.consultation.domain.model.TypeConsultation;

public record ConsultationRechercheRequest(
        TypeConsultation typeConsultation,
        StatutConsultation statutConsultation,
        Integer mois,
        Integer annee
) {
}