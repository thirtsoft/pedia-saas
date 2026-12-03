package com.wokite.net.referentiel.domain.model;

import com.wokite.net.shared.persistence.TenantAwareEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(
        name = "medicament",
        indexes = {
                @Index(name = "idx_medicament_entreprise", columnList = "entreprise_uuid"),
                @Index(name = "idx_medicament_entreprise_nom", columnList = "entreprise_uuid,nom")
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Medicament extends TenantAwareEntity {

    @Column(nullable = false, length = 200)
    private String nom;

    @Column(name = "forme_galenique", nullable = false, length = 100)
    private String formeGalenique;
}