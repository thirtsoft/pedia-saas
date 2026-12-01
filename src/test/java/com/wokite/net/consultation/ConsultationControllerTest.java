package com.wokite.net.consultation;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.wokite.net.consultation.application.dto.ConsultationListeResponse;
import com.wokite.net.consultation.application.dto.ConsultationRechercheRequest;
import com.wokite.net.consultation.application.dto.ConsultationResponse;
import com.wokite.net.consultation.application.dto.CreerConsultationRequest;
import com.wokite.net.consultation.application.dto.ModifierConsultationRequest;
import com.wokite.net.consultation.application.service.ConsultationService;
import com.wokite.net.consultation.controller.ConsultationController;
import com.wokite.net.consultation.domain.model.StatutConsultation;
import com.wokite.net.consultation.domain.model.TypeConsultation;
import com.wokite.net.shared.persistence.RecordStatus;
import com.wokite.net.shared.security.JwtService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ConsultationController.class)
@AutoConfigureMockMvc(addFilters = false)
class ConsultationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private ConsultationService consultationService;

    @MockitoBean
    private JwtService jwtService;

    private final UUID consultationUuid = UUID.randomUUID();
    private final UUID patientUuid = UUID.randomUUID();
    private final UUID medecinUuid = UUID.randomUUID();
    private final UUID rendezVousUuid = UUID.randomUUID();

    @Test
    void shouldSearchConsultationsPaged() throws Exception {
        ConsultationListeResponse response =
                new ConsultationListeResponse(
                        consultationUuid,
                        LocalDateTime.of(2026, 11, 30, 10, 30),
                        TypeConsultation.SUIVI,
                        "Contrôle",
                        StatutConsultation.EN_COURS,
                        RecordStatus.ACTIVE
                );

        Page<ConsultationListeResponse> page =
                new PageImpl<>(
                        List.of(response),
                        PageRequest.of(0, 20),
                        1
                );

        ConsultationRechercheRequest request =
                new ConsultationRechercheRequest(
                        TypeConsultation.SUIVI,
                        StatutConsultation.EN_COURS,
                        11,
                        2026
                );

        when(
                consultationService.rechercher(
                        any(ConsultationRechercheRequest.class),
                        any()
                )
        ).thenReturn(page);

        mockMvc.perform(
                        post("/consultations/search/page")
                                .param("page", "0")
                                .param("size", "20")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request))
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("SUCCESS"))
                .andExpect(jsonPath("$.result").value("OK"))
                .andExpect(jsonPath("$.data.content").isArray())
                .andExpect(jsonPath("$.data.content.length()").value(1))
                .andExpect(
                        jsonPath("$.data.content[0].uuid")
                                .value(consultationUuid.toString())
                )
                .andExpect(
                        jsonPath("$.data.content[0].typeConsultation")
                                .value("SUIVI")
                )
                .andExpect(
                        jsonPath("$.data.content[0].statutConsultation")
                                .value("EN_COURS")
                )
                .andExpect(jsonPath("$.data.totalElements").value(1))
                .andExpect(jsonPath("$.data.size").value(20))
                .andExpect(jsonPath("$.data.number").value(0));

        verify(consultationService)
                .rechercher(
                        any(ConsultationRechercheRequest.class),
                        any()
                );
    }

    @Test
    void shouldSearchConsultationsByPatient() throws Exception {
        ConsultationListeResponse response =
                consultationListeResponse();

        when(
                consultationService.rechercherParPatient(patientUuid)
        ).thenReturn(List.of(response));

        mockMvc.perform(
                        get(
                                "/consultations/patient/{patientUuid}",
                                patientUuid
                        )
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(
                        jsonPath("$[0].uuid")
                                .value(consultationUuid.toString())
                );

        verify(consultationService)
                .rechercherParPatient(patientUuid);
    }

    @Test
    void shouldSearchConsultationsByDoctor() throws Exception {
        ConsultationListeResponse response =
                consultationListeResponse();

        when(
                consultationService.rechercherParMedecin()
        ).thenReturn(List.of(response));

        mockMvc.perform(
                        get("/consultations/medecin")
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(1));

        verify(consultationService)
                .rechercherParMedecin();
    }

    @Test
    void shouldGetConsultationByUuid() throws Exception {
        ConsultationResponse response =
                consultationResponse();

        when(
                consultationService.rechercherParUuid(consultationUuid)
        ).thenReturn(response);

        mockMvc.perform(
                        get(
                                "/consultations/{uuid}",
                                consultationUuid
                        )
                )
                .andExpect(status().isOk())
                .andExpect(
                        jsonPath("$.uuid")
                                .value(consultationUuid.toString())
                )
                .andExpect(
                        jsonPath("$.patientUuid")
                                .value(patientUuid.toString())
                )
                .andExpect(
                        jsonPath("$.medecinUuid")
                                .value(medecinUuid.toString())
                )
                .andExpect(
                        jsonPath("$.statut")
                                .value("EN_COURS")
                );

        verify(consultationService)
                .rechercherParUuid(consultationUuid);
    }

    @Test
    void shouldStartConsultation() throws Exception {
        CreerConsultationRequest request =
                creerRequest();

        doNothing().when(consultationService).demarrer(
                any(CreerConsultationRequest.class)
        );

        mockMvc.perform(
                        post("/consultations/demarrer")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(
                                        objectMapper.writeValueAsString(request)
                                )
                )
                .andExpect(status().isCreated())
                .andExpect(
                        jsonPath("$").doesNotExist()
                );

        verify(consultationService)
                .demarrer(any(CreerConsultationRequest.class));
    }

    @Test
    void shouldRejectStartConsultationWhenPatientIsMissing()
            throws Exception {

        CreerConsultationRequest request =
                new CreerConsultationRequest(
                        null,
                        rendezVousUuid,
                        LocalDateTime.of(2026, 11, 30, 10, 30),
                        TypeConsultation.PREMIERE_CONSULTATION,
                        "Fièvre",
                        null,
                        null,
                        null,
                        null,
                        null,
                        null,
                        null,
                        null
                );

        mockMvc.perform(
                        post("/consultations/demarrer")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(
                                        objectMapper.writeValueAsString(request)
                                )
                )
                .andExpect(status().isBadRequest());

        verify(
                consultationService,
                never()
        ).demarrer(any(CreerConsultationRequest.class));
    }

    @Test
    void shouldModifyConsultation() throws Exception {
        ModifierConsultationRequest request =
                modifierRequest();

        doNothing().when(consultationService).modifier(
                eq(consultationUuid),
                any(ModifierConsultationRequest.class)
        );

        mockMvc.perform(
                        put(
                                "/consultations/{uuid}",
                                consultationUuid
                        )
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(
                                        objectMapper.writeValueAsString(request)
                                )
                )
                .andExpect(status().isNoContent())
                .andExpect(jsonPath("$").doesNotExist());

        verify(consultationService)
                .modifier(
                        eq(consultationUuid),
                        any(ModifierConsultationRequest.class)
                );
    }

    @Test
    void shouldCompleteConsultation() throws Exception {
        doNothing().when(consultationService)
                .terminer(consultationUuid);

        mockMvc.perform(
                        post(
                                "/consultations/{uuid}/terminer",
                                consultationUuid
                        )
                )
                .andExpect(status().isNoContent())
                .andExpect(jsonPath("$").doesNotExist());

        verify(consultationService)
                .terminer(consultationUuid);
    }

    @Test
    void shouldCancelConsultation() throws Exception {
        doNothing().when(consultationService)
                .annuler(consultationUuid);

        mockMvc.perform(
                        post(
                                "/consultations/{uuid}/annuler",
                                consultationUuid
                        )
                )
                .andExpect(status().isNoContent())
                .andExpect(jsonPath("$").doesNotExist());

        verify(consultationService)
                .annuler(consultationUuid);
    }

    @Test
    void shouldDeleteConsultation() throws Exception {
        doNothing().when(consultationService)
                .supprimer(consultationUuid);

        mockMvc.perform(
                        delete(
                                "/consultations/{uuid}",
                                consultationUuid
                        )
                )
                .andExpect(status().isNoContent())
                .andExpect(jsonPath("$").doesNotExist());

        verify(consultationService)
                .supprimer(consultationUuid);
    }

    @Test
    void shouldSearchPatientConsultationsByStatus()
            throws Exception {

        ConsultationListeResponse response =
                consultationListeResponse();

        when(
                consultationService.rechercherParPatientEtStatut(
                        patientUuid,
                        StatutConsultation.EN_COURS
                )
        ).thenReturn(List.of(response));

        mockMvc.perform(
                        get(
                                "/consultations/patient/{patientUuid}/statut/{statut}",
                                patientUuid,
                                StatutConsultation.EN_COURS
                        )
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(
                        jsonPath("$[0].statutConsultation")
                                .value("EN_COURS")
                );

        verify(consultationService)
                .rechercherParPatientEtStatut(
                        patientUuid,
                        StatutConsultation.EN_COURS
                );
    }

    private ConsultationListeResponse consultationListeResponse() {
        return new ConsultationListeResponse(
                consultationUuid,
                LocalDateTime.of(2026, 11, 30, 10, 30),
                TypeConsultation.PREMIERE_CONSULTATION,
                "Fièvre",
                StatutConsultation.EN_COURS,
                RecordStatus.ACTIVE
        );
    }

    private ConsultationResponse consultationResponse() {
        return new ConsultationResponse(
                consultationUuid,
                patientUuid,
                medecinUuid,
                rendezVousUuid,
                LocalDateTime.of(2026, 11, 30, 10, 30),
                TypeConsultation.PREMIERE_CONSULTATION,
                StatutConsultation.EN_COURS,
                "Fièvre",
                "Fièvre depuis deux jours",
                "Examen clinique normal",
                "Syndrome viral",
                "Hydratation et surveillance",
                new BigDecimal("12.50"),
                new BigDecimal("90.0"),
                new BigDecimal("48.0"),
                new BigDecimal("38.2"),
                RecordStatus.ACTIVE
        );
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