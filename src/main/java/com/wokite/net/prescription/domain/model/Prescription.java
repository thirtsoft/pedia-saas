package com.wokite.net.prescription.domain.model;

import com.wokite.net.shared.persistence.TenantAwareEntity;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Index;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(
        name = "prescription",
        indexes = {
                @Index(name = "idx_prescription_entreprise", columnList = "entreprise_uuid"),
                @Index(name = "idx_prescription_patient", columnList = "entreprise_uuid,patient_uuid"),
                @Index(name = "idx_prescription_consultation", columnList = "entreprise_uuid,consultation_uuid"),
                @Index(name = "idx_prescription_date", columnList = "entreprise_uuid,date_prescription")
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Prescription extends TenantAwareEntity {

    @Column(name = "patient_uuid", nullable = false, updatable = false)
    private UUID patientUuid;

    @Column(name = "consultation_uuid", nullable = false, updatable = false)
    private UUID consultationUuid;

    @Column(name = "date_prescription", nullable = false)
    private LocalDateTime datePrescription;

    @OneToMany(
            mappedBy = "prescription",
            cascade = CascadeType.ALL,
            orphanRemoval = true,
            fetch = FetchType.LAZY
    )
    private List<LignePrescription> lignes = new ArrayList<>();

    public void ajouterLigne(LignePrescription ligne) {
        lignes.add(ligne);
        ligne.setPrescription(this);
    }

    public void supprimerLigne(LignePrescription ligne) {
        lignes.remove(ligne);
        ligne.setPrescription(null);
    }
}