package com.wokite.net.referentiel.application.dto;

import java.util.UUID;

public record EtatResponse(
        UUID uuid,
        String code,
        String libelle
) {
}