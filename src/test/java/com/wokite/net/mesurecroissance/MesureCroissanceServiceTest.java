package com.wokite.net.mesurecroissance;

import com.wokite.net.mesurecroissance.application.dto.CreerMesureCroissanceRequest;
import com.wokite.net.mesurecroissance.application.dto.ModifierMesureCroissanceRequest;
import com.wokite.net.mesurecroissance.application.service.MesureCroissanceService;
import com.wokite.net.mesurecroissance.domain.model.MesureCroissance;
import com.wokite.net.mesurecroissance.domain.repository.MesureCroissanceRepository;
import com.wokite.net.shared.persistence.RecordStatus;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MesureCroissanceServiceTest {

    @Mock
    private MesureCroissanceRepository repository;

    @InjectMocks
    private MesureCroissanceService service;

    private UUID patientUuid;
    private UUID mesureUuid;

    @BeforeEach
    void setUp() {
        patientUuid = UUID.randomUUID();
        mesureUuid = UUID.randomUUID();
    }

    @Test
    void shouldCreateMeasure() {
        CreerMesureCroissanceRequest request = new CreerMesureCroissanceRequest(
                patientUuid,
                LocalDateTime.of(2026, 2, 10, 10, 0),
                new BigDecimal("9.50"),
                new BigDecimal("72.5"),
                new BigDecimal("45.0")
        );

        MesureCroissance saved = new MesureCroissance();
        saved.setPatientUuid(patientUuid);
        saved.setDateMesure(request.dateMesure());
        saved.setPoidsKg(request.poidsKg());
        saved.setTailleCm(request.tailleCm());
        saved.setPerimetreCranienCm(request.perimetreCranienCm());
        saved.setRecordStatus(RecordStatus.ACTIVE);

        when(repository.save(any(MesureCroissance.class))).thenReturn(saved);

        var result = service.creer(request);

        assertThat(result.patientUuid()).isEqualTo(patientUuid);
        assertThat(result.poidsKg()).isEqualByComparingTo("9.50");
        assertThat(result.tailleCm()).isEqualByComparingTo("72.5");
        assertThat(result.perimetreCranienCm()).isEqualByComparingTo("45.0");

        verify(repository).save(any(MesureCroissance.class));
    }

    @Test
    void shouldFindMeasureByUuid() {
        MesureCroissance mesure = new MesureCroissance();
        mesure.setUuid(mesureUuid);
        mesure.setPatientUuid(patientUuid);
        mesure.setDateMesure(LocalDateTime.now());
        mesure.setPoidsKg(new BigDecimal("10.00"));
        mesure.setRecordStatus(RecordStatus.ACTIVE);

        when(repository.findByUuidAndRecordStatus(mesureUuid, RecordStatus.ACTIVE)).thenReturn(Optional.of(mesure));

        var result = service.rechercherParUuid(mesureUuid);

        assertThat(result.uuid()).isEqualTo(mesureUuid);
        assertThat(result.patientUuid()).isEqualTo(patientUuid);
    }

    @Test
    void shouldThrowWhenMeasureDoesNotExist() {
        when(repository.findByUuidAndRecordStatus(mesureUuid, RecordStatus.ACTIVE)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.rechercherParUuid(mesureUuid)).isInstanceOf(EntityNotFoundException.class);
    }

    @Test
    void shouldUpdateMeasure() {
        MesureCroissance mesure = new MesureCroissance();
        mesure.setUuid(mesureUuid);
        mesure.setPatientUuid(patientUuid);
        mesure.setDateMesure(LocalDateTime.of(2026, 1, 10, 10, 0));
        mesure.setPoidsKg(new BigDecimal("9.00"));
        mesure.setRecordStatus(RecordStatus.ACTIVE);

        when(repository.findByUuidAndRecordStatus(mesureUuid, RecordStatus.ACTIVE)).thenReturn(Optional.of(mesure));

        when(repository.save(any(MesureCroissance.class))).thenAnswer(invocation -> invocation.getArgument(0));

        ModifierMesureCroissanceRequest request = new ModifierMesureCroissanceRequest(
                LocalDateTime.of(2026, 2, 10, 10, 0),
                new BigDecimal("9.50"),
                new BigDecimal("72.5"),
                new BigDecimal("45.0")
        );

        var result = service.modifier(mesureUuid, request);

        assertThat(result.poidsKg()).isEqualByComparingTo("9.50");
        assertThat(result.tailleCm()).isEqualByComparingTo("72.5");
        assertThat(result.perimetreCranienCm()).isEqualByComparingTo("45.0");

        verify(repository).save(mesure);
    }

    @Test
    void shouldSoftDeleteMeasure() {
        MesureCroissance mesure = new MesureCroissance();
        mesure.setUuid(mesureUuid);
        mesure.setPatientUuid(patientUuid);
        mesure.setDateMesure(LocalDateTime.now());
        mesure.setRecordStatus(RecordStatus.ACTIVE);

        when(repository.findByUuidAndRecordStatus(mesureUuid, RecordStatus.ACTIVE)).thenReturn(Optional.of(mesure));

        when(repository.save(any(MesureCroissance.class))).thenAnswer(invocation -> invocation.getArgument(0));

        service.supprimer(mesureUuid);

        assertThat(mesure.getRecordStatus()).isEqualTo(RecordStatus.DELETED);

        verify(repository).save(mesure);
    }
}