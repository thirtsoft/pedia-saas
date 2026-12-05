package com.wokite.net.referentiel.domain.model;

import com.wokite.net.shared.persistence.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Entity
@Table(name = "vaccin_referentiel")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class VaccinReferentiel extends BaseEntity {

    @Column(nullable = false, length = 50)
    private String code;

    @Column(nullable = false, length = 150)
    private String libelle;

    @Column(name = "numero_dose")
    private Integer numeroDose;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private CategorieVaccin categorie;

    @Column(name = "age_recommande", nullable = false)
    private Integer ageRecommande;

    @Enumerated(EnumType.STRING)
    @Column(name = "unite_age", nullable = false, length = 20)
    private UniteAge uniteAge;

    @Column(nullable = false)
    private Integer ordre;

    @Column(name = "version_calendrier", nullable = false, length = 20)
    private String versionCalendrier;

    @Column(name = "date_debut_application", nullable = false)
    private LocalDate dateDebutApplication;

    @Column(name = "date_fin_application")
    private LocalDate dateFinApplication;


    @Column(name = "genere_automatiquement", nullable = false)
    private boolean genereAutomatiquement;
}