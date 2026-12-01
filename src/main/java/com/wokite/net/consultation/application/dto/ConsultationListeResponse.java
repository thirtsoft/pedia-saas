package com.wokite.net.consultation.application.dto;

import com.wokite.net.consultation.domain.model.StatutConsultation;
import com.wokite.net.consultation.domain.model.TypeConsultation;
import com.wokite.net.shared.persistence.RecordStatus;

import java.time.LocalDateTime;
import java.util.UUID;

public record ConsultationListeResponse(

        UUID uuid,

        LocalDateTime dateConsultation,

        TypeConsultation typeConsultation,

        String motif,

        StatutConsultation statutConsultation,

        RecordStatus recordStatus
) {
}