package com.wokite.net.consultation.domain.model;

import com.wokite.net.shared.persistence.TenantAwareEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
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
        name = "consultation",
        indexes = {
                @Index(
                        name = "idx_consultation_entreprise",
                        columnList = "entreprise_uuid"
                ),
                @Index(
                        name = "idx_consultation_patient",
                        columnList = "entreprise_uuid,patient_uuid"
                ),
                @Index(
                        name = "idx_consultation_date",
                        columnList = "entreprise_uuid,date_consultation"
                ),
                @Index(
                        name = "idx_consultation_medecin",
                        columnList = "entreprise_uuid,medecin_uuid"
                ),
                @Index(
                        name = "idx_consultation_patient_date",
                        columnList = "entreprise_uuid,patient_uuid,date_consultation"
                ),
                @Index(
                        name = "idx_consultation_medecin_date",
                        columnList = "entreprise_uuid,medecin_uuid,date_consultation"
                ),
                @Index(
                        name = "idx_consultation_rendez_vous",
                        columnList = "entreprise_uuid,rendez_vous_uuid"
                )
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Consultation extends TenantAwareEntity {

    @Column(name = "patient_uuid", nullable = false, updatable = false)
    private UUID patientUuid;

    @Column(name = "medecin_uuid", nullable = false, updatable = false)
    private UUID medecinUuid;

    @Column(name = "rendez_vous_uuid")
    private UUID rendezVousUuid;

    @Column(name = "date_consultation", nullable = false)
    private LocalDateTime dateConsultation;

    @Enumerated(EnumType.STRING)
    @Column(name = "type_consultation", nullable = false, length = 30)
    private TypeConsultation typeConsultation;


    @Enumerated(EnumType.STRING)
    @Column(name = "statut_consultation", nullable = false, length = 20)
    private StatutConsultation statutConsultation = StatutConsultation.EN_COURS;

    @Column(nullable = false, length = 250)
    private String motif;

    @Column(columnDefinition = "TEXT")
    private String anamnese;

    @Column(name = "examen_clinique", columnDefinition = "TEXT")
    private String examenClinique;

    @Column(columnDefinition = "TEXT")
    private String diagnostic;

    @Column(name = "conduite_a_tenir", columnDefinition = "TEXT")
    private String conduiteATenir;

    @Column(name = "poids_kg", precision = 5, scale = 2)
    private BigDecimal poidsKg;

    @Column(name = "taille_cm", precision = 5, scale = 1)
    private BigDecimal tailleCm;

    @Column(name = "perimetre_cranien_cm", precision = 4, scale = 1)
    private BigDecimal perimetreCranienCm;

    @Column(name = "temperature_celsius", precision = 4, scale = 1)
    private BigDecimal temperatureCelsius;
}