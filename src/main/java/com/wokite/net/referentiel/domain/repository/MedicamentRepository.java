package com.wokite.net.referentiel.domain.repository;

import com.wokite.net.referentiel.domain.model.Medicament;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface MedicamentRepository extends JpaRepository<Medicament, Long> {

    boolean existsByUuid(UUID uuid);

    Optional<Medicament> findByUuid(UUID uuid);

    Page<Medicament> findByNomContainingIgnoreCaseOrderByNomAsc(String nom, Pageable pageable);

    Page<Medicament> findAllByOrderByNomAsc(Pageable pageable);
}