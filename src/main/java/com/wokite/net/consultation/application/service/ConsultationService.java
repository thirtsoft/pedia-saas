package com.wokite.net.consultation.application.service;

import com.wokite.net.consultation.application.dto.ConsultationListeResponse;
import com.wokite.net.consultation.application.dto.ConsultationPatientRechercheRequest;
import com.wokite.net.consultation.application.dto.ConsultationRechercheRequest;
import com.wokite.net.consultation.application.dto.ConsultationResponse;
import com.wokite.net.consultation.application.dto.CreerConsultationRequest;
import com.wokite.net.consultation.application.dto.ModifierConsultationRequest;
import com.wokite.net.consultation.domain.model.Consultation;
import com.wokite.net.consultation.domain.model.StatutConsultation;
import com.wokite.net.consultation.domain.repository.ConsultationRepository;
import com.wokite.net.shared.persistence.RecordStatus;
import com.wokite.net.shared.security.service.CommonService;
import com.wokite.net.shared.web.error.BusinessException;
import com.wokite.net.shared.web.error.ErrorCode;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ConsultationService {

    private final ConsultationRepository consultationRepository;
    private final CommonService commonService;

    public Page<ConsultationListeResponse> rechercherParPatient(ConsultationPatientRechercheRequest request, Pageable pageable) {
        return consultationRepository.rechercherParPatient(
                request.getPatientUuid(),
                RecordStatus.ACTIVE,
                request.getTypeConsultation(),
                request.getStatutConsultation(),
                request.getAnnee(),
                request.getMois(),
                pageable
        ).map(this::toListeResponse);
    }

    public Page<ConsultationListeResponse> rechercher(ConsultationRechercheRequest criteria, Pageable pageable) {
        verifierFiltresDate(criteria);
        UUID medecinUuid = commonService.getCurrentUserUuid();
        return consultationRepository.rechercher(
                        medecinUuid, RecordStatus.ACTIVE,
                        criteria.typeConsultation(),
                        criteria.statutConsultation(),
                        criteria.annee(), criteria.mois(),
                        pageable
                )
                .map(this::toListeResponse);
    }

    private void verifierFiltresDate(ConsultationRechercheRequest criteria) {
        if (criteria.mois() != null && (criteria.mois() < 1 || criteria.mois() > 12)) {
            throw new BusinessException(
                    ErrorCode.VALIDATION_ERROR,
                    "Le mois doit être compris entre 1 et 12."
            );
        }

        if (criteria.annee() != null && (criteria.annee() < 2000 || criteria.annee() > 2100)) {
            throw new BusinessException(
                    ErrorCode.VALIDATION_ERROR,
                    "L'année est invalide."
            );
        }
    }

    public List<ConsultationListeResponse> rechercherParPatient(UUID patientUuid) {
        return consultationRepository.findByPatientUuidAndRecordStatusOrderByDateConsultationDesc(
                        patientUuid, RecordStatus.ACTIVE)
                .stream()
                .map(this::toListeResponse)
                .toList();
    }

    public List<ConsultationListeResponse> rechercherParMedecin() {
        UUID medecinUuid = commonService.getCurrentUserUuid();
        return consultationRepository.findByMedecinUuidAndRecordStatusOrderByDateConsultationDesc(
                        medecinUuid, RecordStatus.ACTIVE)
                .stream()
                .map(this::toListeResponse)
                .toList();
    }

    public List<ConsultationListeResponse> rechercherDernieresParPatient(UUID patientUuid) {
        return consultationRepository.findTop5ByPatientUuidAndRecordStatusOrderByDateConsultationDesc(
                        patientUuid, RecordStatus.ACTIVE)
                .stream()
                .map(this::toListeResponse)
                .toList();
    }

    public ConsultationResponse rechercherParUuid(UUID uuid) {
        return toResponse(getConsultation(uuid));
    }

    public ConsultationResponse demarrer(CreerConsultationRequest request) {
        if (request.rendezVousUuid() != null
                && consultationRepository.existsByRendezVousUuidAndRecordStatus(
                request.rendezVousUuid(), RecordStatus.ACTIVE)) {
            throw new BusinessException(
                    ErrorCode.CONFLICT,
                    "Une consultation existe déjà pour ce rendez-vous."
            );
        }
        UUID medecinUuid = commonService.getCurrentUserUuid();
        Consultation consultation = new Consultation();
        consultation.setPatientUuid(request.patientUuid());
        consultation.setMedecinUuid(medecinUuid);
        consultation.setRendezVousUuid(request.rendezVousUuid());
        consultation.setDateConsultation(request.dateConsultation());
        consultation.setTypeConsultation(request.typeConsultation());
        consultation.setStatutConsultation(StatutConsultation.EN_COURS);
        consultation.setMotif(request.motif());
        consultation.setAnamnese(request.anamnese());
        consultation.setExamenClinique(request.examenClinique());
        consultation.setDiagnostic(request.diagnostic());
        consultation.setConduiteATenir(request.conduiteATenir());
        consultation.setPoidsKg(request.poidsKg());
        consultation.setTailleCm(request.tailleCm());
        consultation.setPerimetreCranienCm(request.perimetreCranienCm());
        consultation.setTemperatureCelsius(request.temperatureCelsius());
        return toResponse(consultationRepository.saveAndFlush(consultation));
    }

    public void modifier(UUID uuid, ModifierConsultationRequest request) {
        Consultation consultation = getConsultation(uuid);
        verifierConsultationModifiable(consultation);
        consultation.setDateConsultation(request.dateConsultation());
        consultation.setTypeConsultation(request.typeConsultation());
        consultation.setMotif(request.motif());
        consultation.setAnamnese(request.anamnese());
        consultation.setExamenClinique(request.examenClinique());
        consultation.setDiagnostic(request.diagnostic());
        consultation.setConduiteATenir(request.conduiteATenir());
        consultation.setPoidsKg(request.poidsKg());
        consultation.setTailleCm(request.tailleCm());
        consultation.setPerimetreCranienCm(request.perimetreCranienCm());
        consultation.setTemperatureCelsius(request.temperatureCelsius());

        consultationRepository.save(consultation);
    }

    public void terminer(UUID uuid) {
        Consultation consultation = getConsultation(uuid);
        if (consultation.getStatutConsultation() == StatutConsultation.TERMINEE) {
            throw new BusinessException(
                    ErrorCode.BUSINESS_ERROR,
                    "La consultation est déjà terminée."
            );
        }
        if (consultation.getStatutConsultation() == StatutConsultation.ANNULEE) {
            throw new BusinessException(
                    ErrorCode.BUSINESS_ERROR,
                    "Une consultation annulée ne peut pas être terminée."
            );
        }
        verifierAvantFinalisation(consultation);
        consultation.setStatutConsultation(StatutConsultation.TERMINEE);
        consultationRepository.save(consultation);
    }

    public void annuler(UUID uuid) {
        Consultation consultation = getConsultation(uuid);
        if (consultation.getStatutConsultation() == StatutConsultation.TERMINEE) {
            throw new BusinessException(
                    ErrorCode.BUSINESS_ERROR,
                    "Une consultation terminée ne peut pas être annulée."
            );
        }

        if (consultation.getStatutConsultation() == StatutConsultation.ANNULEE) {
            throw new BusinessException(
                    ErrorCode.BUSINESS_ERROR,
                    "La consultation est déjà annulée."
            );
        }

        consultation.setStatutConsultation(StatutConsultation.ANNULEE);
        consultationRepository.save(consultation);
    }

    public void supprimer(UUID uuid) {
        Consultation consultation = getConsultation(uuid);
        if (consultation.getStatutConsultation() == StatutConsultation.TERMINEE) {
            throw new BusinessException(
                    ErrorCode.BUSINESS_ERROR,
                    "Une consultation terminée ne peut pas être supprimée."
            );
        }
        consultation.setRecordStatus(RecordStatus.DELETED);
        consultationRepository.save(consultation);
    }

    public List<ConsultationListeResponse> rechercherParPatientEtStatut(UUID patientUuid, StatutConsultation statut) {
        return consultationRepository.findByPatientUuidAndStatutConsultationAndRecordStatusOrderByDateConsultationDesc(
                        patientUuid, statut, RecordStatus.ACTIVE)
                .stream()
                .map(this::toListeResponse)
                .toList();
    }

    private Consultation getConsultation(UUID uuid) {
        return consultationRepository.findByUuidAndRecordStatus(
                uuid, RecordStatus.ACTIVE).orElseThrow(() ->
                new BusinessException(
                        ErrorCode.RESOURCE_NOT_FOUND,
                        "Consultation introuvable."
                )
        );
    }

    private void verifierConsultationModifiable(Consultation consultation) {
        if (consultation.getStatutConsultation() == StatutConsultation.TERMINEE) {
            throw new BusinessException(
                    ErrorCode.BUSINESS_ERROR,
                    "Une consultation terminée ne peut plus être modifiée."
            );
        }

        if (consultation.getStatutConsultation() == StatutConsultation.ANNULEE) {
            throw new BusinessException(
                    ErrorCode.BUSINESS_ERROR,
                    "Une consultation annulée ne peut plus être modifiée."
            );
        }
    }

    private void verifierAvantFinalisation(Consultation consultation) {
        if (consultation.getPatientUuid() == null) {
            throw new BusinessException(
                    ErrorCode.BUSINESS_ERROR,
                    "Le patient est obligatoire pour terminer la consultation."
            );
        }

        if (consultation.getMedecinUuid() == null) {
            throw new BusinessException(
                    ErrorCode.BUSINESS_ERROR,
                    "Le médecin est obligatoire pour terminer la consultation."
            );
        }

        if (consultation.getDateConsultation() == null) {
            throw new BusinessException(
                    ErrorCode.BUSINESS_ERROR,
                    "La date de consultation est obligatoire."
            );
        }

        if (consultation.getTypeConsultation() == null) {
            throw new BusinessException(
                    ErrorCode.BUSINESS_ERROR,
                    "Le type de consultation est obligatoire."
            );
        }

        if (consultation.getMotif() == null || consultation.getMotif().isBlank()) {
            throw new BusinessException(
                    ErrorCode.BUSINESS_ERROR,
                    "Le motif de consultation est obligatoire."
            );
        }
    }

    private ConsultationResponse toResponse(Consultation consultation) {
        return new ConsultationResponse(
                consultation.getUuid(),
                consultation.getPatientUuid(),
                consultation.getMedecinUuid(),
                consultation.getRendezVousUuid(),
                consultation.getDateConsultation(),
                consultation.getTypeConsultation(),
                consultation.getStatutConsultation(),
                consultation.getMotif(),
                consultation.getAnamnese(),
                consultation.getExamenClinique(),
                consultation.getDiagnostic(),
                consultation.getConduiteATenir(),
                consultation.getPoidsKg(),
                consultation.getTailleCm(),
                consultation.getPerimetreCranienCm(),
                consultation.getTemperatureCelsius(),
                consultation.getRecordStatus()
        );
    }

    private ConsultationListeResponse toListeResponse(Consultation consultation) {
        return new ConsultationListeResponse(
                consultation.getUuid(),
                consultation.getDateConsultation(),
                consultation.getTypeConsultation(),
                consultation.getMotif(),
                consultation.getStatutConsultation(),
                consultation.getRecordStatus()
        );
    }
}