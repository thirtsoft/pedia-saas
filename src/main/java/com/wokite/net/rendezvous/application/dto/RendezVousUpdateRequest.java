package com.wokite.net.rendezvous.application.dto;

import com.wokite.net.rendezvous.domain.model.TypeRendezVous;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;
import java.util.UUID;

public record RendezVousUpdateRequest(

        @NotNull
        UUID patientUuid,

        UUID medecinUuid,

        @NotNull
        @Future
        LocalDateTime dateHeureDebut,

        @NotNull
        @Min(1)
        Integer dureeMinutes,

        @NotNull
        TypeRendezVous typeRendezVous,

        @NotBlank
        @Size(max = 500)
        String motif,

        @Size(max = 1000)
        String note
) {
}