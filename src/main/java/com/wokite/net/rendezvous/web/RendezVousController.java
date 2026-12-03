package com.wokite.net.rendezvous.web;

import com.wokite.net.rendezvous.application.dto.RendezVousCreateRequest;
import com.wokite.net.rendezvous.application.dto.RendezVousPatientRechercheRequest;
import com.wokite.net.rendezvous.application.dto.RendezVousRechercheRequest;
import com.wokite.net.rendezvous.application.dto.RendezVousResponse;
import com.wokite.net.rendezvous.application.dto.RendezVousUpdateRequest;
import com.wokite.net.rendezvous.application.service.RendezVousService;
import com.wokite.net.shared.web.response.ResponseVO;
import com.wokite.net.shared.web.response.ResponseVOBuilder;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/rendez-vous")
@RequiredArgsConstructor
public class RendezVousController {

    private final RendezVousService rendezVousService;

    @PostMapping
    public ResponseEntity<RendezVousResponse> creer(@Valid @RequestBody RendezVousCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(rendezVousService.creer(request));
    }

    @GetMapping("/{uuid}")
    public ResponseEntity<RendezVousResponse> rechercher(@PathVariable UUID uuid) {
        return ResponseEntity.ok(rendezVousService.rechercherParUuid(uuid));
    }

    @PutMapping("/{uuid}")
    public ResponseEntity<RendezVousResponse> modifier(@PathVariable UUID uuid, @Valid @RequestBody RendezVousUpdateRequest request) {
        return ResponseEntity.ok(rendezVousService.modifier(uuid, request));
    }

    @PostMapping("/recherche")
    public ResponseVO<Page<RendezVousResponse>> rechercher(
            @Valid @RequestBody RendezVousRechercheRequest request,
            Pageable pageable
    ) {
        return new ResponseVOBuilder<Page<RendezVousResponse>>()
                .addData(rendezVousService.rechercher(request, pageable))
                .build();
    }

    @PostMapping("/patient/{patientUuid}/recherche")
    public ResponseVO<Page<RendezVousResponse>> rechercherParPatient(
            @PathVariable UUID patientUuid,
            @Valid @RequestBody RendezVousPatientRechercheRequest request,
            Pageable pageable
    ) {
        return new ResponseVOBuilder<Page<RendezVousResponse>>()
                .addData(rendezVousService.rechercherParPatient(patientUuid, request, pageable))
                .build();
    }

    @DeleteMapping("/{uuid}")
    public ResponseEntity<Void> supprimer(@PathVariable UUID uuid) {
        rendezVousService.supprimer(uuid);
        return ResponseEntity.noContent().build();
    }
}