package com.wokite.net.mesurecroissance.web;

import com.wokite.net.mesurecroissance.application.dto.CreerMesureCroissanceRequest;
import com.wokite.net.mesurecroissance.application.dto.MesureCroissanceResponse;
import com.wokite.net.mesurecroissance.application.dto.ModifierMesureCroissanceRequest;
import com.wokite.net.mesurecroissance.application.service.MesureCroissanceService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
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
@RequestMapping("/mesures-croissance")
@RequiredArgsConstructor
public class MesureCroissanceController {

    private final MesureCroissanceService service;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public MesureCroissanceResponse creer(@Valid @RequestBody CreerMesureCroissanceRequest request) {
        return service.creer(request);
    }

    @GetMapping("/{uuid}")
    @ResponseStatus(HttpStatus.OK)
    public MesureCroissanceResponse rechercherParUuid(@PathVariable UUID uuid) {
        return service.rechercherParUuid(uuid);
    }

    @GetMapping("/patient/{patientUuid}")
    @ResponseStatus(HttpStatus.OK)
    public List<MesureCroissanceResponse> rechercherParPatient(@PathVariable UUID patientUuid) {
        return service.rechercherParPatient(patientUuid);
    }

    @GetMapping("/patient/{patientUuid}/dernieres")
    @ResponseStatus(HttpStatus.OK)
    public List<MesureCroissanceResponse> rechercherDernieresParPatient(@PathVariable UUID patientUuid) {
        return service.rechercherDernieresParPatient(patientUuid);
    }

    @PutMapping("/{uuid}")
    @ResponseStatus(HttpStatus.OK)
    public MesureCroissanceResponse modifier(@PathVariable UUID uuid, @Valid @RequestBody ModifierMesureCroissanceRequest request) {
        return service.modifier(uuid, request);
    }

    @DeleteMapping("/{uuid}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimer(@PathVariable UUID uuid) {
        service.supprimer(uuid);
    }
}