package com.wokite.net.mesurecroissance;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.wokite.net.mesurecroissance.application.dto.CreerMesureCroissanceRequest;
import com.wokite.net.mesurecroissance.application.dto.MesureCroissanceResponse;
import com.wokite.net.mesurecroissance.application.service.MesureCroissanceService;
import com.wokite.net.mesurecroissance.web.MesureCroissanceController;
import com.wokite.net.shared.persistence.RecordStatus;
import com.wokite.net.shared.security.JwtService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(MesureCroissanceController.class)
@AutoConfigureMockMvc(addFilters = false)
class MesureCroissanceControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private MesureCroissanceService service;

    @MockitoBean
    private JwtService jwtService;

    @Test
    void shouldCreateMeasure() throws Exception {
        UUID patientUuid = UUID.randomUUID();
        UUID mesureUuid = UUID.randomUUID();
        CreerMesureCroissanceRequest request = new CreerMesureCroissanceRequest(
                patientUuid,
                LocalDateTime.of(2026, 2, 10, 10, 0),
                new BigDecimal("9.50"),
                new BigDecimal("72.5"),
                new BigDecimal("45.0")
        );

        MesureCroissanceResponse response = new MesureCroissanceResponse(
                mesureUuid,
                patientUuid,
                request.dateMesure(),
                request.poidsKg(),
                request.tailleCm(),
                request.perimetreCranienCm(),
                RecordStatus.ACTIVE
        );

        when(service.creer(any(CreerMesureCroissanceRequest.class))).thenReturn(response);

        mockMvc.perform(post("/mesures-croissance")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request))
                )
                .andExpect(status().isCreated());
    }

    @Test
    void shouldRejectRequestWithoutPatient() throws Exception {
        CreerMesureCroissanceRequest request = new CreerMesureCroissanceRequest(
                null,
                LocalDateTime.of(2026, 2, 10, 10, 0),
                new BigDecimal("9.50"),
                null,
                null
        );

        mockMvc.perform(post("/mesures-croissance")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request))
                )
                .andExpect(status().isBadRequest());
    }
}