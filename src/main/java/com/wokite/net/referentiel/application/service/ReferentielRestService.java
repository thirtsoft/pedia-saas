package com.wokite.net.referentiel.application.service;

import com.wokite.net.referentiel.application.dto.MedicamentPrescritResponse;
import com.wokite.net.referentiel.domain.model.Medicament;
import com.wokite.net.referentiel.domain.repository.MedicamentRepository;
import com.wokite.net.shared.web.error.BusinessException;
import com.wokite.net.shared.web.error.ErrorCode;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ReferentielRestService {

    private final MedicamentRepository medicamentRepository;

    public void verifierMedicament(UUID medicamentUuid) {
        if (!medicamentRepository.existsByUuid(medicamentUuid)) {
            throw new BusinessException(
                    ErrorCode.RESOURCE_NOT_FOUND,
                    "Médicament introuvable : " + medicamentUuid
            );
        }
    }

    public MedicamentPrescritResponse findMedicamentPrescritByUuid(UUID medicamentUuid) {
        Medicament medicament = rechercherMedicationParSonUuid(medicamentUuid);
        return MedicamentPrescritResponse.from(medicament);
    }

    private Medicament rechercherMedicationParSonUuid(UUID uuid) {
        return medicamentRepository.findByUuid(uuid).orElseThrow(() -> new BusinessException(
                ErrorCode.RESOURCE_NOT_FOUND,
                "Vaccin référentiel introuvable."
        ));
    }

}