package com.wokite.net.vaccination.domain.repository;

import com.wokite.net.vaccination.domain.model.VaccinationPatient;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface VaccinationPatientRepository extends JpaRepository<VaccinationPatient, Long> {

    Optional<VaccinationPatient> findByUuid(UUID uuid);

    List<VaccinationPatient> findByPatientUuidOrderByDatePrevueAsc(UUID patientUuid);

    boolean existsByPatientUuidAndVaccinReferentielUuid(UUID patientUuid, UUID vaccinReferentielUuid);

    void deleteByPatientUuid(UUID patientUuid);
}