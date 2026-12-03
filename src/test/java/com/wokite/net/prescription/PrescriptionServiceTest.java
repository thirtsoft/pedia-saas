package com.wokite.net.prescription;

import com.wokite.net.prescription.application.dto.CreerLignePrescriptionRequest;
import com.wokite.net.prescription.application.dto.CreerPrescriptionRequest;
import com.wokite.net.prescription.application.dto.PrescriptionResponse;
import com.wokite.net.prescription.application.service.PrescriptionService;
import com.wokite.net.prescription.domain.model.Prescription;
import com.wokite.net.prescription.domain.repository.PrescriptionRepository;
import com.wokite.net.referentiel.domain.model.Medicament;
import com.wokite.net.referentiel.domain.repository.MedicamentRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PrescriptionServiceTest {

    @Mock
    private PrescriptionRepository prescriptionRepository;

    @Mock
    private MedicamentRepository medicamentRepository;

    @InjectMocks
    private PrescriptionService service;

    @Test
    void shouldCreatePrescriptionWithLines() {
        UUID patientUuid = UUID.randomUUID();
        UUID consultationUuid = UUID.randomUUID();
        UUID medicamentUuid = UUID.randomUUID();

        Medicament medicament = new Medicament();
        medicament.setUuid(medicamentUuid);
        medicament.setNom("Paracétamol 500 mg");
        medicament.setFormeGalenique("Comprimé");

        when(medicamentRepository.existsByUuid(medicamentUuid))
                .thenReturn(true);

        when(prescriptionRepository.save(any(Prescription.class)))
                .thenAnswer(invocation -> {
                    Prescription prescription = invocation.getArgument(0);
                    prescription.setUuid(UUID.randomUUID());
                    return prescription;
                });

        CreerPrescriptionRequest request =
                new CreerPrescriptionRequest(
                        patientUuid,
                        consultationUuid,
                        LocalDateTime.now(),
                        java.util.List.of(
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

        PrescriptionResponse response = service.creer(request);

        assertEquals(patientUuid, response.patientUuid());
        assertEquals(consultationUuid, response.consultationUuid());
        assertEquals(1, response.lignes().size());
        assertEquals(
                medicamentUuid,
                response.lignes().get(0).medicamentUuid()
        );
    }

    @Test
    void shouldRejectUnknownMedicament() {
        UUID medicamentUuid = UUID.randomUUID();

        when(medicamentRepository.existsByUuid(medicamentUuid))
                .thenReturn(false);

        CreerPrescriptionRequest request =
                new CreerPrescriptionRequest(
                        UUID.randomUUID(),
                        UUID.randomUUID(),
                        LocalDateTime.now(),
                        java.util.List.of(
                                new CreerLignePrescriptionRequest(
                                        medicamentUuid,
                                        "1 comprimé",
                                        "Orale",
                                        "3 fois par jour",
                                        "5 jours",
                                        "15",
                                        null
                                )
                        )
                );

        assertThrows(
                IllegalArgumentException.class,
                () -> service.creer(request)
        );
    }

    @Test
    void shouldFindPrescriptionByUuid() {
        UUID uuid = UUID.randomUUID();

        Prescription prescription = new Prescription();
        prescription.setUuid(uuid);
        prescription.setPatientUuid(UUID.randomUUID());
        prescription.setConsultationUuid(UUID.randomUUID());
        prescription.setDatePrescription(LocalDateTime.now());

        when(prescriptionRepository.findByUuid(uuid))
                .thenReturn(Optional.of(prescription));

        PrescriptionResponse response =
                service.rechercherParUuid(uuid);

        assertEquals(uuid, response.uuid());
    }
}