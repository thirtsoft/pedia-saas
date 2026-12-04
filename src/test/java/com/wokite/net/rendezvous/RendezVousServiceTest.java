package com.wokite.net.rendezvous;

import com.wokite.net.referentiel.domain.model.Etat;
import com.wokite.net.referentiel.domain.repository.EtatRepository;
import com.wokite.net.rendezvous.application.dto.RendezVousCreateRequest;
import com.wokite.net.rendezvous.application.dto.RendezVousResponse;
import com.wokite.net.rendezvous.application.dto.RendezVousUpdateRequest;
import com.wokite.net.rendezvous.application.service.RendezVousService;
import com.wokite.net.rendezvous.domain.exception.ConflitRendezVousException;
import com.wokite.net.rendezvous.domain.exception.RendezVousNotFoundException;
import com.wokite.net.rendezvous.domain.model.RendezVous;
import com.wokite.net.rendezvous.domain.model.TypeRendezVous;
import com.wokite.net.rendezvous.domain.repository.RendezVousRepository;
import com.wokite.net.shared.tenant.TenantContext;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RendezVousServiceTest {

    @Mock
    private RendezVousRepository rendezVousRepository;

    @Mock
    private EtatRepository etatRepository;

    @InjectMocks
    private RendezVousService rendezVousService;

    private UUID entrepriseUuid;
    private UUID patientUuid;
    private UUID medecinUuid;
    private UUID etatUuid;

    private Etat etatProgramme;

    @BeforeEach
    void setUp() {
        entrepriseUuid = UUID.randomUUID();
        patientUuid = UUID.randomUUID();
        medecinUuid = UUID.randomUUID();
        etatUuid = UUID.randomUUID();

        TenantContext.setTenantUuid(entrepriseUuid);

        etatProgramme = new Etat("PROGRAMME", "Programmé");
    }

    @AfterEach
    void tearDown() {
        TenantContext.clear();
    }

    @Test
    void shouldCreateRendezVousWithProgrammedStatus() {

        LocalDateTime debut = LocalDateTime.of(2026, 12, 10, 10, 0);

        RendezVousCreateRequest request = new RendezVousCreateRequest(
                patientUuid,
                medecinUuid,
                debut,
                30,
                TypeRendezVous.CONSULTATION,
                "Consultation de routine",
                "Première consultation"
        );

        when(etatRepository.findByCode("PROGRAMME")).thenReturn(Optional.of(etatProgramme));

        when(rendezVousRepository.existsConflitMedecin(
                eq(entrepriseUuid), eq(medecinUuid),
                eq(debut), eq(debut.plusMinutes(30)),
                any(UUID.class)
        )).thenReturn(false);

        when(rendezVousRepository.existsConflitPatient(
                eq(entrepriseUuid),
                eq(patientUuid),
                eq(debut),
                eq(debut.plusMinutes(30)),
                any(UUID.class)
        )).thenReturn(false);

        RendezVous saved = new RendezVous();
        saved.setUuid(UUID.randomUUID());
        saved.setPatientUuid(patientUuid);
        saved.setMedecinUuid(medecinUuid);
        saved.setDateHeureDebut(debut);
        saved.setDureeMinutes(30);
        saved.setTypeRendezVous(TypeRendezVous.CONSULTATION);
        saved.setMotif("Consultation de routine");
        saved.setNote("Première consultation");
        saved.setEtatUuid(etatUuid);


        when(rendezVousRepository.save(any(RendezVous.class))).thenReturn(saved);

        RendezVousResponse response = rendezVousService.creer(request);

        assertThat(response).isNotNull();
        assertThat(response.patientUuid()).isEqualTo(patientUuid);
        assertThat(response.medecinUuid()).isEqualTo(medecinUuid);
        assertThat(response.dateHeureDebut()).isEqualTo(debut);
        assertThat(response.dateHeureFin()).isEqualTo(debut.plusMinutes(30));
        assertThat(response.etatUuid()).isEqualTo(etatUuid);
        assertThat(response.etatCode()).isEqualTo("PROGRAMME");
        assertThat(response.etatLibelle()).isEqualTo("Programmé");

        verify(rendezVousRepository).save(any(RendezVous.class));
    }

    @Test
    void shouldRejectWhenDoctorHasOverlappingAppointment() {

        LocalDateTime debut = LocalDateTime.of(2026, 12, 10, 10, 15);

        RendezVousCreateRequest request = new RendezVousCreateRequest(
                patientUuid, medecinUuid,
                debut, 30,
                TypeRendezVous.CONSULTATION,
                "Consultation", null
        );

        when(rendezVousRepository.existsConflitMedecin(
                eq(entrepriseUuid),
                eq(medecinUuid),
                eq(debut),
                eq(debut.plusMinutes(30)),
                any(UUID.class)
        )).thenReturn(true);

        assertThatThrownBy(() -> rendezVousService.creer(request))
                .isInstanceOf(ConflitRendezVousException.class)
                .hasMessageContaining("médecin");

        verify(rendezVousRepository, never()).save(any());
        verify(rendezVousRepository, never())
                .existsConflitPatient(any(), any(), any(), any(), any());
    }

    @Test
    void shouldRejectWhenPatientHasOverlappingAppointment() {

        LocalDateTime debut = LocalDateTime.of(2026, 12, 10, 10, 15);

        RendezVousCreateRequest request = new RendezVousCreateRequest(
                patientUuid,
                medecinUuid,
                debut,
                30,
                TypeRendezVous.CONSULTATION,
                "Consultation",
                null
        );

        when(rendezVousRepository.existsConflitMedecin(
                eq(entrepriseUuid),
                eq(medecinUuid),
                eq(debut),
                eq(debut.plusMinutes(30)),
                any(UUID.class)
        )).thenReturn(false);

        when(rendezVousRepository.existsConflitPatient(
                eq(entrepriseUuid),
                eq(patientUuid),
                eq(debut),
                eq(debut.plusMinutes(30)),
                any(UUID.class)
        )).thenReturn(true);

        assertThatThrownBy(() -> rendezVousService.creer(request))
                .isInstanceOf(ConflitRendezVousException.class)
                .hasMessageContaining("patient");

        verify(rendezVousRepository, never()).save(any());
    }

    @Test
    void shouldAllowAppointmentImmediatelyAfterExistingAppointment() {

        LocalDateTime debut = LocalDateTime.of(2026, 12, 10, 10, 30);

        RendezVousCreateRequest request = new RendezVousCreateRequest(
                patientUuid,
                medecinUuid,
                debut,
                30,
                TypeRendezVous.SUIVI,
                "Suivi",
                null
        );

        when(etatRepository.findByCode("PROGRAMME")).thenReturn(Optional.of(etatProgramme));

        when(rendezVousRepository.existsConflitMedecin(
                eq(entrepriseUuid),
                eq(medecinUuid),
                eq(debut),
                eq(debut.plusMinutes(30)),
                any(UUID.class)
        )).thenReturn(false);

        when(rendezVousRepository.existsConflitPatient(
                eq(entrepriseUuid),
                eq(patientUuid),
                eq(debut),
                eq(debut.plusMinutes(30)),
                any(UUID.class)
        )).thenReturn(false);

        RendezVous saved = new RendezVous();
        saved.setUuid(UUID.randomUUID());
        saved.setPatientUuid(patientUuid);
        saved.setMedecinUuid(medecinUuid);
        saved.setDateHeureDebut(debut);
        saved.setDureeMinutes(30);
        saved.setTypeRendezVous(TypeRendezVous.SUIVI);
        saved.setMotif("Suivi");
        saved.setEtatUuid(etatUuid);

        when(rendezVousRepository.save(any(RendezVous.class))).thenReturn(saved);

        RendezVousResponse response = rendezVousService.creer(request);

        assertThat(response.dateHeureDebut()).isEqualTo(debut);

        verify(rendezVousRepository).save(any(RendezVous.class));
    }

    @Test
    void shouldRejectModificationWhenDoctorHasConflict() {

        UUID rendezVousUuid = UUID.randomUUID();

        RendezVous existing = new RendezVous();
        existing.setUuid(rendezVousUuid);
        existing.setPatientUuid(patientUuid);
        existing.setMedecinUuid(medecinUuid);
        existing.setDateHeureDebut(LocalDateTime.of(2026, 12, 10, 9, 0));
        existing.setDureeMinutes(30);
        existing.setTypeRendezVous(TypeRendezVous.CONSULTATION);
        existing.setMotif("Ancienne consultation");
        existing.setEtatUuid(etatUuid);

        when(rendezVousRepository.findByUuid(rendezVousUuid)).thenReturn(Optional.of(existing));

        LocalDateTime nouveauDebut = LocalDateTime.of(2026, 12, 10, 11, 0);

        RendezVousUpdateRequest request = new RendezVousUpdateRequest(
                patientUuid,
                medecinUuid,
                nouveauDebut,
                30,
                TypeRendezVous.SUIVI,
                "Suivi",
                null
        );

        when(rendezVousRepository.existsConflitMedecin(
                eq(entrepriseUuid),
                eq(medecinUuid),
                eq(nouveauDebut),
                eq(nouveauDebut.plusMinutes(30)),
                eq(rendezVousUuid)
        )).thenReturn(true);

        assertThatThrownBy(() ->
                rendezVousService.modifier(rendezVousUuid, request)
        )
                .isInstanceOf(ConflitRendezVousException.class)
                .hasMessageContaining("médecin");

        verify(rendezVousRepository, never()).save(any(RendezVous.class));
    }

    @Test
    void shouldUpdateRendezVous() {

        UUID rendezVousUuid = UUID.randomUUID();

        LocalDateTime ancienneDate =
                LocalDateTime.of(2026, 12, 10, 9, 0);

        RendezVous existing = new RendezVous();
        existing.setUuid(rendezVousUuid);
        existing.setPatientUuid(patientUuid);
        existing.setMedecinUuid(medecinUuid);
        existing.setDateHeureDebut(ancienneDate);
        existing.setDureeMinutes(30);
        existing.setTypeRendezVous(TypeRendezVous.CONSULTATION);
        existing.setMotif("Ancienne consultation");
        existing.setEtatUuid(etatUuid);


        when(rendezVousRepository.findByUuid(rendezVousUuid)).thenReturn(Optional.of(existing));

        LocalDateTime nouvelleDate = LocalDateTime.of(2026, 12, 10, 11, 0);

        RendezVousUpdateRequest request = new RendezVousUpdateRequest(
                patientUuid, medecinUuid, nouvelleDate, 45,
                TypeRendezVous.SUIVI, "Suivi médical", "Contrôle de croissance"
        );

        when(rendezVousRepository.existsConflitMedecin(
                eq(entrepriseUuid),
                eq(medecinUuid),
                eq(nouvelleDate),
                eq(nouvelleDate.plusMinutes(45)),
                eq(rendezVousUuid)
        )).thenReturn(false);

        when(rendezVousRepository.existsConflitPatient(
                eq(entrepriseUuid),
                eq(patientUuid),
                eq(nouvelleDate),
                eq(nouvelleDate.plusMinutes(45)),
                eq(rendezVousUuid)
        )).thenReturn(false);

        when(etatRepository.findByUuid(etatUuid)).thenReturn(Optional.of(etatProgramme));

        when(rendezVousRepository.save(existing)).thenReturn(existing);

        RendezVousResponse response = rendezVousService.modifier(rendezVousUuid, request);

        assertThat(response.dateHeureDebut()).isEqualTo(nouvelleDate);

        assertThat(response.dateHeureFin()).isEqualTo(nouvelleDate.plusMinutes(45));

        assertThat(response.dureeMinutes()).isEqualTo(45);

        assertThat(response.typeRendezVous()).isEqualTo(TypeRendezVous.SUIVI);

        assertThat(response.motif()).isEqualTo("Suivi médical");

        assertThat(response.note()).isEqualTo("Contrôle de croissance");

        verify(rendezVousRepository).save(existing);
    }

    @Test
    void shouldFindRendezVousByUuid() {
        UUID rendezVousUuid = UUID.randomUUID();
        LocalDateTime debut = LocalDateTime.of(2026, 12, 10, 14, 0);

        RendezVous saved = new RendezVous();
        saved.setUuid(rendezVousUuid);
        saved.setPatientUuid(patientUuid);
        saved.setMedecinUuid(medecinUuid);
        saved.setDateHeureDebut(debut);
        saved.setDureeMinutes(30);
        saved.setTypeRendezVous(TypeRendezVous.VACCINATION);
        saved.setMotif("Vaccination");
        saved.setEtatUuid(etatUuid);


        when(rendezVousRepository.findByUuid(rendezVousUuid)).thenReturn(Optional.of(saved));

        when(etatRepository.findByUuid(etatUuid)).thenReturn(Optional.of(etatProgramme));

        RendezVousResponse response = rendezVousService.rechercherParUuid(rendezVousUuid);

        assertThat(response.uuid()).isEqualTo(rendezVousUuid);
        assertThat(response.typeRendezVous()).isEqualTo(TypeRendezVous.VACCINATION);
        assertThat(response.etatCode()).isEqualTo("PROGRAMME");
    }

    @Test
    void shouldThrowWhenRendezVousDoesNotExist() {

        UUID rendezVousUuid = UUID.randomUUID();
        when(rendezVousRepository.findByUuid(rendezVousUuid)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> rendezVousService.rechercherParUuid(rendezVousUuid))
                .isInstanceOf(RendezVousNotFoundException.class);
    }

    @Test
    void shouldDeleteRendezVous() {
        UUID rendezVousUuid = UUID.randomUUID();

        RendezVous saved = new RendezVous();
        saved.setUuid(rendezVousUuid);
        saved.setPatientUuid(patientUuid);
        saved.setMedecinUuid(medecinUuid);
        saved.setDateHeureDebut(LocalDateTime.of(2026, 12, 10, 15, 0));
        saved.setDureeMinutes(30);
        saved.setTypeRendezVous(TypeRendezVous.CONSULTATION);
        saved.setMotif("Consultation");
        saved.setEtatUuid(etatUuid);

        when(rendezVousRepository.findByUuid(rendezVousUuid)).thenReturn(Optional.of(saved));
        rendezVousService.supprimer(rendezVousUuid);
        verify(rendezVousRepository).delete(saved);
    }
}