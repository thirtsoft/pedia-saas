package com.wokite.net.prescription.application.service;

import com.wokite.net.prescription.application.dto.CreerLignePrescriptionRequest;
import com.wokite.net.prescription.application.dto.CreerPrescriptionRequest;
import com.wokite.net.prescription.application.dto.ModifierLignePrescriptionRequest;
import com.wokite.net.prescription.application.dto.ModifierPrescriptionRequest;
import com.wokite.net.prescription.application.dto.PrescriptionResponse;
import com.wokite.net.prescription.domain.model.LignePrescription;
import com.wokite.net.prescription.domain.model.Prescription;
import com.wokite.net.prescription.domain.repository.PrescriptionRepository;
import com.wokite.net.referentiel.domain.repository.MedicamentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PrescriptionService {

    private final PrescriptionRepository prescriptionRepository;
    private final MedicamentRepository medicamentRepository;

    public PrescriptionResponse creer(CreerPrescriptionRequest request) {
        Prescription prescription = new Prescription();

        prescription.setPatientUuid(request.patientUuid());
        prescription.setConsultationUuid(request.consultationUuid());
        prescription.setDatePrescription(request.datePrescription());

        for (CreerLignePrescriptionRequest ligneRequest : request.lignes()) {
            prescription.ajouterLigne(creerLigne(ligneRequest));
        }

        return PrescriptionResponse.from(prescriptionRepository.save(prescription));
    }

    @Transactional(readOnly = true)
    public PrescriptionResponse rechercherParUuid(UUID uuid) {
        return PrescriptionResponse.from(rechercherEntite(uuid));
    }

    @Transactional(readOnly = true)
    public Page<PrescriptionResponse> rechercherParPatient(UUID patientUuid, Pageable pageable) {
        return prescriptionRepository.findByPatientUuidOrderByDatePrescriptionDesc(patientUuid, pageable)
                .map(PrescriptionResponse::from);
    }

    public PrescriptionResponse modifier(UUID uuid, ModifierPrescriptionRequest request) {
        Prescription prescription = rechercherEntite(uuid);
        prescription.setDatePrescription(request.datePrescription());
        prescription.getLignes().clear();
        for (ModifierLignePrescriptionRequest ligneRequest : request.lignes()) {
            prescription.ajouterLigne(creerLigne(ligneRequest));
        }
        return PrescriptionResponse.from(prescriptionRepository.save(prescription));
    }

    public void supprimer(UUID uuid) {
        Prescription prescription = rechercherEntite(uuid);
        prescriptionRepository.delete(prescription);
    }

    private LignePrescription creerLigne(CreerLignePrescriptionRequest request) {
        verifierMedicament(request.medicamentUuid());
        LignePrescription ligne = new LignePrescription();
        ligne.setMedicamentUuid(request.medicamentUuid());
        ligne.setPosologie(request.posologie().trim());
        ligne.setVoieAdministration(request.voieAdministration());
        ligne.setFrequence(request.frequence());
        ligne.setDuree(request.duree());
        ligne.setQuantite(request.quantite());
        ligne.setInstructions(request.instructions());

        return ligne;
    }

    private LignePrescription creerLigne(ModifierLignePrescriptionRequest request) {
        verifierMedicament(request.medicamentUuid());
        LignePrescription ligne = new LignePrescription();
        ligne.setMedicamentUuid(request.medicamentUuid());
        ligne.setPosologie(request.posologie().trim());
        ligne.setVoieAdministration(request.voieAdministration());
        ligne.setFrequence(request.frequence());
        ligne.setDuree(request.duree());
        ligne.setQuantite(request.quantite());
        ligne.setInstructions(request.instructions());
        return ligne;
    }

    private void verifierMedicament(UUID medicamentUuid) {
        if (!medicamentRepository.existsByUuid(medicamentUuid)) {
            throw new IllegalArgumentException(
                    "Médicament introuvable : " + medicamentUuid
            );
        }
    }

    private Prescription rechercherEntite(UUID uuid) {
        return prescriptionRepository.findByUuid(uuid).orElseThrow(() ->
                new IllegalArgumentException(
                        "Prescription introuvable : " + uuid
                )
        );
    }
}