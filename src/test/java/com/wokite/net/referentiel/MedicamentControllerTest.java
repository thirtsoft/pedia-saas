package com.wokite.net.referentiel;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.wokite.net.referentiel.application.dto.CreerMedicamentRequest;
import com.wokite.net.referentiel.application.dto.MedicamentResponse;
import com.wokite.net.referentiel.application.service.EtatService;
import com.wokite.net.referentiel.application.service.MedicamentService;
import com.wokite.net.referentiel.application.service.VaccinReferentielService;
import com.wokite.net.referentiel.web.ReferentielController;
import com.wokite.net.shared.persistence.RecordStatus;
import com.wokite.net.shared.security.JwtService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ReferentielController.class)
@AutoConfigureMockMvc(addFilters = false)
class MedicamentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private MedicamentService service;

    @MockitoBean
    private VaccinReferentielService vaccinReferentielService;

    @MockitoBean
    private EtatService etatService;

    @MockitoBean
    private JwtService jwtService;

    @Test
    void shouldCreateMedicament() throws Exception {
        UUID uuid = UUID.randomUUID();

        when(service.creer(any(CreerMedicamentRequest.class)))
                .thenReturn(
                        new MedicamentResponse(
                                uuid,
                                "Paracétamol 500 mg",
                                "Comprimé",
                                RecordStatus.ACTIVE
                        )
                );

        CreerMedicamentRequest request =
                new CreerMedicamentRequest(
                        "Paracétamol 500 mg",
                        "Comprimé"
                );

        mockMvc.perform(
                        post("/referentiel/medicaments")
                                .with(csrf())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request))
                )
                .andExpect(status().isCreated());
    }
}