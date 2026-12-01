package com.wokite.net.consultation.controller;

import com.wokite.net.consultation.application.dto.ConsultationListeResponse;
import com.wokite.net.consultation.application.dto.ConsultationPatientRechercheRequest;
import com.wokite.net.consultation.application.dto.ConsultationRechercheRequest;
import com.wokite.net.consultation.application.dto.ConsultationResponse;
import com.wokite.net.consultation.application.dto.CreerConsultationRequest;
import com.wokite.net.consultation.application.dto.ModifierConsultationRequest;
import com.wokite.net.consultation.application.service.ConsultationService;
import com.wokite.net.consultation.domain.model.StatutConsultation;
import com.wokite.net.shared.web.response.ResponseVO;
import com.wokite.net.shared.web.response.ResponseVOBuilder;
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

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/consultations")
@RequiredArgsConstructor
public class ConsultationController {

    private final ConsultationService consultationService;

    @PostMapping("/patient/search/page")
    @ResponseStatus(HttpStatus.OK)
    public ResponseVO<Page<ConsultationListeResponse>> rechercherParPatient(
            @Valid @RequestBody ConsultationPatientRechercheRequest request,
            Pageable pageable
    ) {
        return new ResponseVOBuilder<Page<ConsultationListeResponse>>()
                .addData(consultationService.rechercherParPatient(request, pageable))
                .build();
    }

    @PostMapping("/search/page")
    @ResponseStatus(HttpStatus.OK)
    public ResponseVO<Page<ConsultationListeResponse>> rechercher(@RequestBody ConsultationRechercheRequest request, Pageable pageable) {
        return new ResponseVOBuilder<Page<ConsultationListeResponse>>()
                .addData(consultationService.rechercher(request, pageable))
                .build();
    }

    @GetMapping("/patient/{patientUuid}/dernieres")
    @ResponseStatus(HttpStatus.OK)
    public List<ConsultationListeResponse> rechercherDernieresParPatient(
            @PathVariable UUID patientUuid
    ) {
        return consultationService.rechercherDernieresParPatient(patientUuid);
    }

    @GetMapping("/patient/{patientUuid}")
    @ResponseStatus(HttpStatus.OK)
    public List<ConsultationListeResponse> rechercherParPatient(@PathVariable UUID patientUuid) {
        return consultationService.rechercherParPatient(patientUuid);
    }

    @GetMapping("/patient/{patientUuid}/statut/{statut}")
    @ResponseStatus(HttpStatus.OK)
    public List<ConsultationListeResponse> rechercherParPatientEtStatut(@PathVariable UUID patientUuid, @PathVariable StatutConsultation statut) {
        return consultationService.rechercherParPatientEtStatut(patientUuid, statut);
    }

    @GetMapping("/medecin")
    @ResponseStatus(HttpStatus.OK)
    public List<ConsultationListeResponse> rechercherParMedecin() {
        return consultationService.rechercherParMedecin();
    }

    @GetMapping("/{uuid}")
    @ResponseStatus(HttpStatus.OK)
    public ConsultationResponse rechercherParUuid(@PathVariable UUID uuid) {
        return consultationService.rechercherParUuid(uuid);
    }

    @PostMapping("/demarrer")
    @ResponseStatus(HttpStatus.CREATED)
    public ConsultationResponse demarrer(@Valid @RequestBody CreerConsultationRequest request) {
        return consultationService.demarrer(request);
    }

    @PutMapping("/{uuid}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void modifier(@PathVariable UUID uuid, @Valid @RequestBody ModifierConsultationRequest request) {
        consultationService.modifier(uuid, request);
    }

    @PostMapping("/{uuid}/terminer")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void terminer(@PathVariable UUID uuid) {
        consultationService.terminer(uuid);
    }

    @PostMapping("/{uuid}/annuler")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void annuler(@PathVariable UUID uuid) {
        consultationService.annuler(uuid);
    }

    @DeleteMapping("/{uuid}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimer(@PathVariable UUID uuid) {
        consultationService.supprimer(uuid);
    }
}