package com.wokite.net.consultation.application.dto;

import com.wokite.net.consultation.domain.model.StatutConsultation;
import com.wokite.net.consultation.domain.model.TypeConsultation;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ConsultationPatientRechercheRequest {

    @NotNull
    private UUID patientUuid;

    private TypeConsultation typeConsultation;

    private StatutConsultation statutConsultation;

    @Min(2000)
    private Integer annee;

    @Min(1)
    @Max(12)
    private Integer mois;
}