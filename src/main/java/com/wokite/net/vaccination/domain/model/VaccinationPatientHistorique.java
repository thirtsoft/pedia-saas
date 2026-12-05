package com.wokite.net.vaccination.domain.model;

import com.wokite.net.shared.persistence.TenantAwareEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "vaccination_patient_historique")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class VaccinationPatientHistorique extends TenantAwareEntity {

    @Column(name = "vaccination_patient_uuid", nullable = false)
    private UUID vaccinationPatientUuid;

    @Column(name = "ancien_etat_uuid")
    private UUID ancienEtatUuid;

    @Column(name = "nouvel_etat_uuid", nullable = false)
    private UUID nouvelEtatUuid;

    @Column(name = "date_prevue")
    private LocalDate datePrevue;

    @Column(name = "date_administration")
    private LocalDate dateAdministration;

    @Column(columnDefinition = "TEXT")
    private String remarque;

    @Column(name = "date_changement", nullable = false)
    private LocalDateTime dateChangement;

    @Column(name = "utilisateur_uuid")
    private UUID utilisateurUuid;
}