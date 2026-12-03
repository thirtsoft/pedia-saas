package com.wokite.net.utilisateur.domain.repository;

import com.wokite.net.utilisateur.domain.model.Utilisateur;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface UtilisateurRepository extends JpaRepository<Utilisateur, Long> {

    Optional<Utilisateur> findByUuid(UUID uuid);

    Optional<Utilisateur> findByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCaseAndUuidNot(String email, UUID uuid);

    Optional<Utilisateur> findByGoogleSubject(String googleSubject);

    boolean existsByGoogleSubject(String googleSubject);

    Optional<Utilisateur> findByMobile(String mobile);

    boolean existsByMobile(String mobile);

    @Query("""
            SELECT u
            FROM Utilisateur u
            JOIN u.role r
            WHERE u.entrepriseUuid = :entrepriseUuid
              AND r.code = 'MEDECIN'
            ORDER BY u.nom, u.prenom
            """)
    List<Utilisateur> rechercherMedecinsParEntreprise(UUID entrepriseUuid);

}