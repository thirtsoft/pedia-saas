package com.wokite.net.mesurecroissance.domain.model;

import com.wokite.net.shared.persistence.TenantAwareEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(
        name = "mesure_croissance",
        indexes = {
                @Index(name = "idx_mesure_croissance_entreprise", columnList = "entreprise_uuid"),
                @Index(name = "idx_mesure_croissance_patient", columnList = "entreprise_uuid,patient_uuid"),
                @Index(name = "idx_mesure_croissance_patient_date", columnList = "entreprise_uuid,patient_uuid,date_mesure")
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class MesureCroissance extends TenantAwareEntity {

    @Column(name = "patient_uuid", nullable = false, updatable = false)
    private UUID patientUuid;

    @Column(name = "date_mesure", nullable = false)
    private LocalDateTime dateMesure;

    @Column(name = "poids_kg", precision = 5, scale = 2)
    private BigDecimal poidsKg;

    @Column(name = "taille_cm", precision = 5, scale = 1)
    private BigDecimal tailleCm;

    @Column(name = "perimetre_cranien_cm", precision = 4, scale = 1)
    private BigDecimal perimetreCranienCm;
}