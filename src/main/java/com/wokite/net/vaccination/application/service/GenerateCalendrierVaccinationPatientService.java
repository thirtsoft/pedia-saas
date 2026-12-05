package com.wokite.net.vaccination.application.service;

import com.wokite.net.referentiel.domain.model.Etat;
import com.wokite.net.referentiel.domain.model.VaccinReferentiel;
import com.wokite.net.referentiel.domain.repository.EtatRepository;
import com.wokite.net.referentiel.domain.repository.VaccinReferentielRepository;
import com.wokite.net.shared.web.error.BusinessException;
import com.wokite.net.shared.web.error.ErrorCode;
import com.wokite.net.vaccination.application.dto.VaccinationPatientResponse;
import com.wokite.net.vaccination.domain.model.VaccinationPatient;
import com.wokite.net.vaccination.domain.repository.VaccinationPatientRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class GenerateCalendrierVaccinationPatientService {

    private static final String ETAT_A_FAIRE = "A_FAIRE";
    private static final String ETAT_EN_RETARD = "EN_RETARD";

    private final VaccinationPatientRepository vaccinationRepository;
    private final VaccinReferentielRepository vaccinReferentielRepository;
    private final EtatRepository etatRepository;

    @Transactional
    public List<VaccinationPatientResponse> genererCalendrier(UUID patientUuid, LocalDate dateNaissance) {
        List<VaccinReferentiel> references = vaccinReferentielRepository.rechercherApplicables(dateNaissance);

        LocalDate aujourdHui = LocalDate.now();

        List<VaccinReferentiel> referencesANouvellesVaccinations = references
                .stream()
                .filter(reference ->
                        !vaccinationRepository.existsByPatientUuidAndVaccinReferentielUuid(
                                patientUuid, reference.getUuid()))
                .toList();

        if (referencesANouvellesVaccinations.isEmpty()) {
            return List.of();
        }

        Etat etatAFaire = rechercherEtat(ETAT_A_FAIRE);
        Etat etatEnRetard = rechercherEtat(ETAT_EN_RETARD);

        List<VaccinationPatient> vaccinations = referencesANouvellesVaccinations.stream()
                .map(reference -> construireVaccination(
                        patientUuid, dateNaissance,
                        aujourdHui, etatAFaire,
                        etatEnRetard, reference
                ))
                .toList();

        return vaccinationRepository.saveAll(vaccinations)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    private VaccinationPatient construireVaccination(
            UUID patientUuid,
            LocalDate dateNaissance,
            LocalDate aujourdHui,
            Etat etatAFaire,
            Etat etatEnRetard,
            VaccinReferentiel reference
    ) {
        LocalDate datePrevue = calculerDatePrevue(dateNaissance, reference);
        UUID etatUuid = datePrevue.isAfter(aujourdHui) ? etatAFaire.getUuid() : etatEnRetard.getUuid();
        return VaccinationPatient.builder()
                .patientUuid(patientUuid)
                .vaccinReferentielUuid(reference.getUuid())
                .nomVaccin(reference.getLibelle())
                .numeroDose(reference.getNumeroDose())
                .datePrevue(datePrevue)
                .etatUuid(etatUuid)
                .build();
    }

    private LocalDate calculerDatePrevue(LocalDate dateNaissance, VaccinReferentiel reference) {
        return switch (reference.getUniteAge()) {
            case JOURS -> dateNaissance.plusDays(reference.getAgeRecommande());
            case SEMAINES -> dateNaissance.plusWeeks(reference.getAgeRecommande());
            case MOIS -> dateNaissance.plusMonths(reference.getAgeRecommande());
        };
    }

    private Etat rechercherEtat(String code) {
        return etatRepository.findByCode(code).orElseThrow(() -> new BusinessException(
                ErrorCode.RESOURCE_NOT_FOUND,
                "État de vaccination introuvable : " + code
        ));
    }

    private VaccinationPatientResponse toResponse(VaccinationPatient vaccination) {
        Etat etat = etatRepository.findByUuid(vaccination.getEtatUuid()).orElseThrow(() -> new BusinessException(
                ErrorCode.RESOURCE_NOT_FOUND,
                "État de vaccination introuvable."
        ));

        return new VaccinationPatientResponse(
                vaccination.getUuid(),
                vaccination.getPatientUuid(),
                vaccination.getVaccinReferentielUuid(),
                vaccination.getNomVaccin(),
                vaccination.getNumeroDose(),
                vaccination.getDatePrevue(),
                vaccination.getDateAdministration(),
                vaccination.getEtatUuid(),
                etat.getCode(),
                etat.getLibelle(),
                vaccination.getNumeroLot(),
                vaccination.getSiteInjection(),
                vaccination.getRemarque()
        );
    }
}