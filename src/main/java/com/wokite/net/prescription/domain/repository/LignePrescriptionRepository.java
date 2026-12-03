package com.wokite.net.prescription.domain.repository;

import com.wokite.net.prescription.domain.model.LignePrescription;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface LignePrescriptionRepository extends JpaRepository<LignePrescription, Long> {

    Optional<LignePrescription> findByUuid(UUID uuid);

    List<LignePrescription> findByPrescriptionUuid(UUID prescriptionUuid);

    void deleteByPrescriptionUuid(UUID prescriptionUuid);
}