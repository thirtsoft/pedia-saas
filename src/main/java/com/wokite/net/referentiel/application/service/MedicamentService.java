package com.wokite.net.referentiel.application.service;

import com.wokite.net.referentiel.application.dto.CreerMedicamentRequest;
import com.wokite.net.referentiel.application.dto.MedicamentResponse;
import com.wokite.net.referentiel.application.dto.ModifierMedicamentRequest;
import com.wokite.net.referentiel.domain.model.Medicament;
import com.wokite.net.referentiel.domain.repository.MedicamentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class MedicamentService {

    private final MedicamentRepository repository;

    public MedicamentResponse creer(CreerMedicamentRequest request) {
        Medicament medicament = new Medicament();
        medicament.setNom(request.nom().trim());
        medicament.setFormeGalenique(request.formeGalenique().trim());

        return MedicamentResponse.from(repository.save(medicament));
    }

    public MedicamentResponse rechercherParUuid(UUID uuid) {
        return MedicamentResponse.from(rechercherEntite(uuid));
    }

    public Page<MedicamentResponse> rechercher(String recherche, Pageable pageable) {
        Page<Medicament> medicaments;
        if (recherche == null || recherche.isBlank()) {
            medicaments = repository.findAllByOrderByNomAsc(pageable);
        } else {
            medicaments = repository.findByNomContainingIgnoreCaseOrderByNomAsc(
                    recherche.trim(),
                    pageable
            );
        }

        return medicaments.map(MedicamentResponse::from);
    }

    public MedicamentResponse modifier(UUID uuid, ModifierMedicamentRequest request) {
        Medicament medicament = rechercherEntite(uuid);
        medicament.setNom(request.nom().trim());
        medicament.setFormeGalenique(request.formeGalenique().trim());

        return MedicamentResponse.from(repository.save(medicament));
    }

    public void supprimer(UUID uuid) {
        Medicament medicament = rechercherEntite(uuid);
        repository.delete(medicament);
    }

    private Medicament rechercherEntite(UUID uuid) {
        return repository.findByUuid(uuid).orElseThrow(() ->
                new IllegalArgumentException(
                        "Médicament introuvable : " + uuid
                )
        );
    }
}