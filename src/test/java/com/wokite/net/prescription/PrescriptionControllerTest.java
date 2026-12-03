package com.wokite.net.prescription;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.wokite.net.prescription.application.dto.CreerLignePrescriptionRequest;
import com.wokite.net.prescription.application.dto.CreerPrescriptionRequest;
import com.wokite.net.prescription.application.dto.PrescriptionResponse;
import com.wokite.net.prescription.application.service.PrescriptionService;
import com.wokite.net.prescription.web.PrescriptionController;
import com.wokite.net.shared.persistence.RecordStatus;
import com.wokite.net.shared.security.JwtService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(PrescriptionController.class)
@AutoConfigureMockMvc(addFilters = false)
class PrescriptionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private PrescriptionService service;

    @MockitoBean
    private JwtService jwtService;

    @Test
    void shouldCreatePrescription() throws Exception {
        UUID patientUuid = UUID.randomUUID();
        UUID consultationUuid = UUID.randomUUID();
        UUID medicamentUuid = UUID.randomUUID();
        UUID prescriptionUuid = UUID.randomUUID();

        CreerPrescriptionRequest request =
                new CreerPrescriptionRequest(
                        patientUuid,
                        consultationUuid,
                        LocalDateTime.now(),
                        List.of(
                                new CreerLignePrescriptionRequest(
                                        medicamentUuid,
                                        "1 comprimé",
                                        "Orale",
                                        "3 fois par jour",
                                        "5 jours",
                                        "15",
                                        "Après les repas"
                                )
                        )
                );

        when(service.creer(any(CreerPrescriptionRequest.class)))
                .thenReturn(
                        new PrescriptionResponse(
                                prescriptionUuid,
                                patientUuid,
                                consultationUuid,
                                request.datePrescription(),
                                List.of(),
                                RecordStatus.ACTIVE
                        )
                );

        mockMvc.perform(
                        post("/prescriptions")
                                .with(csrf())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request))
                )
                .andExpect(status().isCreated());
    }
}