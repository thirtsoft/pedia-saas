package com.wokite.net.referentiel.application.service;

import com.wokite.net.referentiel.application.dto.CreerVaccinReferentielRequest;
import com.wokite.net.referentiel.application.dto.ModifierVaccinReferentielRequest;
import com.wokite.net.referentiel.application.dto.VaccinReferentielResponse;
import com.wokite.net.referentiel.domain.model.VaccinReferentiel;
import com.wokite.net.referentiel.domain.repository.VaccinReferentielRepository;
import com.wokite.net.shared.web.error.BusinessException;
import com.wokite.net.shared.web.error.ErrorCode;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class VaccinReferentielService {

    private final VaccinReferentielRepository repository;

    public VaccinReferentielResponse creer(CreerVaccinReferentielRequest request) {
        if (repository.existsByCodeAndVersionCalendrier(request.code(), request.versionCalendrier())) {
            throw new BusinessException(
                    ErrorCode.VALIDATION_ERROR,
                    "Un vaccin référentiel existe déjà avec le code "
                            + request.code()
                            + " pour la version du calendrier "
                            + request.versionCalendrier()
            );
        }

        validerPeriode(request.dateDebutApplication(), request.dateFinApplication());

        VaccinReferentiel vaccin = new VaccinReferentiel();
        vaccin.setCode(request.code());
        vaccin.setLibelle(request.libelle());
        vaccin.setNumeroDose(request.numeroDose());
        vaccin.setCategorie(request.categorie());
        vaccin.setAgeRecommande(request.ageRecommande());
        vaccin.setUniteAge(request.uniteAge());
        vaccin.setOrdre(request.ordre());
        vaccin.setVersionCalendrier(request.versionCalendrier());
        vaccin.setDateDebutApplication(request.dateDebutApplication());
        vaccin.setDateFinApplication(request.dateFinApplication());
        vaccin.setGenereAutomatiquement(request.genereAutomatiquement());

        return toResponse(repository.save(vaccin));
    }

    public VaccinReferentielResponse modifier(UUID uuid, ModifierVaccinReferentielRequest request) {
        VaccinReferentiel vaccin = rechercherEntite(uuid);

        validerPeriode(request.dateDebutApplication(), request.dateFinApplication());
        vaccin.setLibelle(request.libelle());
        vaccin.setNumeroDose(request.numeroDose());
        vaccin.setCategorie(request.categorie());
        vaccin.setAgeRecommande(request.ageRecommande());
        vaccin.setUniteAge(request.uniteAge());
        vaccin.setOrdre(request.ordre());
        vaccin.setVersionCalendrier(request.versionCalendrier());
        vaccin.setDateDebutApplication(request.dateDebutApplication());
        vaccin.setDateFinApplication(request.dateFinApplication());
        vaccin.setGenereAutomatiquement(request.genereAutomatiquement());

        return toResponse(repository.save(vaccin));
    }

    public VaccinReferentielResponse rechercherParUuid(UUID uuid) {
        return toResponse(rechercherEntite(uuid));
    }

    public List<VaccinReferentielResponse> rechercherTous() {
        return repository.findAllByOrderByOrdreAsc()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public List<VaccinReferentiel> rechercherApplicables(LocalDate dateNaissance) {
        return repository.rechercherApplicables(dateNaissance);
    }

    private VaccinReferentiel rechercherEntite(UUID uuid) {
        return repository.findByUuid(uuid).orElseThrow(() -> new BusinessException(
                ErrorCode.RESOURCE_NOT_FOUND,
                "Vaccin référentiel introuvable."
        ));
    }

    private void validerPeriode(LocalDate debut, LocalDate fin) {
        if (fin != null && fin.isBefore(debut)) {
            throw new BusinessException(
                    ErrorCode.VALIDATION_ERROR,
                    "La date de fin d'application doit être postérieure ou égale à la date de début."
            );
        }
    }

    private VaccinReferentielResponse toResponse(VaccinReferentiel vaccin) {
        return new VaccinReferentielResponse(
                vaccin.getUuid(),
                vaccin.getCode(),
                vaccin.getLibelle(),
                vaccin.getNumeroDose(),
                vaccin.getCategorie(),
                vaccin.getAgeRecommande(),
                vaccin.getUniteAge(),
                vaccin.getOrdre(),
                vaccin.getVersionCalendrier(),
                vaccin.getDateDebutApplication(),
                vaccin.getDateFinApplication(),
                vaccin.isGenereAutomatiquement()
        );
    }
}