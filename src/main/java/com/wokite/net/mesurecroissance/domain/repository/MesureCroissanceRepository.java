package com.wokite.net.mesurecroissance.domain.repository;

import com.wokite.net.mesurecroissance.domain.model.MesureCroissance;
import com.wokite.net.shared.persistence.RecordStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface MesureCroissanceRepository extends JpaRepository<MesureCroissance, Long> {

    Optional<MesureCroissance> findByUuidAndRecordStatus(UUID uuid, RecordStatus recordStatus);

    List<MesureCroissance> findByPatientUuidAndRecordStatusOrderByDateMesureDesc(
            UUID patientUuid, RecordStatus recordStatus
    );

    List<MesureCroissance> findTop10ByPatientUuidAndRecordStatusOrderByDateMesureDesc(
            UUID patientUuid, RecordStatus recordStatus
    );
}