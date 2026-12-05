package com.wokite.net.vaccination;

import com.wokite.net.referentiel.domain.model.CategorieVaccin;
import com.wokite.net.referentiel.domain.model.Etat;
import com.wokite.net.referentiel.domain.model.UniteAge;
import com.wokite.net.referentiel.domain.model.VaccinReferentiel;
import com.wokite.net.referentiel.domain.repository.EtatRepository;
import com.wokite.net.referentiel.domain.repository.VaccinReferentielRepository;
import com.wokite.net.vaccination.application.dto.VaccinationPatientResponse;
import com.wokite.net.vaccination.application.service.GenerateCalendrierVaccinationPatientService;
import com.wokite.net.vaccination.application.service.VaccinationPatientService;
import com.wokite.net.vaccination.domain.model.VaccinationPatient;
import com.wokite.net.vaccination.domain.repository.VaccinationPatientRepository;
import org.jetbrains.annotations.NotNull;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class VaccinationPatientServiceTest {

    @Mock
    private VaccinationPatientRepository vaccinationRepository;

    @Mock
    private VaccinReferentielRepository vaccinReferentielRepository;

    @Mock
    private EtatRepository etatRepository;

    @InjectMocks
    private VaccinationPatientService service;

    @InjectMocks
    private GenerateCalendrierVaccinationPatientService genererCalendrier;

    @Test
    void doitGenererLeCalendrierDuPatient() {

        UUID patientUuid = UUID.randomUUID();
        UUID etatAFaireUuid = UUID.randomUUID();
        UUID etatEnRetardUuid = UUID.randomUUID();
        UUID vaccinUuid = UUID.randomUUID();

        LocalDate dateNaissance =
                LocalDate.of(2026, 1, 10);

        VaccinReferentiel vaccin =
                getVaccinReferentiel(vaccinUuid);

        Etat etatAFaire = new Etat();
        etatAFaire.setUuid(etatAFaireUuid);
        etatAFaire.setCode("A_FAIRE");
        etatAFaire.setLibelle("À faire");

        Etat etatEnRetard = new Etat();
        etatEnRetard.setUuid(etatEnRetardUuid);
        etatEnRetard.setCode("EN_RETARD");
        etatEnRetard.setLibelle("En retard");

        when(vaccinReferentielRepository.rechercherApplicables(
                dateNaissance
        )).thenReturn(List.of(vaccin));

        when(vaccinationRepository.existsByPatientUuidAndVaccinReferentielUuid(
                patientUuid,
                vaccinUuid
        )).thenReturn(false);

        when(etatRepository.findByCode("A_FAIRE"))
                .thenReturn(Optional.of(etatAFaire));

        when(etatRepository.findByCode("EN_RETARD"))
                .thenReturn(Optional.of(etatEnRetard));

        VaccinationPatient vaccination =
                new VaccinationPatient();

        vaccination.setUuid(UUID.randomUUID());
        vaccination.setPatientUuid(patientUuid);
        vaccination.setVaccinReferentielUuid(vaccinUuid);
        vaccination.setNomVaccin(vaccin.getLibelle());
        vaccination.setNumeroDose(1);
        vaccination.setDatePrevue(
                dateNaissance.plusWeeks(6)
        );
        vaccination.setEtatUuid(etatAFaireUuid);

        when(vaccinationRepository.saveAll(any()))
                .thenReturn(List.of(vaccination));

        List<VaccinationPatientResponse> result =
                genererCalendrier.genererCalendrier(
                        patientUuid,
                        dateNaissance
                );

        assertThat(result)
                .hasSize(1);

        assertThat(result.getFirst().patientUuid())
                .isEqualTo(patientUuid);

        assertThat(result.getFirst().vaccinReferentielUuid())
                .isEqualTo(vaccinUuid);

        assertThat(result.getFirst().datePrevue())
                .isEqualTo(LocalDate.of(2026, 2, 21));
    }

    private static @NotNull VaccinReferentiel getVaccinReferentiel(
            UUID vaccinUuid
    ) {
        VaccinReferentiel vaccin =
                new VaccinReferentiel();

        vaccin.setUuid(vaccinUuid);
        vaccin.setCategorie(CategorieVaccin.PEV);
        vaccin.setUniteAge(UniteAge.SEMAINES);
        vaccin.setCode("HEXA_1");
        vaccin.setLibelle(
                "Vaccin hexavalent - dose 1"
        );
        vaccin.setNumeroDose(1);
        vaccin.setAgeRecommande(6);
        vaccin.setOrdre(1);
        vaccin.setVersionCalendrier("2025");
        vaccin.setDateDebutApplication(
                LocalDate.of(2025, 7, 1)
        );
        vaccin.setGenereAutomatiquement(true);

        return vaccin;
    }

    @Test
    void neDoitPasRegenererUneVaccinationExistante() {

        UUID patientUuid = UUID.randomUUID();
        UUID vaccinUuid = UUID.randomUUID();

        LocalDate dateNaissance =
                LocalDate.of(2026, 1, 10);

        VaccinReferentiel vaccin =
                getReferentiel(vaccinUuid);

        when(vaccinReferentielRepository.rechercherApplicables(
                dateNaissance
        )).thenReturn(List.of(vaccin));

        when(vaccinationRepository.existsByPatientUuidAndVaccinReferentielUuid(
                patientUuid,
                vaccinUuid
        )).thenReturn(true);

        List<VaccinationPatientResponse> result =
                genererCalendrier.genererCalendrier(
                        patientUuid,
                        dateNaissance
                );

        assertThat(result)
                .isEmpty();
    }

    private static @NotNull VaccinReferentiel getReferentiel(
            UUID vaccinUuid
    ) {
        VaccinReferentiel vaccin =
                new VaccinReferentiel();

        vaccin.setUuid(vaccinUuid);
        vaccin.setCategorie(CategorieVaccin.PEV);
        vaccin.setUniteAge(UniteAge.JOURS);
        vaccin.setCode("BCG_0");
        vaccin.setLibelle("BCG");
        vaccin.setNumeroDose(0);
        vaccin.setAgeRecommande(0);
        vaccin.setOrdre(1);
        vaccin.setVersionCalendrier("2025");
        vaccin.setDateDebutApplication(
                LocalDate.of(2025, 7, 1)
        );
        vaccin.setGenereAutomatiquement(true);

        return vaccin;
    }
}