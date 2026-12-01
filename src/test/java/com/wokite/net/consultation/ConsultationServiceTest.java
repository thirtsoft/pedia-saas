package com.wokite.net.consultation;

import com.wokite.net.consultation.application.dto.ConsultationListeResponse;
import com.wokite.net.consultation.application.dto.ConsultationRechercheRequest;
import com.wokite.net.consultation.application.dto.ConsultationResponse;
import com.wokite.net.consultation.application.dto.CreerConsultationRequest;
import com.wokite.net.consultation.application.dto.ModifierConsultationRequest;
import com.wokite.net.consultation.application.service.ConsultationService;
import com.wokite.net.consultation.domain.model.Consultation;
import com.wokite.net.consultation.domain.model.StatutConsultation;
import com.wokite.net.consultation.domain.model.TypeConsultation;
import com.wokite.net.consultation.domain.repository.ConsultationRepository;
import com.wokite.net.shared.persistence.RecordStatus;
import com.wokite.net.shared.security.service.CommonService;
import com.wokite.net.shared.web.error.BusinessException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ConsultationServiceTest {

    @Mock
    private ConsultationRepository consultationRepository;

    @Mock
    private CommonService commonService;

    @InjectMocks
    private ConsultationService consultationService;

    private UUID consultationUuid;
    private UUID patientUuid;
    private UUID medecinUuid;
    private UUID rendezVousUuid;

    @BeforeEach
    void setUp() {
        consultationUuid = UUID.randomUUID();
        patientUuid = UUID.randomUUID();
        medecinUuid = UUID.randomUUID();
        rendezVousUuid = UUID.randomUUID();
    }

    @Test
    void shouldSearchConsultationsWithFilters() {
        Consultation consultation = consultation();
        consultation.setTypeConsultation(TypeConsultation.SUIVI);

        ConsultationRechercheRequest request =
                new ConsultationRechercheRequest(
                        TypeConsultation.SUIVI,
                        StatutConsultation.EN_COURS,
                        11,
                        2026
                );

        Pageable pageable = PageRequest.of(0, 20);

        Page<Consultation> page =
                new PageImpl<>(
                        List.of(consultation),
                        pageable,
                        1
                );

        when(commonService.getCurrentUserUuid())
                .thenReturn(medecinUuid);

        when(consultationRepository.rechercher(
                eq(medecinUuid),
                eq(RecordStatus.ACTIVE),
                eq(TypeConsultation.SUIVI),
                eq(StatutConsultation.EN_COURS),
                eq(2026),
                eq(11),
                eq(pageable)
        )).thenReturn(page);

        Page<ConsultationListeResponse> result =
                consultationService.rechercher(request, pageable);

        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        assertEquals(1, result.getContent().size());
        assertEquals(
                consultationUuid,
                result.getContent().getFirst().uuid()
        );
        assertEquals(
                TypeConsultation.SUIVI,
                result.getContent().getFirst().typeConsultation()
        );
        assertEquals(
                StatutConsultation.EN_COURS,
                result.getContent().getFirst().statutConsultation()
        );

        verify(consultationRepository).rechercher(
                medecinUuid,
                RecordStatus.ACTIVE,
                TypeConsultation.SUIVI,
                StatutConsultation.EN_COURS,
                2026,
                11,
                pageable
        );
    }

    @Test
    void shouldRejectInvalidMonth() {
        ConsultationRechercheRequest request =
                new ConsultationRechercheRequest(
                        null,
                        null,
                        13,
                        2026
                );

        Pageable pageable = PageRequest.of(0, 20);

        BusinessException exception = assertThrows(
                BusinessException.class,
                () -> consultationService.rechercher(request, pageable)
        );

        assertEquals(
                "Le mois doit être compris entre 1 et 12.",
                exception.getMessage()
        );

        verify(consultationRepository, never()).rechercher(
                any(),
                any(),
                any(),
                any(),
                any(),
                any(),
                any()
        );

        verify(commonService, never()).getCurrentUserUuid();
    }

    @Test
    void shouldRejectInvalidYear() {
        ConsultationRechercheRequest request =
                new ConsultationRechercheRequest(
                        null,
                        null,
                        null,
                        1999
                );

        Pageable pageable = PageRequest.of(0, 20);

        BusinessException exception = assertThrows(
                BusinessException.class,
                () -> consultationService.rechercher(request, pageable)
        );

        assertEquals(
                "L'année est invalide.",
                exception.getMessage()
        );

        verify(consultationRepository, never()).rechercher(
                any(),
                any(),
                any(),
                any(),
                any(),
                any(),
                any()
        );

        verify(commonService, never()).getCurrentUserUuid();
    }

    @Test
    void shouldSearchConsultationsByPatient() {
        Consultation consultation = consultation();

        when(
                consultationRepository
                        .findByPatientUuidAndRecordStatusOrderByDateConsultationDesc(
                                patientUuid,
                                RecordStatus.ACTIVE
                        )
        ).thenReturn(List.of(consultation));

        List<ConsultationListeResponse> result =
                consultationService.rechercherParPatient(patientUuid);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(
                consultationUuid,
                result.getFirst().uuid()
        );

        verify(consultationRepository)
                .findByPatientUuidAndRecordStatusOrderByDateConsultationDesc(
                        patientUuid,
                        RecordStatus.ACTIVE
                );
    }

    @Test
    void shouldSearchConsultationsByCurrentDoctor() {
        Consultation consultation = consultation();

        when(commonService.getCurrentUserUuid())
                .thenReturn(medecinUuid);

        when(
                consultationRepository
                        .findByMedecinUuidAndRecordStatusOrderByDateConsultationDesc(
                                medecinUuid,
                                RecordStatus.ACTIVE
                        )
        ).thenReturn(List.of(consultation));

        List<ConsultationListeResponse> result =
                consultationService.rechercherParMedecin();

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(
                consultationUuid,
                result.getFirst().uuid()
        );

        verify(consultationRepository)
                .findByMedecinUuidAndRecordStatusOrderByDateConsultationDesc(
                        medecinUuid,
                        RecordStatus.ACTIVE
                );
    }

    @Test
    void shouldFindConsultationByUuid() {
        Consultation consultation = consultation();

        when(
                consultationRepository.findByUuidAndRecordStatus(
                        consultationUuid,
                        RecordStatus.ACTIVE
                )
        ).thenReturn(Optional.of(consultation));

        ConsultationResponse result =
                consultationService.rechercherParUuid(consultationUuid);

        assertNotNull(result);
        assertEquals(consultationUuid, result.uuid());
        assertEquals(patientUuid, result.patientUuid());
        assertEquals(medecinUuid, result.medecinUuid());
        assertEquals(
                StatutConsultation.EN_COURS,
                result.statut()
        );
    }

    @Test
    void shouldThrowWhenConsultationDoesNotExist() {
        when(
                consultationRepository.findByUuidAndRecordStatus(
                        consultationUuid,
                        RecordStatus.ACTIVE
                )
        ).thenReturn(Optional.empty());

        BusinessException exception = assertThrows(
                BusinessException.class,
                () -> consultationService.rechercherParUuid(
                        consultationUuid
                )
        );

        assertEquals(
                "Consultation introuvable.",
                exception.getMessage()
        );
    }

    @Test
    void shouldStartConsultation() {
        CreerConsultationRequest request = creerRequest();

        when(commonService.getCurrentUserUuid())
                .thenReturn(medecinUuid);

        when(consultationRepository.saveAndFlush(any(Consultation.class)))
                .thenAnswer(invocation -> {
                    Consultation consultation =
                            invocation.getArgument(0);

                    consultation.setUuid(consultationUuid);

                    return consultation;
                });

        ConsultationResponse response =
                consultationService.demarrer(request);

        assertThat(response).isNotNull();
        assertThat(response.uuid()).isEqualTo(consultationUuid);
        assertThat(response.patientUuid()).isEqualTo(patientUuid);
        assertThat(response.medecinUuid()).isEqualTo(medecinUuid);
        assertThat(response.rendezVousUuid()).isEqualTo(rendezVousUuid);
        assertThat(response.statut())
                .isEqualTo(StatutConsultation.EN_COURS);

        verify(commonService)
                .getCurrentUserUuid();

        verify(consultationRepository)
                .saveAndFlush(any(Consultation.class));
    }

    @Test
    void shouldStartConsultationWithoutAppointment() {
        CreerConsultationRequest request = new CreerConsultationRequest(
                patientUuid,
                null,
                LocalDateTime.of(2026, 11, 30, 10, 30),
                TypeConsultation.PREMIERE_CONSULTATION,
                "Fièvre",
                "Fièvre depuis deux jours",
                "Examen clinique normal",
                null,
                "Surveillance",
                new BigDecimal("12.50"),
                new BigDecimal("90.0"),
                new BigDecimal("48.0"),
                new BigDecimal("38.2")
        );

        when(commonService.getCurrentUserUuid())
                .thenReturn(medecinUuid);

        when(consultationRepository.saveAndFlush(any(Consultation.class)))
                .thenAnswer(invocation -> {
                    Consultation consultation =
                            invocation.getArgument(0);

                    consultation.setUuid(consultationUuid);

                    return consultation;
                });

        ConsultationResponse response =
                consultationService.demarrer(request);

        assertThat(response).isNotNull();
        assertThat(response.uuid()).isEqualTo(consultationUuid);
        assertThat(response.patientUuid()).isEqualTo(patientUuid);
        assertThat(response.medecinUuid()).isEqualTo(medecinUuid);
        assertThat(response.rendezVousUuid()).isNull();
        assertThat(response.statut())
                .isEqualTo(StatutConsultation.EN_COURS);

        verify(
                consultationRepository,
                never()
        ).existsByRendezVousUuidAndRecordStatus(
                any(),
                any()
        );

        verify(consultationRepository)
                .saveAndFlush(any(Consultation.class));
    }

    @Test
    void shouldRejectStartingConsultationWhenAppointmentAlreadyHasConsultation() {
        CreerConsultationRequest request =
                creerRequest();

        when(
                consultationRepository.existsByRendezVousUuidAndRecordStatus(
                        rendezVousUuid,
                        RecordStatus.ACTIVE
                )
        ).thenReturn(true);

        BusinessException exception = assertThrows(
                BusinessException.class,
                () -> consultationService.demarrer(request)
        );

        assertEquals(
                "Une consultation existe déjà pour ce rendez-vous.",
                exception.getMessage()
        );

        verify(
                commonService,
                never()
        ).getCurrentUserUuid();

        verify(
                consultationRepository,
                never()
        ).saveAndFlush(any(Consultation.class));
    }

    @Test
    void shouldModifyConsultation() {
        Consultation consultation = consultation();

        ModifierConsultationRequest request =
                modifierRequest();

        when(
                consultationRepository.findByUuidAndRecordStatus(
                        consultationUuid,
                        RecordStatus.ACTIVE
                )
        ).thenReturn(Optional.of(consultation));

        consultationService.modifier(
                consultationUuid,
                request
        );

        assertEquals(
                LocalDateTime.of(2026, 11, 30, 11, 0),
                consultation.getDateConsultation()
        );
        assertEquals(
                TypeConsultation.SUIVI,
                consultation.getTypeConsultation()
        );
        assertEquals(
                "Contrôle",
                consultation.getMotif()
        );
        assertEquals(
                new BigDecimal("13.00"),
                consultation.getPoidsKg()
        );

        verify(consultationRepository)
                .save(consultation);
    }

    @Test
    void shouldNotModifyCompletedConsultation() {
        Consultation consultation = consultation();
        consultation.setStatutConsultation(
                StatutConsultation.TERMINEE
        );

        when(
                consultationRepository.findByUuidAndRecordStatus(
                        consultationUuid,
                        RecordStatus.ACTIVE
                )
        ).thenReturn(Optional.of(consultation));

        BusinessException exception = assertThrows(
                BusinessException.class,
                () -> consultationService.modifier(
                        consultationUuid,
                        modifierRequest()
                )
        );

        assertEquals(
                "Une consultation terminée ne peut plus être modifiée.",
                exception.getMessage()
        );

        verify(
                consultationRepository,
                never()
        ).save(any(Consultation.class));
    }

    @Test
    void shouldNotModifyCancelledConsultation() {
        Consultation consultation = consultation();
        consultation.setStatutConsultation(
                StatutConsultation.ANNULEE
        );

        when(
                consultationRepository.findByUuidAndRecordStatus(
                        consultationUuid,
                        RecordStatus.ACTIVE
                )
        ).thenReturn(Optional.of(consultation));

        BusinessException exception = assertThrows(
                BusinessException.class,
                () -> consultationService.modifier(
                        consultationUuid,
                        modifierRequest()
                )
        );

        assertEquals(
                "Une consultation annulée ne peut plus être modifiée.",
                exception.getMessage()
        );

        verify(
                consultationRepository,
                never()
        ).save(any(Consultation.class));
    }

    @Test
    void shouldCompleteConsultation() {
        Consultation consultation = consultation();

        when(
                consultationRepository.findByUuidAndRecordStatus(
                        consultationUuid,
                        RecordStatus.ACTIVE
                )
        ).thenReturn(Optional.of(consultation));

        consultationService.terminer(consultationUuid);

        assertEquals(
                StatutConsultation.TERMINEE,
                consultation.getStatutConsultation()
        );

        verify(consultationRepository)
                .save(consultation);
    }

    @Test
    void shouldNotCompleteAlreadyCompletedConsultation() {
        Consultation consultation = consultation();
        consultation.setStatutConsultation(
                StatutConsultation.TERMINEE
        );

        when(
                consultationRepository.findByUuidAndRecordStatus(
                        consultationUuid,
                        RecordStatus.ACTIVE
                )
        ).thenReturn(Optional.of(consultation));

        BusinessException exception = assertThrows(
                BusinessException.class,
                () -> consultationService.terminer(consultationUuid)
        );

        assertEquals(
                "La consultation est déjà terminée.",
                exception.getMessage()
        );

        verify(
                consultationRepository,
                never()
        ).save(any(Consultation.class));
    }

    @Test
    void shouldNotCompleteCancelledConsultation() {
        Consultation consultation = consultation();
        consultation.setStatutConsultation(
                StatutConsultation.ANNULEE
        );

        when(
                consultationRepository.findByUuidAndRecordStatus(
                        consultationUuid,
                        RecordStatus.ACTIVE
                )
        ).thenReturn(Optional.of(consultation));

        BusinessException exception = assertThrows(
                BusinessException.class,
                () -> consultationService.terminer(consultationUuid)
        );

        assertEquals(
                "Une consultation annulée ne peut pas être terminée.",
                exception.getMessage()
        );

        verify(
                consultationRepository,
                never()
        ).save(any(Consultation.class));
    }

    @Test
    void shouldCancelConsultation() {
        Consultation consultation = consultation();

        when(
                consultationRepository.findByUuidAndRecordStatus(
                        consultationUuid,
                        RecordStatus.ACTIVE
                )
        ).thenReturn(Optional.of(consultation));

        consultationService.annuler(consultationUuid);

        assertEquals(
                StatutConsultation.ANNULEE,
                consultation.getStatutConsultation()
        );

        verify(consultationRepository)
                .save(consultation);
    }

    @Test
    void shouldNotCancelCompletedConsultation() {
        Consultation consultation = consultation();
        consultation.setStatutConsultation(
                StatutConsultation.TERMINEE
        );

        when(
                consultationRepository.findByUuidAndRecordStatus(
                        consultationUuid,
                        RecordStatus.ACTIVE
                )
        ).thenReturn(Optional.of(consultation));

        BusinessException exception = assertThrows(
                BusinessException.class,
                () -> consultationService.annuler(consultationUuid)
        );

        assertEquals(
                "Une consultation terminée ne peut pas être annulée.",
                exception.getMessage()
        );

        verify(
                consultationRepository,
                never()
        ).save(any(Consultation.class));
    }

    @Test
    void shouldNotCancelAlreadyCancelledConsultation() {
        Consultation consultation = consultation();
        consultation.setStatutConsultation(
                StatutConsultation.ANNULEE
        );

        when(
                consultationRepository.findByUuidAndRecordStatus(
                        consultationUuid,
                        RecordStatus.ACTIVE
                )
        ).thenReturn(Optional.of(consultation));

        BusinessException exception = assertThrows(
                BusinessException.class,
                () -> consultationService.annuler(consultationUuid)
        );

        assertEquals(
                "La consultation est déjà annulée.",
                exception.getMessage()
        );

        verify(
                consultationRepository,
                never()
        ).save(any(Consultation.class));
    }

    @Test
    void shouldDeleteConsultation() {
        Consultation consultation = consultation();

        when(
                consultationRepository.findByUuidAndRecordStatus(
                        consultationUuid,
                        RecordStatus.ACTIVE
                )
        ).thenReturn(Optional.of(consultation));

        consultationService.supprimer(consultationUuid);

        assertEquals(
                RecordStatus.DELETED,
                consultation.getRecordStatus()
        );

        verify(consultationRepository)
                .save(consultation);
    }

    @Test
    void shouldNotDeleteCompletedConsultation() {
        Consultation consultation = consultation();
        consultation.setStatutConsultation(
                StatutConsultation.TERMINEE
        );

        when(
                consultationRepository.findByUuidAndRecordStatus(
                        consultationUuid,
                        RecordStatus.ACTIVE
                )
        ).thenReturn(Optional.of(consultation));

        BusinessException exception = assertThrows(
                BusinessException.class,
                () -> consultationService.supprimer(consultationUuid)
        );

        assertEquals(
                "Une consultation terminée ne peut pas être supprimée.",
                exception.getMessage()
        );

        verify(
                consultationRepository,
                never()
        ).save(any(Consultation.class));
    }

    @Test
    void shouldSearchPatientConsultationsByStatus() {
        Consultation consultation = consultation();

        when(
                consultationRepository
                        .findByPatientUuidAndStatutConsultationAndRecordStatusOrderByDateConsultationDesc(
                                patientUuid,
                                StatutConsultation.EN_COURS,
                                RecordStatus.ACTIVE
                        )
        ).thenReturn(List.of(consultation));

        List<ConsultationListeResponse> result =
                consultationService.rechercherParPatientEtStatut(
                        patientUuid,
                        StatutConsultation.EN_COURS
                );

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(
                consultationUuid,
                result.getFirst().uuid()
        );
        assertEquals(
                StatutConsultation.EN_COURS,
                result.getFirst().statutConsultation()
        );
    }

    private Consultation consultation() {
        Consultation consultation = new Consultation();

        consultation.setUuid(consultationUuid);
        consultation.setPatientUuid(patientUuid);
        consultation.setMedecinUuid(medecinUuid);
        consultation.setRendezVousUuid(rendezVousUuid);
        consultation.setDateConsultation(
                LocalDateTime.of(2026, 11, 30, 10, 30)
        );
        consultation.setTypeConsultation(
                TypeConsultation.PREMIERE_CONSULTATION
        );
        consultation.setStatutConsultation(
                StatutConsultation.EN_COURS
        );
        consultation.setMotif("Fièvre");
        consultation.setAnamnese("Fièvre depuis deux jours");
        consultation.setExamenClinique("Examen clinique normal");
        consultation.setDiagnostic("Syndrome viral");
        consultation.setConduiteATenir(
                "Hydratation et surveillance"
        );
        consultation.setPoidsKg(new BigDecimal("12.50"));
        consultation.setTailleCm(new BigDecimal("90.0"));
        consultation.setPerimetreCranienCm(
                new BigDecimal("48.0")
        );
        consultation.setTemperatureCelsius(
                new BigDecimal("38.2")
        );
        consultation.setRecordStatus(RecordStatus.ACTIVE);

        return consultation;
    }

    private CreerConsultationRequest creerRequest() {
        return new CreerConsultationRequest(
                patientUuid,
                rendezVousUuid,
                LocalDateTime.of(2026, 11, 30, 10, 30),
                TypeConsultation.PREMIERE_CONSULTATION,
                "Fièvre",
                "Fièvre depuis deux jours",
                "Examen clinique normal",
                "Syndrome viral",
                "Hydratation et surveillance",
                new BigDecimal("12.50"),
                new BigDecimal("90.0"),
                new BigDecimal("48.0"),
                new BigDecimal("38.2")
        );
    }

    private ModifierConsultationRequest modifierRequest() {
        return new ModifierConsultationRequest(
                LocalDateTime.of(2026, 11, 30, 11, 0),
                TypeConsultation.SUIVI,
                "Contrôle",
                "Évolution favorable",
                "Examen normal",
                "Pas de complication",
                "Poursuite du suivi",
                new BigDecimal("13.00"),
                new BigDecimal("92.0"),
                new BigDecimal("49.0"),
                new BigDecimal("37.2")
        );
    }
}