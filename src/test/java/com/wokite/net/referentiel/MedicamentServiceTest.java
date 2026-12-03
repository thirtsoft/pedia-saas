package com.wokite.net.referentiel;

import com.wokite.net.referentiel.application.dto.CreerMedicamentRequest;
import com.wokite.net.referentiel.application.dto.MedicamentResponse;
import com.wokite.net.referentiel.application.dto.ModifierMedicamentRequest;
import com.wokite.net.referentiel.application.service.MedicamentService;
import com.wokite.net.referentiel.domain.model.Medicament;
import com.wokite.net.referentiel.domain.repository.MedicamentRepository;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MedicamentServiceTest {

    @Mock
    private MedicamentRepository repository;

    @InjectMocks
    private MedicamentService service;

    private UUID uuid;

    @BeforeEach
    void setUp() {
        uuid = UUID.randomUUID();
    }

    @Test
    void shouldCreateMedicament() {
        CreerMedicamentRequest request = new CreerMedicamentRequest("Paracétamol 500 mg", "Comprimé");

        Medicament saved = new Medicament();
        saved.setUuid(uuid);
        saved.setNom("Paracétamol 500 mg");
        saved.setFormeGalenique("Comprimé");

        when(repository.save(any(Medicament.class))).thenReturn(saved);

        MedicamentResponse response = service.creer(request);

        Assertions.assertEquals(uuid, response.uuid());
        Assertions.assertEquals("Paracétamol 500 mg", response.nom());
        Assertions.assertEquals("Comprimé", response.formeGalenique());
    }

    @Test
    void shouldUpdateMedicament() {
        Medicament medicament = new Medicament();
        medicament.setUuid(uuid);
        medicament.setNom("Paracétamol 500 mg");
        medicament.setFormeGalenique("Comprimé");

        when(repository.findByUuid(uuid)).thenReturn(java.util.Optional.of(medicament));
        when(repository.save(any(Medicament.class))).thenReturn(medicament);

        MedicamentResponse response = service.modifier(
                uuid,
                new ModifierMedicamentRequest(
                        "Paracétamol 500 mg", "Comprimé"
                )
        );
        Assertions.assertEquals("Paracétamol 500 mg", response.nom());
    }

    @Test
    void shouldThrowWhenMedicamentDoesNotExist() {
        when(repository.findByUuid(uuid)).thenReturn(java.util.Optional.empty());

        assertThrows(
                IllegalArgumentException.class,
                () -> service.rechercherParUuid(uuid)
        );
    }
}