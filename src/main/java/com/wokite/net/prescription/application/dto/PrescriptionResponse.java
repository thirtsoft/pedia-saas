package com.wokite.net.prescription.application.dto;

import com.wokite.net.prescription.domain.model.Prescription;
import com.wokite.net.shared.persistence.RecordStatus;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public record PrescriptionResponse(
        UUID uuid,
        UUID patientUuid,
        UUID consultationUuid,
        LocalDateTime datePrescription,
        List<LignePrescriptionResponse> lignes,
        RecordStatus recordStatus
) {

    public PrescriptionResponse {
        lignes = List.copyOf(lignes);
    }

    public static PrescriptionResponse from(Prescription prescription) {
        List<LignePrescriptionResponse> lignes = prescription.getLignes()
                .stream()
                .map(LignePrescriptionResponse::from)
                .toList();

        return new PrescriptionResponse(
                prescription.getUuid(),
                prescription.getPatientUuid(),
                prescription.getConsultationUuid(),
                prescription.getDatePrescription(),
                lignes,
                prescription.getRecordStatus()
        );
    }
}