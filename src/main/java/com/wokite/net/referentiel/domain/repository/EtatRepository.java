package com.wokite.net.referentiel.domain.repository;

import com.wokite.net.referentiel.domain.model.Etat;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface EtatRepository extends JpaRepository<Etat, Long> {

    Optional<Etat> findByUuid(UUID uuid);

    Optional<Etat> findByCode(String code);

    List<Etat> findByCodeIn(List<String> codes);

}