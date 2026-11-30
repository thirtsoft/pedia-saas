package com.wokite.net.patient.domain.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

import java.util.Arrays;

public enum GroupeSanguin {

    A_POSITIF("A+"),
    A_NEGATIF("A-"),
    B_POSITIF("B+"),
    B_NEGATIF("B-"),
    AB_POSITIF("AB+"),
    AB_NEGATIF("AB-"),
    O_POSITIF("O+"),
    O_NEGATIF("O-"),
    INCONNU("Inconnu");

    private final String valeur;

    GroupeSanguin(String valeur) {
        this.valeur = valeur;
    }

    @JsonValue
    public String getValeur() {
        return valeur;
    }

    @JsonCreator
    public static GroupeSanguin fromValeur(String valeur) {
        return Arrays.stream(values())
                .filter(groupe -> groupe.valeur.equalsIgnoreCase(valeur))
                .findFirst()
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Groupe sanguin invalide : " + valeur
                        )
                );
    }
}