package com.wokite.net.prescription.web;

import com.wokite.net.prescription.application.dto.CreerPrescriptionRequest;
import com.wokite.net.prescription.application.dto.ModifierPrescriptionRequest;
import com.wokite.net.prescription.application.dto.PrescriptionResponse;
import com.wokite.net.prescription.application.service.PrescriptionService;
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
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/prescriptions")
@RequiredArgsConstructor
public class PrescriptionController {

    private final PrescriptionService service;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PrescriptionResponse creer(@Valid @RequestBody CreerPrescriptionRequest request) {
        return service.creer(request);
    }

    @GetMapping("/{uuid}")
    public PrescriptionResponse rechercherParUuid(@PathVariable UUID uuid) {
        return service.rechercherParUuid(uuid);
    }

    @GetMapping("/patient/{patientUuid}")
    public Page<PrescriptionResponse> rechercherParPatient(@PathVariable UUID patientUuid, Pageable pageable) {
        return service.rechercherParPatient(patientUuid, pageable);
    }

    @PutMapping("/{uuid}")
    public PrescriptionResponse modifier(@PathVariable UUID uuid, @Valid @RequestBody ModifierPrescriptionRequest request) {
        return service.modifier(uuid, request);
    }

    @DeleteMapping("/{uuid}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimer(@PathVariable UUID uuid) {
        service.supprimer(uuid);
    }
}