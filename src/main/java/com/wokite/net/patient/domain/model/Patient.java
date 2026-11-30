package com.wokite.net.patient.domain.model;

import com.wokite.net.shared.persistence.TenantAwareEntity;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(
        name = "patient",
        indexes = {
                @Index(name = "idx_patient_entreprise", columnList = "entreprise_uuid"),
                @Index(name = "idx_patient_entreprise_nom", columnList = "entreprise_uuid,nom"),
                @Index(name = "idx_patient_entreprise_prenom", columnList = "entreprise_uuid,prenom")
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Patient extends TenantAwareEntity {

    @Column(nullable = false, length = 100)
    private String nom;

    @Column(nullable = false, length = 100)
    private String prenom;

    @Column(name = "date_naissance", nullable = false)
    private LocalDate dateNaissance;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Sexe sexe;

    @Column(name = "poids_naissance_kg", precision = 4, scale = 2)
    private BigDecimal poidsNaissanceKg;

    @Enumerated(EnumType.STRING)
    @Column(name = "groupe_sanguin", length = 15)
    private GroupeSanguin groupeSanguin;

    @Enumerated(EnumType.STRING)
    @Column(name = "statut_suivi", nullable = false, length = 30)
    private StatutPatient statutSuivi = StatutPatient.ACTIF;

    @Column(name = "date_changement_statut")
    private LocalDate dateChangementStatut;

    @Column(name = "motif_statut", length = 250)
    private String motifStatut;

    @ElementCollection
    @CollectionTable(name = "patient_allergie", joinColumns = @JoinColumn(name = "patient_id"))
    @Column(name = "allergie", nullable = false, length = 150)
    private Set<String> allergies = new HashSet<>();

    @ElementCollection
    @CollectionTable(name = "patient_antecedent_neonatal", joinColumns = @JoinColumn(name = "patient_id"))
    @Column(name = "antecedent", nullable = false, length = 150)
    private Set<String> antecedentsNeonataux = new HashSet<>();


}