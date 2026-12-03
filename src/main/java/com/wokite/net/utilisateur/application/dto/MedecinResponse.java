package com.wokite.net.utilisateur.application.dto;

import java.util.UUID;

public record MedecinResponse(
        UUID uuid,
        String nom,
        String prenom,
        String email
) {
}