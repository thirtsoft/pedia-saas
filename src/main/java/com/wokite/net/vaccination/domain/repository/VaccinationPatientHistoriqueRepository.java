package com.wokite.net.vaccination.domain.repository;

import com.wokite.net.vaccination.domain.model.VaccinationPatientHistorique;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface VaccinationPatientHistoriqueRepository
        extends JpaRepository<VaccinationPatientHistorique, Long> {

    List<VaccinationPatientHistorique> findByVaccinationPatientUuidOrderByDateChangementDesc(
            UUID vaccinationPatientUuid
    );
}