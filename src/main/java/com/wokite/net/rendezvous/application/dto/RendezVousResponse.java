package com.wokite.net.rendezvous.application.dto;

import com.wokite.net.rendezvous.domain.model.TypeRendezVous;

import java.time.LocalDateTime;
import java.util.UUID;

public record RendezVousResponse(

        UUID uuid,

        UUID patientUuid,

        UUID medecinUuid,

        LocalDateTime dateHeureDebut,

        LocalDateTime dateHeureFin,

        Integer dureeMinutes,

        TypeRendezVous typeRendezVous,

        String motif,

        String note,

        UUID etatUuid,

        String etatCode,

        String etatLibelle
) {
}