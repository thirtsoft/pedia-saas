package com.wokite.net.referentiel;

import com.wokite.net.referentiel.application.dto.CreerVaccinReferentielRequest;
import com.wokite.net.referentiel.application.dto.VaccinReferentielResponse;
import com.wokite.net.referentiel.application.service.VaccinReferentielService;
import com.wokite.net.referentiel.domain.model.CategorieVaccin;
import com.wokite.net.referentiel.domain.model.UniteAge;
import com.wokite.net.referentiel.domain.model.VaccinReferentiel;
import com.wokite.net.referentiel.domain.repository.VaccinReferentielRepository;
import com.wokite.net.shared.web.error.BusinessException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class VaccinReferentielServiceTest {

    @Mock
    private VaccinReferentielRepository repository;

    @InjectMocks
    private VaccinReferentielService service;

    @Test
    void doitCreerUnVaccinReferentiel() {
        CreerVaccinReferentielRequest request =
                new CreerVaccinReferentielRequest(
                        "BCG_0",
                        "BCG",
                        0,
                        CategorieVaccin.PEV,
                        0,
                        UniteAge.JOURS,
                        1,
                        "2025",
                        LocalDate.of(2025, 7, 1),
                        null,
                        true
                );

        UUID uuid = UUID.randomUUID();

        VaccinReferentiel vaccin = new VaccinReferentiel();
        vaccin.setUuid(uuid);
        vaccin.setCategorie(CategorieVaccin.PEV);
        vaccin.setUniteAge(UniteAge.JOURS);
        vaccin.setCode("BCG_0");
        vaccin.setLibelle("BCG");
        vaccin.setNumeroDose(0);
        vaccin.setAgeRecommande(0);
        vaccin.setOrdre(1);
        vaccin.setVersionCalendrier("2025");
        vaccin.setDateDebutApplication(LocalDate.of(2025, 7, 1));
        vaccin.setGenereAutomatiquement(true);

        when(repository.existsByCodeAndVersionCalendrier(
                "BCG_0",
                "2025"
        )).thenReturn(false);

        when(repository.save(any(VaccinReferentiel.class)))
                .thenReturn(vaccin);

        VaccinReferentielResponse result = service.creer(request);

        assertThat(result.uuid()).isEqualTo(uuid);
        assertThat(result.code()).isEqualTo("BCG_0");
        assertThat(result.libelle()).isEqualTo("BCG");
        assertThat(result.genereAutomatiquement()).isTrue();

        verify(repository).save(any(VaccinReferentiel.class));
    }

    @Test
    void doitRefuserUnCodeDejaExistantPourLaMemeVersion() {
        CreerVaccinReferentielRequest request =
                new CreerVaccinReferentielRequest(
                        "BCG_0",
                        "BCG",
                        0,
                        CategorieVaccin.PEV,
                        0,
                        UniteAge.JOURS,
                        1,
                        "2025",
                        LocalDate.of(2025, 7, 1),
                        null,
                        true
                );

        when(repository.existsByCodeAndVersionCalendrier(
                "BCG_0",
                "2025"
        )).thenReturn(true);

        assertThatThrownBy(() -> service.creer(request))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining(
                        "Un vaccin référentiel existe déjà"
                );
    }

    @Test
    void doitRefuserUnePeriodeInvalide() {
        CreerVaccinReferentielRequest request =
                new CreerVaccinReferentielRequest(
                        "BCG_0",
                        "BCG",
                        0,
                        CategorieVaccin.PEV,
                        0,
                        UniteAge.JOURS,
                        1,
                        "2025",
                        LocalDate.of(2025, 7, 1),
                        LocalDate.of(2025, 6, 30),
                        true
                );

        when(repository.existsByCodeAndVersionCalendrier(
                "BCG_0",
                "2025"
        )).thenReturn(false);

        assertThatThrownBy(() -> service.creer(request))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining(
                        "date de fin d'application"
                );
    }
}