package com.wokite.net.consultation.domain.repository;

import com.wokite.net.consultation.domain.model.Consultation;
import com.wokite.net.consultation.domain.model.StatutConsultation;
import com.wokite.net.consultation.domain.model.TypeConsultation;
import com.wokite.net.shared.persistence.RecordStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ConsultationRepository extends JpaRepository<Consultation, Long> {

    Optional<Consultation> findByUuidAndRecordStatus(UUID uuid, RecordStatus recordStatus);

    List<Consultation> findByPatientUuidAndRecordStatusOrderByDateConsultationDesc(
            UUID patientUuid, RecordStatus recordStatus
    );

    List<Consultation> findByMedecinUuidAndRecordStatusOrderByDateConsultationDesc(
            UUID medecinUuid, RecordStatus recordStatus
    );

    List<Consultation> findByPatientUuidAndStatutConsultationAndRecordStatusOrderByDateConsultationDesc(
            UUID patientUuid, StatutConsultation statut, RecordStatus recordStatus
    );

    boolean existsByRendezVousUuidAndRecordStatus(UUID rendezVousUuid, RecordStatus recordStatus);

    List<Consultation> findTop5ByPatientUuidAndRecordStatusOrderByDateConsultationDesc(
            UUID patientUuid, RecordStatus recordStatus
    );

    @Query("""
            SELECT c
            FROM Consultation c
            WHERE c.medecinUuid = :medecinUuid
              AND c.recordStatus = :recordStatus
              AND (:typeConsultation IS NULL OR c.typeConsultation = :typeConsultation)
              AND (:statutConsultation IS NULL OR c.statutConsultation = :statutConsultation)
              AND (:annee IS NULL OR YEAR(c.dateConsultation) = :annee)
              AND (:mois IS NULL OR MONTH(c.dateConsultation) = :mois)
            ORDER BY c.dateConsultation DESC
            """)
    Page<Consultation> rechercher(
            @Param("medecinUuid") UUID medecinUuid,
            @Param("recordStatus") RecordStatus recordStatus,
            @Param("typeConsultation") TypeConsultation typeConsultation,
            @Param("statutConsultation") StatutConsultation statutConsultation,
            @Param("annee") Integer annee,
            @Param("mois") Integer mois,
            Pageable pageable
    );

    @Query("""
            SELECT c
            FROM Consultation c
            WHERE c.patientUuid = :patientUuid
              AND c.recordStatus = :recordStatus
              AND (:typeConsultation IS NULL OR c.typeConsultation = :typeConsultation)
              AND (:statutConsultation IS NULL OR c.statutConsultation = :statutConsultation)
              AND (:annee IS NULL OR YEAR(c.dateConsultation) = :annee)
              AND (:mois IS NULL OR MONTH(c.dateConsultation) = :mois)
            ORDER BY c.dateConsultation DESC
            """)
    Page<Consultation> rechercherParPatient(
            @Param("patientUuid") UUID patientUuid,
            @Param("recordStatus") RecordStatus recordStatus,
            @Param("typeConsultation") TypeConsultation typeConsultation,
            @Param("statutConsultation") StatutConsultation statutConsultation,
            @Param("annee") Integer annee,
            @Param("mois") Integer mois,
            Pageable pageable
    );
}