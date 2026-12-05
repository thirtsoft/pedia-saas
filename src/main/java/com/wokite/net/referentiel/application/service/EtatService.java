package com.wokite.net.referentiel.application.service;

import com.wokite.net.referentiel.application.dto.EtatResponse;
import com.wokite.net.referentiel.domain.repository.EtatRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class EtatService {

    private static final List<String> CODES_ETATS_VACCINATION = List.of(
            "A_FAIRE", "EN_RETARD", "ADMINISTREE", "NON_FAITE", "REFUSEE"
    );

    private static final List<String> CODES_ETATS_RENDEZ_VOUS = List.of(
            "PLANIFIE", "ACCEPTE", "REPORTE", "ANNULE", "REFUSEE"
    );

    private final EtatRepository etatRepository;

    public List<EtatResponse> rechercherEtatsRendezVous() {
        return etatRepository.findByCodeIn(CODES_ETATS_RENDEZ_VOUS)
                .stream()
                .map(etat -> new EtatResponse(etat.getUuid(), etat.getCode(), etat.getLibelle()))
                .toList();
    }

    public List<EtatResponse> rechercherEtatsVaccination() {
        return etatRepository.findByCodeIn(CODES_ETATS_VACCINATION)
                .stream()
                .map(etat -> new EtatResponse(etat.getUuid(), etat.getCode(), etat.getLibelle()))
                .toList();
    }
}