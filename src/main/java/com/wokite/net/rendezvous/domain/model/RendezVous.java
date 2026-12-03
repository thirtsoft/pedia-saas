package com.wokite.net.rendezvous.domain.model;

import com.wokite.net.shared.persistence.TenantAwareEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(
        name = "rendez_vous",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_rendez_vous_tenant_medecin_date",
                        columnNames = {"tenant_uuid", "medecin_uuid", "date_heure_debut"}
                ),
                @UniqueConstraint(
                        name = "uk_rendez_vous_tenant_patient_date",
                        columnNames = {"tenant_uuid", "patient_uuid", "date_heure_debut"}
                )
        },
        indexes = {
                @Index(name = "idx_rendez_vous_tenant_patient", columnList = "tenant_uuid,patient_uuid"),
                @Index(name = "idx_rendez_vous_tenant_medecin", columnList = "tenant_uuid,medecin_uuid"),
                @Index(name = "idx_rendez_vous_tenant_date", columnList = "tenant_uuid,date_heure_debut"),
                @Index(name = "idx_rendez_vous_etat", columnList = "etat_uuid")
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RendezVous extends TenantAwareEntity {

    @Column(name = "patient_uuid", nullable = false)
    private UUID patientUuid;

    @Column(name = "medecin_uuid", nullable = false)
    private UUID medecinUuid;

    @Column(name = "date_heure_debut", nullable = false)
    private LocalDateTime dateHeureDebut;

    @Column(name = "duree_minutes", nullable = false)
    private Integer dureeMinutes;

    @Enumerated(EnumType.STRING)
    @Column(name = "type_rendez_vous", nullable = false, length = 50)
    private TypeRendezVous typeRendezVous;

    @Column(nullable = false, length = 500)
    private String motif;

    @Column(length = 1000)
    private String note;

    @Column(name = "etat_uuid", nullable = false)
    private UUID etatUuid;

    public LocalDateTime getDateHeureFin() {
        return dateHeureDebut.plusMinutes(dureeMinutes);
    }
}