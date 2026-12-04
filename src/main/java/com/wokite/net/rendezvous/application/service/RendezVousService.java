package com.wokite.net.rendezvous.application.service;

import com.wokite.net.referentiel.domain.exception.EtatNotFoundException;
import com.wokite.net.referentiel.domain.model.Etat;
import com.wokite.net.referentiel.domain.repository.EtatRepository;
import com.wokite.net.rendezvous.application.dto.RendezVousCreateRequest;
import com.wokite.net.rendezvous.application.dto.RendezVousPatientRechercheRequest;
import com.wokite.net.rendezvous.application.dto.RendezVousRechercheRequest;
import com.wokite.net.rendezvous.application.dto.RendezVousResponse;
import com.wokite.net.rendezvous.application.dto.RendezVousUpdateRequest;
import com.wokite.net.rendezvous.domain.exception.ConflitRendezVousException;
import com.wokite.net.rendezvous.domain.exception.RendezVousNotFoundException;
import com.wokite.net.rendezvous.domain.model.RendezVous;
import com.wokite.net.rendezvous.domain.repository.RendezVousRepository;
import com.wokite.net.shared.security.service.CommonService;
import com.wokite.net.shared.tenant.TenantContext;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class RendezVousService {

    private static final String ETAT_PROGRAMME = "PROGRAMME";

    private final RendezVousRepository rendezVousRepository;
    private final EtatRepository etatRepository;
    private final CommonService commonService;

    public RendezVousResponse creer(RendezVousCreateRequest request) {

        UUID entrepriseUuid = TenantContext.getTenantUuid();

        UUID medecinUuid = request.medecinUuid() != null
                ? request.medecinUuid()
                : commonService.getCurrentUserUuid();

        LocalDateTime dateHeureFin = request.dateHeureDebut().plusMinutes(request.dureeMinutes());

        verifierConflit(
                entrepriseUuid,
                medecinUuid,
                request.patientUuid(),
                request.dateHeureDebut(),
                dateHeureFin,
                null
        );

        Etat etat = etatRepository.findByCode(ETAT_PROGRAMME)
                .orElseThrow(() -> new EtatNotFoundException(ETAT_PROGRAMME));

        RendezVous rendezVous = RendezVous.builder()
                .patientUuid(request.patientUuid())
                .medecinUuid(medecinUuid)
                .dateHeureDebut(request.dateHeureDebut())
                .dureeMinutes(request.dureeMinutes())
                .typeRendezVous(request.typeRendezVous())
                .motif(request.motif())
                .note(request.note())
                .etatUuid(etat.getUuid())
                .build();

        return toResponse(
                rendezVousRepository.save(rendezVous),
                etat
        );
    }

    public RendezVousResponse rechercherParUuid(UUID uuid) {

        RendezVous rendezVous = rendezVousRepository.findByUuid(uuid)
                .orElseThrow(() ->
                        new RendezVousNotFoundException(
                                "Rendez-vous introuvable : " + uuid
                        )
                );

        Etat etat = rechercherEtat(rendezVous.getEtatUuid());

        return toResponse(rendezVous, etat);
    }

    public RendezVousResponse modifier(
            UUID uuid,
            RendezVousUpdateRequest request
    ) {

        RendezVous rendezVous = rendezVousRepository.findByUuid(uuid)
                .orElseThrow(() ->
                        new RendezVousNotFoundException(
                                "Rendez-vous introuvable : " + uuid
                        )
                );

        UUID entrepriseUuid = TenantContext.getTenantUuid();

        UUID medecinUuid = request.medecinUuid() != null
                ? request.medecinUuid()
                : commonService.getCurrentUserUuid();

        LocalDateTime dateHeureFin =
                request.dateHeureDebut().plusMinutes(request.dureeMinutes());

        verifierConflit(
                entrepriseUuid,
                medecinUuid,
                request.patientUuid(),
                request.dateHeureDebut(),
                dateHeureFin,
                uuid
        );

        rendezVous.setPatientUuid(request.patientUuid());
        rendezVous.setMedecinUuid(medecinUuid);
        rendezVous.setDateHeureDebut(request.dateHeureDebut());
        rendezVous.setDureeMinutes(request.dureeMinutes());
        rendezVous.setTypeRendezVous(request.typeRendezVous());
        rendezVous.setMotif(request.motif());
        rendezVous.setNote(request.note());

        Etat etat = rechercherEtat(rendezVous.getEtatUuid());

        return toResponse(
                rendezVousRepository.save(rendezVous),
                etat
        );
    }

    public Page<RendezVousResponse> rechercher(
            RendezVousRechercheRequest request,
            Pageable pageable
    ) {

        UUID entrepriseUuid = TenantContext.getTenantUuid();

        Page<RendezVous> page = rendezVousRepository.rechercher(
                entrepriseUuid,
                request.etatUuid(),
                request.medecinUuid(),
                request.typeRendezVous(),
                request.mois(),
                request.annee(),
                pageable
        );

        return page.map(this::toResponse);
    }

    public Page<RendezVousResponse> rechercherParPatient(
            UUID patientUuid,
            RendezVousPatientRechercheRequest request,
            Pageable pageable
    ) {

        UUID entrepriseUuid = TenantContext.getTenantUuid();

        Page<RendezVous> page = rendezVousRepository.rechercherParPatient(
                entrepriseUuid,
                patientUuid,
                request.etatUuid(),
                request.typeRendezVous(),
                request.mois(),
                request.annee(),
                pageable
        );

        return page.map(this::toResponse);
    }

    public void supprimer(UUID uuid) {

        RendezVous rendezVous = rendezVousRepository.findByUuid(uuid)
                .orElseThrow(() ->
                        new RendezVousNotFoundException(
                                "Rendez-vous introuvable : " + uuid
                        )
                );

        rendezVousRepository.delete(rendezVous);
    }

    private void verifierConflit(
            UUID entrepriseUuid,
            UUID medecinUuid,
            UUID patientUuid,
            LocalDateTime dateHeureDebut,
            LocalDateTime dateHeureFin,
            UUID rendezVousUuid
    ) {

        UUID exclusionUuid = rendezVousUuid != null
                ? rendezVousUuid
                : UUID.fromString("00000000-0000-0000-0000-000000000000");

        boolean conflitMedecin =
                rendezVousRepository.existsConflitMedecin(
                        entrepriseUuid,
                        medecinUuid,
                        dateHeureDebut,
                        dateHeureFin,
                        exclusionUuid
                );

        if (conflitMedecin) {
            throw new ConflitRendezVousException(
                    "Le médecin a déjà un rendez-vous sur cette plage horaire."
            );
        }

        boolean conflitPatient =
                rendezVousRepository.existsConflitPatient(
                        entrepriseUuid,
                        patientUuid,
                        dateHeureDebut,
                        dateHeureFin,
                        exclusionUuid
                );

        if (conflitPatient) {
            throw new ConflitRendezVousException(
                    "Le patient a déjà un rendez-vous sur cette plage horaire."
            );
        }
    }

    private Etat rechercherEtat(UUID etatUuid) {
        return etatRepository.findByUuid(etatUuid)
                .orElseThrow(() ->
                        new EtatNotFoundException(etatUuid.toString())
                );
    }

    private RendezVousResponse toResponse(RendezVous rendezVous) {
        Etat etat = rechercherEtat(rendezVous.getEtatUuid());
        return toResponse(rendezVous, etat);
    }

    private RendezVousResponse toResponse(
            RendezVous rendezVous,
            Etat etat
    ) {
        return new RendezVousResponse(
                rendezVous.getUuid(),
                rendezVous.getPatientUuid(),
                rendezVous.getMedecinUuid(),
                rendezVous.getDateHeureDebut(),
                rendezVous.getDateHeureFin(),
                rendezVous.getDureeMinutes(),
                rendezVous.getTypeRendezVous(),
                rendezVous.getMotif(),
                rendezVous.getNote(),
                rendezVous.getEtatUuid(),
                etat.getCode(),
                etat.getLibelle()
        );
    }
}