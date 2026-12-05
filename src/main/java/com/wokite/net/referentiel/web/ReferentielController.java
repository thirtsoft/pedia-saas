package com.wokite.net.referentiel.web;

import com.wokite.net.referentiel.application.dto.CreerMedicamentRequest;
import com.wokite.net.referentiel.application.dto.CreerVaccinReferentielRequest;
import com.wokite.net.referentiel.application.dto.EtatResponse;
import com.wokite.net.referentiel.application.dto.MedicamentResponse;
import com.wokite.net.referentiel.application.dto.ModifierMedicamentRequest;
import com.wokite.net.referentiel.application.dto.ModifierVaccinReferentielRequest;
import com.wokite.net.referentiel.application.dto.VaccinReferentielResponse;
import com.wokite.net.referentiel.application.service.EtatService;
import com.wokite.net.referentiel.application.service.MedicamentService;
import com.wokite.net.referentiel.application.service.VaccinReferentielService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/referentiel")
@RequiredArgsConstructor
public class ReferentielController {

    private final MedicamentService service;
    private final VaccinReferentielService vaccinReferentielService;
    private final EtatService etatService;

    @PostMapping("/medicaments")
    @ResponseStatus(HttpStatus.CREATED)
    public MedicamentResponse creer(@Valid @RequestBody CreerMedicamentRequest request) {
        return service.creer(request);
    }

    @GetMapping("/medicaments/{uuid}")
    public MedicamentResponse rechercherParUuid(@PathVariable UUID uuid) {
        return service.rechercherParUuid(uuid);
    }

    @GetMapping("/medicaments")
    public Page<MedicamentResponse> rechercher(@RequestParam(required = false) String recherche, Pageable pageable) {
        return service.rechercher(recherche, pageable);
    }

    @PutMapping("/medicaments/{uuid}")
    public MedicamentResponse modifier(@PathVariable UUID uuid, @Valid @RequestBody ModifierMedicamentRequest request) {
        return service.modifier(uuid, request);
    }

    @DeleteMapping("/medicaments/{uuid}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimer(@PathVariable UUID uuid) {
        service.supprimer(uuid);
    }


    @PostMapping("/vaccins")
    @ResponseStatus(HttpStatus.CREATED)
    public VaccinReferentielResponse creer(@Valid @RequestBody CreerVaccinReferentielRequest request) {
        return vaccinReferentielService.creer(request);
    }

    @PutMapping("/vaccins/{uuid}")
    public VaccinReferentielResponse modifier(
            @PathVariable UUID uuid,
            @Valid @RequestBody ModifierVaccinReferentielRequest request
    ) {
        return vaccinReferentielService.modifier(uuid, request);
    }

    @GetMapping("/vaccins")
    public List<VaccinReferentielResponse> rechercherTous() {
        return vaccinReferentielService.rechercherTous();
    }

    @GetMapping("/vaccins/{uuid}")
    public VaccinReferentielResponse rechercherVaccinReferentielParUuid(@PathVariable UUID uuid) {
        return vaccinReferentielService.rechercherParUuid(uuid);
    }

    @GetMapping("/etats-vaccinations")
    public List<EtatResponse> rechercherEtatsVaccination() {
        return etatService.rechercherEtatsVaccination();
    }
}