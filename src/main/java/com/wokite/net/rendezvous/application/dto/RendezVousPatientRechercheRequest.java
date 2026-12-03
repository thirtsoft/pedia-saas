package com.wokite.net.rendezvous.application.dto;

import com.wokite.net.rendezvous.domain.model.TypeRendezVous;

import java.util.UUID;

public record RendezVousPatientRechercheRequest(
        UUID etatUuid,
        TypeRendezVous typeRendezVous,
        Integer mois,
        Integer annee
) {
}