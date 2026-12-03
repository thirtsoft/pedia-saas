package com.wokite.net.prescription.domain.repository;

import com.wokite.net.prescription.domain.model.Prescription;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface PrescriptionRepository extends JpaRepository<Prescription, Long> {

    Optional<Prescription> findByUuid(UUID uuid);

    Page<Prescription> findByPatientUuidOrderByDatePrescriptionDesc(UUID patientUuid, Pageable pageable);

    Optional<Prescription> findByUuidAndPatientUuid(UUID uuid, UUID patientUuid);
}