package com.wokite.net.vaccination.web;

import com.wokite.net.vaccination.application.dto.CreerVaccinationPatientRequest;
import com.wokite.net.vaccination.application.dto.ModifierVaccinationPatientRequest;
import com.wokite.net.vaccination.application.dto.VaccinationPatientHistoriqueResponse;
import com.wokite.net.vaccination.application.dto.VaccinationPatientResponse;
import com.wokite.net.vaccination.application.service.VaccinationPatientService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/vaccinations")
@RequiredArgsConstructor
public class VaccinationPatientController {

    private final VaccinationPatientService service;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public VaccinationPatientResponse creer(@Valid @RequestBody CreerVaccinationPatientRequest request) {
        return service.creer(request);
    }

    @PutMapping("/{uuid}")
    public VaccinationPatientResponse modifier(@PathVariable UUID uuid, @Valid @RequestBody ModifierVaccinationPatientRequest request) {
        return service.modifier(uuid, request);
    }

    @GetMapping("/{uuid}")
    public VaccinationPatientResponse rechercherParUuid(@PathVariable UUID uuid) {
        return service.rechercherParUuid(uuid);
    }

    @GetMapping("/patient/{patientUuid}")
    public List<VaccinationPatientResponse> rechercherParPatient(@PathVariable UUID patientUuid) {
        return service.rechercherParPatient(patientUuid);
    }

    @GetMapping("/{uuid}/historique")
    public List<VaccinationPatientHistoriqueResponse> rechercherHistorique(@PathVariable UUID uuid) {
        return service.rechercherHistorique(uuid);
    }


}