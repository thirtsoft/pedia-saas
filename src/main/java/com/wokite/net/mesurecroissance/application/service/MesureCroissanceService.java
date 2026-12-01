package com.wokite.net.mesurecroissance.application.service;

import com.wokite.net.mesurecroissance.application.dto.CreerMesureCroissanceRequest;
import com.wokite.net.mesurecroissance.application.dto.MesureCroissanceResponse;
import com.wokite.net.mesurecroissance.application.dto.ModifierMesureCroissanceRequest;
import com.wokite.net.mesurecroissance.domain.model.MesureCroissance;
import com.wokite.net.mesurecroissance.domain.repository.MesureCroissanceRepository;
import com.wokite.net.shared.persistence.RecordStatus;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class MesureCroissanceService {

    private final MesureCroissanceRepository repository;

    public MesureCroissanceResponse creer(CreerMesureCroissanceRequest request) {
        MesureCroissance mesure = new MesureCroissance();
        mesure.setPatientUuid(request.patientUuid());
        mesure.setDateMesure(request.dateMesure());
        mesure.setPoidsKg(request.poidsKg());
        mesure.setTailleCm(request.tailleCm());
        mesure.setPerimetreCranienCm(request.perimetreCranienCm());
        mesure.setRecordStatus(RecordStatus.ACTIVE);
        return MesureCroissanceResponse.from(repository.save(mesure));
    }

    public MesureCroissanceResponse rechercherParUuid(UUID uuid) {
        return repository.findByUuidAndRecordStatus(uuid, RecordStatus.ACTIVE)
                .map(MesureCroissanceResponse::from).orElseThrow(() ->
                        new EntityNotFoundException(
                                "Mesure de croissance introuvable : " + uuid
                        )
                );
    }

    public List<MesureCroissanceResponse> rechercherParPatient(UUID patientUuid) {
        return repository.findByPatientUuidAndRecordStatusOrderByDateMesureDesc(
                        patientUuid, RecordStatus.ACTIVE)
                .stream()
                .map(MesureCroissanceResponse::from)
                .toList();
    }

    public List<MesureCroissanceResponse> rechercherDernieresParPatient(UUID patientUuid) {
        return repository.findTop10ByPatientUuidAndRecordStatusOrderByDateMesureDesc(
                        patientUuid, RecordStatus.ACTIVE)
                .stream()
                .map(MesureCroissanceResponse::from)
                .toList();
    }

    public MesureCroissanceResponse modifier(UUID uuid, ModifierMesureCroissanceRequest request) {
        MesureCroissance mesure = rechercherEntiteActive(uuid);
        mesure.setDateMesure(request.dateMesure());
        mesure.setPoidsKg(request.poidsKg());
        mesure.setTailleCm(request.tailleCm());
        mesure.setPerimetreCranienCm(request.perimetreCranienCm());
        return MesureCroissanceResponse.from(repository.save(mesure));
    }

    public void supprimer(UUID uuid) {
        MesureCroissance mesure = rechercherEntiteActive(uuid);
        mesure.setRecordStatus(RecordStatus.DELETED);
        repository.save(mesure);
    }

    private MesureCroissance rechercherEntiteActive(UUID uuid) {
        return repository.findByUuidAndRecordStatus(uuid, RecordStatus.ACTIVE).orElseThrow(() ->
                new EntityNotFoundException(
                        "Mesure de croissance introuvable : " + uuid
                )
        );
    }
}