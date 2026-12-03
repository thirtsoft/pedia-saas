package com.wokite.net.rendezvous;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.wokite.net.rendezvous.application.dto.RendezVousCreateRequest;
import com.wokite.net.rendezvous.application.dto.RendezVousResponse;
import com.wokite.net.rendezvous.application.dto.RendezVousUpdateRequest;
import com.wokite.net.rendezvous.application.service.RendezVousService;
import com.wokite.net.rendezvous.domain.exception.ConflitRendezVousException;
import com.wokite.net.rendezvous.domain.exception.RendezVousNotFoundException;
import com.wokite.net.rendezvous.domain.model.TypeRendezVous;
import com.wokite.net.rendezvous.web.RendezVousController;
import com.wokite.net.shared.security.JwtService;
import com.wokite.net.shared.web.error.GlobalExceptionHandler;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@Import(GlobalExceptionHandler.class)
@WebMvcTest(RendezVousController.class)
@AutoConfigureMockMvc(addFilters = false)
class RendezVousControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private RendezVousService rendezVousService;

    @MockitoBean
    private JwtService jwtService;

    @Test
    void shouldCreateRendezVous() throws Exception {

        UUID uuid = UUID.randomUUID();
        UUID patientUuid = UUID.randomUUID();
        UUID medecinUuid = UUID.randomUUID();
        UUID etatUuid = UUID.randomUUID();

        LocalDateTime debut =
                LocalDateTime.of(2026, 12, 10, 10, 0);

        RendezVousCreateRequest request = new RendezVousCreateRequest(
                patientUuid,
                medecinUuid,
                debut,
                30,
                TypeRendezVous.CONSULTATION,
                "Consultation de routine",
                "Première consultation"
        );

        RendezVousResponse response = new RendezVousResponse(
                uuid,
                patientUuid,
                medecinUuid,
                debut,
                debut.plusMinutes(30),
                30,
                TypeRendezVous.CONSULTATION,
                "Consultation de routine",
                "Première consultation",
                etatUuid,
                "PROGRAMME",
                "Programmé"
        );

        when(rendezVousService.creer(any(RendezVousCreateRequest.class)))
                .thenReturn(response);

        mockMvc.perform(
                        post("/rendez-vous")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request))
                )
                .andExpect(status().isCreated())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.uuid").value(uuid.toString()))
                .andExpect(jsonPath("$.patientUuid").value(patientUuid.toString()))
                .andExpect(jsonPath("$.medecinUuid").value(medecinUuid.toString()))
                .andExpect(jsonPath("$.dureeMinutes").value(30))
                .andExpect(jsonPath("$.typeRendezVous").value("CONSULTATION"))
                .andExpect(jsonPath("$.etatCode").value("PROGRAMME"))
                .andExpect(jsonPath("$.etatLibelle").value("Programmé"));
    }

    @Test
    void shouldRejectInvalidCreateRequest() throws Exception {

        RendezVousCreateRequest request = new RendezVousCreateRequest(
                null,
                null,
                null,
                0,
                null,
                "",
                null
        );

        mockMvc.perform(
                        post("/rendez-vous")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request))
                )
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldGetRendezVousByUuid() throws Exception {

        UUID uuid = UUID.randomUUID();
        UUID patientUuid = UUID.randomUUID();
        UUID medecinUuid = UUID.randomUUID();
        UUID etatUuid = UUID.randomUUID();

        LocalDateTime debut =
                LocalDateTime.of(2026, 12, 10, 14, 0);

        RendezVousResponse response = new RendezVousResponse(
                uuid,
                patientUuid,
                medecinUuid,
                debut,
                debut.plusMinutes(30),
                30,
                TypeRendezVous.SUIVI,
                "Suivi médical",
                null,
                etatUuid,
                "PROGRAMME",
                "Programmé"
        );

        when(rendezVousService.rechercherParUuid(uuid))
                .thenReturn(response);

        mockMvc.perform(
                        get("/rendez-vous/{uuid}", uuid)
                                .accept(MediaType.APPLICATION_JSON)
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.uuid").value(uuid.toString()))
                .andExpect(jsonPath("$.patientUuid").value(patientUuid.toString()))
                .andExpect(jsonPath("$.medecinUuid").value(medecinUuid.toString()))
                .andExpect(jsonPath("$.typeRendezVous").value("SUIVI"))
                .andExpect(jsonPath("$.etatCode").value("PROGRAMME"));
    }

    @Test
    void shouldReturn404WhenRendezVousDoesNotExist() throws Exception {

        UUID uuid = UUID.randomUUID();

        when(rendezVousService.rechercherParUuid(uuid))
                .thenThrow(new RendezVousNotFoundException(
                        "Rendez-vous introuvable : " + uuid
                ));

        mockMvc.perform(
                        get("/rendez-vous/{uuid}", uuid)
                )
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldUpdateRendezVous() throws Exception {

        UUID uuid = UUID.randomUUID();
        UUID patientUuid = UUID.randomUUID();
        UUID medecinUuid = UUID.randomUUID();
        UUID etatUuid = UUID.randomUUID();

        LocalDateTime debut =
                LocalDateTime.of(2026, 12, 11, 11, 0);

        RendezVousUpdateRequest request = new RendezVousUpdateRequest(
                patientUuid,
                medecinUuid,
                debut,
                45,
                TypeRendezVous.CONTROLE,
                "Contrôle médical",
                "Contrôle de croissance"
        );

        RendezVousResponse response = new RendezVousResponse(
                uuid,
                patientUuid,
                medecinUuid,
                debut,
                debut.plusMinutes(45),
                45,
                TypeRendezVous.CONTROLE,
                "Contrôle médical",
                "Contrôle de croissance",
                etatUuid,
                "PROGRAMME",
                "Programmé"
        );

        when(rendezVousService.modifier(
                eq(uuid),
                any(RendezVousUpdateRequest.class)
        )).thenReturn(response);

        mockMvc.perform(
                        put("/rendez-vous/{uuid}", uuid)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request))
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.uuid").value(uuid.toString()))
                .andExpect(jsonPath("$.dureeMinutes").value(45))
                .andExpect(jsonPath("$.typeRendezVous").value("CONTROLE"))
                .andExpect(jsonPath("$.motif").value("Contrôle médical"))
                .andExpect(jsonPath("$.note").value("Contrôle de croissance"));
    }

    @Test
    void shouldReturn409WhenAppointmentConflicts() throws Exception {

        UUID patientUuid = UUID.randomUUID();
        UUID medecinUuid = UUID.randomUUID();

        LocalDateTime debut =
                LocalDateTime.of(2026, 12, 10, 10, 0);

        RendezVousCreateRequest request = new RendezVousCreateRequest(
                patientUuid,
                medecinUuid,
                debut,
                30,
                TypeRendezVous.CONSULTATION,
                "Consultation",
                null
        );

        when(rendezVousService.creer(any(RendezVousCreateRequest.class)))
                .thenThrow(new ConflitRendezVousException(
                        "Le médecin a déjà un rendez-vous sur cette plage horaire."
                ));

        mockMvc.perform(
                        post("/rendez-vous")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request))
                )
                .andExpect(status().isConflict());
    }

    @Test
    void shouldDeleteRendezVous() throws Exception {

        UUID uuid = UUID.randomUUID();

        mockMvc.perform(
                        delete("/rendez-vous/{uuid}", uuid)
                )
                .andExpect(status().isNoContent());
    }

    @Test
    void shouldReturn404WhenDeletingUnknownRendezVous() throws Exception {

        UUID uuid = UUID.randomUUID();

        doThrow(new RendezVousNotFoundException(
                "Rendez-vous introuvable : " + uuid
        ))
                .when(rendezVousService)
                .supprimer(uuid);

        mockMvc.perform(
                        delete("/rendez-vous/{uuid}", uuid)
                )
                .andExpect(status().isNotFound());
    }
}