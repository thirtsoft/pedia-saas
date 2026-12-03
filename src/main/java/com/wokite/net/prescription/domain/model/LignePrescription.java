package com.wokite.net.prescription.domain.model;

import com.wokite.net.shared.persistence.TenantAwareEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

@Entity
@Table(name = "ligne_prescription")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class LignePrescription extends TenantAwareEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "prescription_id", nullable = false)
    private Prescription prescription;

    @Column(name = "medicament_uuid", nullable = false)
    private UUID medicamentUuid;

    @Column(name = "posologie", nullable = false, length = 250)
    private String posologie;

    @Column(name = "voie_administration", length = 100)
    private String voieAdministration;

    @Column(name = "frequence", length = 100)
    private String frequence;

    @Column(name = "duree", length = 100)
    private String duree;

    @Column(name = "quantite", length = 100)
    private String quantite;

    @Column(name = "instructions", length = 500)
    private String instructions;
}