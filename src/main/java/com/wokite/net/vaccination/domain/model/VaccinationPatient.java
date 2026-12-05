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
import java.util.UUID;

@Entity
@Table(name = "vaccination_patient")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class VaccinationPatient extends TenantAwareEntity {

    @Column(name = "patient_uuid", nullable = false)
    private UUID patientUuid;

    @Column(name = "vaccin_referentiel_uuid")
    private UUID vaccinReferentielUuid;

    @Column(name = "nom_vaccin", nullable = false, length = 150)
    private String nomVaccin;

    @Column(name = "numero_dose")
    private Integer numeroDose;

    @Column(name = "date_prevue", nullable = false)
    private LocalDate datePrevue;

    @Column(name = "date_administration")
    private LocalDate dateAdministration;

    @Column(name = "etat_uuid", nullable = false)
    private UUID etatUuid;

    @Column(name = "numero_lot", length = 100)
    private String numeroLot;

    @Column(name = "site_injection", length = 100)
    private String siteInjection;

    @Column(columnDefinition = "TEXT")
    private String remarque;
}