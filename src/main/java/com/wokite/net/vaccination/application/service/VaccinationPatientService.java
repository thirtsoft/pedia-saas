package com.wokite.net.vaccination.application.service;

import com.wokite.net.referentiel.domain.model.Etat;
import com.wokite.net.referentiel.domain.repository.EtatRepository;
import com.wokite.net.shared.security.service.CommonService;
import com.wokite.net.shared.web.error.BusinessException;
import com.wokite.net.shared.web.error.ErrorCode;
import com.wokite.net.vaccination.application.dto.CreerVaccinationPatientRequest;
import com.wokite.net.vaccination.application.dto.ModifierVaccinationPatientRequest;
import com.wokite.net.vaccination.application.dto.VaccinationPatientHistoriqueResponse;
import com.wokite.net.vaccination.application.dto.VaccinationPatientResponse;
import com.wokite.net.vaccination.domain.model.VaccinationPatient;
import com.wokite.net.vaccination.domain.model.VaccinationPatientHistorique;
import com.wokite.net.vaccination.domain.repository.VaccinationPatientHistoriqueRepository;
import com.wokite.net.vaccination.domain.repository.VaccinationPatientRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class VaccinationPatientService {

    private static final String ETAT_ADMINISTREE = "ADMINISTREE";
    private static final String ETAT_NON_FAITE = "NON_FAITE";
    private static final String ETAT_REFUSEE = "REFUSEE";

    private final VaccinationPatientRepository vaccinationRepository;
    private final VaccinationPatientHistoriqueRepository historiqueRepository;
    private final EtatRepository etatRepository;
    private final CommonService commonService;

    @Transactional
    public VaccinationPatientResponse creer(CreerVaccinationPatientRequest request) {
        Etat etat = rechercherEtat(request.etatUuid());
        verifierMotifEtat(etat.getCode(), request.remarque());
        VaccinationPatient vaccination = VaccinationPatient.builder()
                .patientUuid(request.patientUuid())
                .vaccinReferentielUuid(request.vaccinReferentielUuid())
                .nomVaccin(request.nomVaccin())
                .numeroDose(request.numeroDose())
                .datePrevue(request.datePrevue())
                .dateAdministration(request.dateAdministration())
                .etatUuid(request.etatUuid())
                .numeroLot(request.numeroLot())
                .siteInjection(request.siteInjection())
                .remarque(request.remarque())
                .build();

        VaccinationPatient vaccinationSaved = vaccinationRepository.save(vaccination);
        enregistrerHistorique(vaccinationSaved, null);
        return toResponse(vaccinationSaved);
    }

    @Transactional
    public VaccinationPatientResponse modifier(UUID uuid, ModifierVaccinationPatientRequest request) {
        VaccinationPatient vaccination = rechercherEntite(uuid);
        Etat ancienEtat = rechercherEtat(vaccination.getEtatUuid());
        Etat nouvelEtat = rechercherEtat(request.etatUuid());
        verifierEtatNonTerminal(ancienEtat);
        verifierMotifEtat(nouvelEtat.getCode(), request.remarque());
        UUID ancienEtatUuid = vaccination.getEtatUuid();
        vaccination.setDatePrevue(request.datePrevue());
        vaccination.setDateAdministration(request.dateAdministration());
        vaccination.setEtatUuid(request.etatUuid());
        vaccination.setNumeroLot(request.numeroLot());
        vaccination.setSiteInjection(request.siteInjection());
        vaccination.setRemarque(request.remarque());

        VaccinationPatient vaccinationSaved = vaccinationRepository.save(vaccination);

        if (!ancienEtatUuid.equals(request.etatUuid())) {
            enregistrerHistorique(vaccinationSaved, ancienEtatUuid);
        }

        return toResponse(vaccinationSaved);
    }

    public VaccinationPatientResponse rechercherParUuid(UUID uuid) {
        return toResponse(rechercherEntite(uuid));
    }

    public List<VaccinationPatientResponse> rechercherParPatient(UUID patientUuid) {
        return vaccinationRepository.findByPatientUuidOrderByDatePrevueAsc(patientUuid)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    private VaccinationPatient rechercherEntite(UUID uuid) {
        return vaccinationRepository.findByUuid(uuid).orElseThrow(() ->
                new BusinessException(
                        ErrorCode.RESOURCE_NOT_FOUND,
                        "Vaccination du patient introuvable."
                ));
    }

    private Etat rechercherEtat(UUID uuid) {
        return etatRepository.findByUuid(uuid).orElseThrow(() ->
                new BusinessException(
                        ErrorCode.RESOURCE_NOT_FOUND,
                        "État de vaccination introuvable."
                ));
    }

    private void verifierEtatNonTerminal(Etat etat) {
        if (ETAT_ADMINISTREE.equals(etat.getCode())
                || ETAT_NON_FAITE.equals(etat.getCode())
                || ETAT_REFUSEE.equals(etat.getCode())) {

            throw new BusinessException(
                    ErrorCode.BUSINESS_ERROR,
                    "Cette vaccination est dans un état final et ne peut plus être modifiée."
            );
        }
    }

    private void verifierMotifEtat(String codeEtat, String remarque) {
        if ((ETAT_NON_FAITE.equals(codeEtat) || ETAT_REFUSEE.equals(codeEtat))
                && (remarque == null || remarque.isBlank())) {

            throw new BusinessException(
                    ErrorCode.BUSINESS_ERROR,
                    "Un motif est obligatoire pour une vaccination non faite ou refusée."
            );
        }
    }

    private void enregistrerHistorique(VaccinationPatient vaccination, UUID ancienEtatUuid) {
        VaccinationPatientHistorique historique = VaccinationPatientHistorique.builder()
                .vaccinationPatientUuid(vaccination.getUuid())
                .ancienEtatUuid(ancienEtatUuid)
                .nouvelEtatUuid(vaccination.getEtatUuid())
                .datePrevue(vaccination.getDatePrevue())
                .dateAdministration(vaccination.getDateAdministration())
                .remarque(vaccination.getRemarque())
                .dateChangement(LocalDateTime.now(ZoneOffset.UTC))
                .utilisateurUuid(commonService.getCurrentUserUuid())
                .build();

        historiqueRepository.save(historique);
    }

    public List<VaccinationPatientHistoriqueResponse> rechercherHistorique(UUID vaccinationPatientUuid) {
        rechercherEntite(vaccinationPatientUuid);
        return historiqueRepository.findByVaccinationPatientUuidOrderByDateChangementDesc(vaccinationPatientUuid)
                .stream()
                .map(this::toHistoriqueResponse)
                .toList();
    }

    private VaccinationPatientResponse toResponse(VaccinationPatient vaccination) {
        Etat etat = rechercherEtat(vaccination.getEtatUuid());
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

    private VaccinationPatientHistoriqueResponse toHistoriqueResponse(VaccinationPatientHistorique historique) {
        Etat ancienEtat = historique.getAncienEtatUuid() == null
                ? null : rechercherEtat(historique.getAncienEtatUuid());
        Etat nouvelEtat = rechercherEtat(historique.getNouvelEtatUuid());
        return new VaccinationPatientHistoriqueResponse(
                historique.getUuid(),
                historique.getVaccinationPatientUuid(),
                historique.getAncienEtatUuid(),
                ancienEtat != null ? ancienEtat.getCode() : null,
                ancienEtat != null ? ancienEtat.getLibelle() : null,
                historique.getNouvelEtatUuid(),
                nouvelEtat.getCode(),
                nouvelEtat.getLibelle(),
                historique.getDatePrevue(),
                historique.getDateAdministration(),
                historique.getRemarque(),
                historique.getDateChangement(),
                historique.getUtilisateurUuid()
        );
    }
}