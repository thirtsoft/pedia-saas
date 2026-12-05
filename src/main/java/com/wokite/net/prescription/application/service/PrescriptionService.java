package com.wokite.net.prescription.application.service;

import com.wokite.net.prescription.application.dto.CreerLignePrescriptionRequest;
import com.wokite.net.prescription.application.dto.CreerPrescriptionRequest;
import com.wokite.net.prescription.application.dto.LignePrescriptionResponse;
import com.wokite.net.prescription.application.dto.ModifierLignePrescriptionRequest;
import com.wokite.net.prescription.application.dto.ModifierPrescriptionRequest;
import com.wokite.net.prescription.application.dto.PrescriptionResponse;
import com.wokite.net.prescription.domain.model.LignePrescription;
import com.wokite.net.prescription.domain.model.Prescription;
import com.wokite.net.prescription.domain.repository.PrescriptionRepository;
import com.wokite.net.referentiel.application.dto.MedicamentPrescritResponse;
import com.wokite.net.referentiel.application.service.ReferentielRestService;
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
    private final ReferentielRestService referentielRestService;

    @Transactional
    public PrescriptionResponse creer(CreerPrescriptionRequest request) {
        Prescription prescription = new Prescription();
        prescription.setPatientUuid(request.patientUuid());
        prescription.setConsultationUuid(request.consultationUuid());
        prescription.setDatePrescription(request.datePrescription());

        for (CreerLignePrescriptionRequest ligneRequest : request.lignes()) {
            prescription.ajouterLigne(creerLigne(ligneRequest));
        }

        Prescription saved = prescriptionRepository.save(prescription);

        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public PrescriptionResponse rechercherParUuid(UUID uuid) {
        return toResponse(rechercherEntite(uuid));
    }

    @Transactional(readOnly = true)
    public Page<PrescriptionResponse> rechercherParPatient(UUID patientUuid, Pageable pageable) {
        return prescriptionRepository.findByPatientUuidOrderByDatePrescriptionDesc(
                        patientUuid, pageable)
                .map(this::toResponse);
    }

    @Transactional
    public PrescriptionResponse modifier(UUID uuid, ModifierPrescriptionRequest request) {
        Prescription prescription = rechercherEntite(uuid);
        prescription.setDatePrescription(request.datePrescription());
        prescription.getLignes().clear();
        for (ModifierLignePrescriptionRequest ligneRequest : request.lignes()) {
            prescription.ajouterLigne(creerLigne(ligneRequest));
        }

        Prescription saved = prescriptionRepository.save(prescription);

        return toResponse(saved);
    }

    @Transactional
    public void supprimer(UUID uuid) {
        Prescription prescription = rechercherEntite(uuid);
        prescriptionRepository.delete(prescription);
    }

    private PrescriptionResponse toResponse(Prescription prescription) {
        return new PrescriptionResponse(
                prescription.getUuid(),
                prescription.getPatientUuid(),
                prescription.getConsultationUuid(),
                prescription.getDatePrescription(),
                prescription.getLignes()
                        .stream()
                        .map(this::toLigneResponse)
                        .toList(),
                prescription.getRecordStatus()
        );
    }

    private LignePrescriptionResponse toLigneResponse(LignePrescription ligne) {
        MedicamentPrescritResponse medicament = referentielRestService.findMedicamentPrescritByUuid(ligne.getMedicamentUuid());
        return new LignePrescriptionResponse(
                ligne.getUuid(),
                ligne.getMedicamentUuid(),
                medicament.nom(),
                medicament.formeGalenique(),
                ligne.getPosologie(),
                ligne.getVoieAdministration(),
                ligne.getFrequence(),
                ligne.getDuree(),
                ligne.getQuantite(),
                ligne.getInstructions(),
                ligne.getRecordStatus()
        );
    }

    private LignePrescription creerLigne(CreerLignePrescriptionRequest request) {
        referentielRestService.verifierMedicament(request.medicamentUuid());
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
        referentielRestService.verifierMedicament(request.medicamentUuid());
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

    private Prescription rechercherEntite(UUID uuid) {
        return prescriptionRepository.findByUuid(uuid)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Prescription introuvable : " + uuid
                ));
    }
}