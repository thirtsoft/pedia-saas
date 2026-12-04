package com.wokite.net.onboarding;

import com.wokite.net.onboarding.application.dto.OnboardingEntrepriseRequest;
import com.wokite.net.onboarding.application.dto.OnboardingPlanRequest;
import com.wokite.net.onboarding.application.dto.OnboardingResponse;
import com.wokite.net.onboarding.application.dto.OnboardingRoleRequest;
import com.wokite.net.onboarding.application.external.AbonnementExternalService;
import com.wokite.net.onboarding.application.external.EntrepriseExternalService;
import com.wokite.net.onboarding.application.external.PlanAbonnementExternalService;
import com.wokite.net.onboarding.application.external.RoleExternalService;
import com.wokite.net.onboarding.application.external.UtilisateurExternalService;
import com.wokite.net.onboarding.application.service.OnboardingService;
import com.wokite.net.onboarding.domain.model.Onboarding;
import com.wokite.net.onboarding.domain.model.OnboardingStatus;
import com.wokite.net.onboarding.domain.model.OnboardingStepCode;
import com.wokite.net.onboarding.domain.repository.OnboardingRepository;
import com.wokite.net.shared.security.service.CommonService;
import com.wokite.net.shared.tenant.TenantContext;
import com.wokite.net.shared.web.error.BusinessException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OnboardingServiceTest {

    @Mock
    private OnboardingRepository onboardings;

    @Mock
    private CommonService commonService;

    @Mock
    private RoleExternalService roleExternalService;

    @Mock
    private EntrepriseExternalService entrepriseExternalService;

    @Mock
    private UtilisateurExternalService utilisateurExternalService;

    @Mock
    private PlanAbonnementExternalService planAbonnementExternalService;

    @Mock
    private AbonnementExternalService abonnementExternalService;

    @InjectMocks
    private OnboardingService service;

    private UUID utilisateurUuid;
    private UUID roleUuid;
    private UUID planUuid;
    private UUID entrepriseUuid;

    @BeforeEach
    void setUp() {
        utilisateurUuid = UUID.randomUUID();
        roleUuid = UUID.randomUUID();
        planUuid = UUID.randomUUID();
        entrepriseUuid = UUID.randomUUID();

        TenantContext.clear();
    }

    @AfterEach
    void tearDown() {
        TenantContext.clear();
    }

    @Test
    void doitCreerUnOnboardingLorsquIlNExistePas() {
        when(onboardings.findByUtilisateurUuid(utilisateurUuid))
                .thenReturn(Optional.empty());

        Onboarding onboarding = new Onboarding();
        onboarding.setUtilisateurUuid(utilisateurUuid);
        onboarding.setOnboardingStatus(OnboardingStatus.EN_COURS);
        onboarding.setCurrentStep(OnboardingStepCode.CHOIX_ROLE);

        when(onboardings.saveAndFlush(any(Onboarding.class)))
                .thenReturn(onboarding);

        OnboardingResponse response = service.creer(utilisateurUuid);

        assertNotNull(response);
        assertEquals(utilisateurUuid, response.utilisateurUuid());
        assertEquals(OnboardingStatus.EN_COURS, response.onboardingStatus());
        assertEquals(OnboardingStepCode.CHOIX_ROLE, response.currentStep());

        verify(onboardings).saveAndFlush(any(Onboarding.class));
    }

    @Test
    void neDoitPasCreerUnDeuxiemeOnboarding() {
        Onboarding onboarding = creerOnboarding();

        when(onboardings.findByUtilisateurUuid(utilisateurUuid))
                .thenReturn(Optional.of(onboarding));

        OnboardingResponse response = service.creer(utilisateurUuid);

        assertNotNull(response);
        assertEquals(utilisateurUuid, response.utilisateurUuid());

        verify(onboardings, never()).saveAndFlush(any(Onboarding.class));
    }

    @Test
    void doitPermettreDeModifierLeRoleApresRetourEnArriere() {
        when(commonService.getCurrentUserUuid())
                .thenReturn(utilisateurUuid);

        Onboarding onboarding = creerOnboarding();
        onboarding.setCurrentStep(OnboardingStepCode.CHOIX_PLAN);
        onboarding.setNomEntreprise("Cabinet Pedia");
        onboarding.setTelephoneEntreprise("770000000");
        onboarding.setPlanUuid(planUuid);

        RoleExternalService.RoleOnboardingInfo role =
                new RoleExternalService.RoleOnboardingInfo(
                        roleUuid,
                        "MEDECIN_INDEPENDANT",
                        "Médecin indépendant"
                );

        when(onboardings.findByUtilisateurUuid(utilisateurUuid))
                .thenReturn(Optional.of(onboarding));

        when(roleExternalService.rechercherRoleDisponible(roleUuid))
                .thenReturn(role);

        OnboardingResponse response = service.choisirRole(
                new OnboardingRoleRequest(roleUuid)
        );

        assertEquals(roleUuid, response.roleUuid());
        assertEquals("Cabinet Pedia", response.nomEntreprise());
        assertEquals("770000000", response.telephoneEntreprise());
        assertEquals(planUuid, response.planUuid());
        assertEquals(
                OnboardingStepCode.INFORMATIONS_ENTREPRISE,
                response.currentStep()
        );
        assertEquals(
                OnboardingStatus.EN_COURS,
                response.onboardingStatus()
        );
    }

    @Test
    void doitPermettreDeModifierLesInformationsEntrepriseApresRetourEnArriere() {
        when(commonService.getCurrentUserUuid())
                .thenReturn(utilisateurUuid);

        Onboarding onboarding = creerOnboarding();
        onboarding.setRoleUuid(roleUuid);
        onboarding.setCurrentStep(OnboardingStepCode.VALIDATION);
        onboarding.setPlanUuid(planUuid);

        RoleExternalService.RoleOnboardingInfo role =
                new RoleExternalService.RoleOnboardingInfo(
                        roleUuid,
                        "MEDECIN_INDEPENDANT",
                        "Médecin indépendant"
                );

        when(onboardings.findByUtilisateurUuid(utilisateurUuid))
                .thenReturn(Optional.of(onboarding));

        when(roleExternalService.rechercherRoleDisponible(roleUuid))
                .thenReturn(role);

        OnboardingEntrepriseRequest request = new OnboardingEntrepriseRequest(
                "Nouveau Cabinet",
                "771234567",
                "contact@cabinet.sn",
                "Dakar"
        );

        OnboardingResponse response =
                service.renseignerEntreprise(request);

        assertEquals("Nouveau Cabinet", response.nomEntreprise());
        assertEquals("771234567", response.telephoneEntreprise());
        assertEquals("contact@cabinet.sn", response.emailEntreprise());
        assertEquals("Dakar", response.adresseEntreprise());
        assertEquals(planUuid, response.planUuid());
        assertEquals(
                OnboardingStepCode.CHOIX_PLAN,
                response.currentStep()
        );
    }

    @Test
    void doitPermettreDeModifierLePlanApresRetourEnArriere() {
        when(commonService.getCurrentUserUuid())
                .thenReturn(utilisateurUuid);

        UUID nouveauPlanUuid = UUID.randomUUID();

        Onboarding onboarding = creerOnboarding();
        onboarding.setRoleUuid(roleUuid);
        onboarding.setNomEntreprise("Cabinet Pedia");
        onboarding.setTelephoneEntreprise("770000000");
        onboarding.setCurrentStep(OnboardingStepCode.VALIDATION);

        PlanAbonnementExternalService.PlanOnboardingInfo plan =
                new PlanAbonnementExternalService.PlanOnboardingInfo(
                        nouveauPlanUuid,
                        "ESSENTIEL",
                        "Essentiel",
                        new BigDecimal(10000),
                        1
                );

        when(onboardings.findByUtilisateurUuid(utilisateurUuid))
                .thenReturn(Optional.of(onboarding));

        when(planAbonnementExternalService.rechercherPlanDisponible(nouveauPlanUuid))
                .thenReturn(plan);

        OnboardingResponse response =
                service.choisirPlan(new OnboardingPlanRequest(nouveauPlanUuid));

        assertEquals(nouveauPlanUuid, response.planUuid());
        assertEquals(
                OnboardingStepCode.VALIDATION,
                response.currentStep()
        );
        assertEquals(OnboardingStatus.EN_COURS, response.onboardingStatus());
    }

    @Test
    void doitConserverLesDonneesExistantesLorsDuChangementDeRole() {
        when(commonService.getCurrentUserUuid())
                .thenReturn(utilisateurUuid);

        Onboarding onboarding = creerOnboarding();

        onboarding.setRoleUuid(UUID.randomUUID());
        onboarding.setNomEntreprise("Cabinet Pedia");
        onboarding.setTelephoneEntreprise("770000000");
        onboarding.setEmailEntreprise("contact@cabinet.sn");
        onboarding.setAdresseEntreprise("Dakar");
        onboarding.setPlanUuid(planUuid);
        onboarding.setCurrentStep(OnboardingStepCode.VALIDATION);

        RoleExternalService.RoleOnboardingInfo role =
                new RoleExternalService.RoleOnboardingInfo(
                        roleUuid,
                        "ADMIN_CABINET",
                        "Administrateur cabinet"
                );

        when(onboardings.findByUtilisateurUuid(utilisateurUuid))
                .thenReturn(Optional.of(onboarding));

        when(roleExternalService.rechercherRoleDisponible(roleUuid))
                .thenReturn(role);

        OnboardingResponse response =
                service.choisirRole(new OnboardingRoleRequest(roleUuid));

        assertEquals(roleUuid, response.roleUuid());
        assertEquals("Cabinet Pedia", response.nomEntreprise());
        assertEquals("770000000", response.telephoneEntreprise());
        assertEquals("contact@cabinet.sn", response.emailEntreprise());
        assertEquals("Dakar", response.adresseEntreprise());
        assertEquals(planUuid, response.planUuid());
    }

    @Test
    void doitRefuserLaModificationDUnOnboardingTermine() {
        when(commonService.getCurrentUserUuid())
                .thenReturn(utilisateurUuid);

        Onboarding onboarding = creerOnboarding();
        onboarding.setOnboardingStatus(OnboardingStatus.TERMINE);

        when(onboardings.findByUtilisateurUuid(utilisateurUuid))
                .thenReturn(Optional.of(onboarding));

        assertThrows(
                BusinessException.class,
                () -> service.choisirRole(
                        new OnboardingRoleRequest(roleUuid)
                )
        );

        verify(roleExternalService, never())
                .rechercherRoleDisponible(any(UUID.class));
    }

    @Test
    void doitRefuserLaModificationDUnOnboardingAbandonne() {
        when(commonService.getCurrentUserUuid())
                .thenReturn(utilisateurUuid);

        Onboarding onboarding = creerOnboarding();
        onboarding.setOnboardingStatus(OnboardingStatus.ABANDONNE);

        when(onboardings.findByUtilisateurUuid(utilisateurUuid))
                .thenReturn(Optional.of(onboarding));

        assertThrows(
                BusinessException.class,
                () -> service.choisirRole(
                        new OnboardingRoleRequest(roleUuid)
                )
        );

        verify(roleExternalService, never())
                .rechercherRoleDisponible(any(UUID.class));
    }

    @Test
    void doitRefuserLeChoixDUnRoleNonDisponible() {
        when(commonService.getCurrentUserUuid())
                .thenReturn(utilisateurUuid);

        Onboarding onboarding = creerOnboarding();

        when(onboardings.findByUtilisateurUuid(utilisateurUuid))
                .thenReturn(Optional.of(onboarding));

        when(roleExternalService.rechercherRoleDisponible(roleUuid))
                .thenReturn(null);

        assertThrows(
                BusinessException.class,
                () -> service.choisirRole(
                        new OnboardingRoleRequest(roleUuid)
                )
        );
    }

    @Test
    void doitRefuserUnRoleNonAutorise() {
        when(commonService.getCurrentUserUuid())
                .thenReturn(utilisateurUuid);

        Onboarding onboarding = creerOnboarding();

        RoleExternalService.RoleOnboardingInfo role =
                new RoleExternalService.RoleOnboardingInfo(
                        roleUuid,
                        "MEDECIN",
                        "Médecin"
                );

        when(onboardings.findByUtilisateurUuid(utilisateurUuid))
                .thenReturn(Optional.of(onboarding));

        when(roleExternalService.rechercherRoleDisponible(roleUuid))
                .thenReturn(role);

        assertThrows(
                BusinessException.class,
                () -> service.choisirRole(
                        new OnboardingRoleRequest(roleUuid)
                )
        );
    }

    @Test
    void doitRefuserLesInformationsEntrepriseSansRole() {
        when(commonService.getCurrentUserUuid())
                .thenReturn(utilisateurUuid);

        Onboarding onboarding = creerOnboarding();

        when(onboardings.findByUtilisateurUuid(utilisateurUuid))
                .thenReturn(Optional.of(onboarding));

        OnboardingEntrepriseRequest request = new OnboardingEntrepriseRequest(
                "Cabinet Pedia",
                "770000000",
                "contact@cabinet.sn",
                "Dakar"
        );

        assertThrows(
                BusinessException.class,
                () -> service.renseignerEntreprise(request)
        );

        verify(roleExternalService, never())
                .rechercherRoleDisponible(any(UUID.class));
    }

    @Test
    void doitRefuserLePlanSansInformationsEntrepriseCompletes() {
        when(commonService.getCurrentUserUuid())
                .thenReturn(utilisateurUuid);

        Onboarding onboarding = creerOnboarding();
        onboarding.setRoleUuid(roleUuid);
        onboarding.setNomEntreprise(null);
        onboarding.setTelephoneEntreprise("770000000");

        when(onboardings.findByUtilisateurUuid(utilisateurUuid))
                .thenReturn(Optional.of(onboarding));

        assertThrows(
                BusinessException.class,
                () -> service.choisirPlan(
                        new OnboardingPlanRequest(planUuid)
                )
        );

        verify(planAbonnementExternalService, never())
                .rechercherPlanDisponible(any(UUID.class));
    }

    @Test
    void doitFinaliserOnboardingEtCreerEntreprise() {
        when(commonService.getCurrentUserUuid())
                .thenReturn(utilisateurUuid);

        Onboarding onboarding = creerOnboarding();
        onboarding.setRoleUuid(roleUuid);
        onboarding.setNomEntreprise("Cabinet Pedia");
        onboarding.setTelephoneEntreprise("770000000");
        onboarding.setEmailEntreprise("contact@cabinet.sn");
        onboarding.setAdresseEntreprise("Dakar");
        onboarding.setPlanUuid(planUuid);
        onboarding.setCurrentStep(OnboardingStepCode.VALIDATION);

        RoleExternalService.RoleOnboardingInfo role =
                new RoleExternalService.RoleOnboardingInfo(
                        roleUuid,
                        "MEDECIN_INDEPENDANT",
                        "Médecin indépendant"
                );

        PlanAbonnementExternalService.PlanOnboardingInfo plan =
                new PlanAbonnementExternalService.PlanOnboardingInfo(
                        planUuid,
                        "ESSENTIEL",
                        "Essentiel",
                        new BigDecimal(10000),
                        1
                );

        EntrepriseExternalService.EntrepriseOnboardingInfo entreprise =
                new EntrepriseExternalService.EntrepriseOnboardingInfo(
                        entrepriseUuid,
                        "Cabinet Pedia",
                        null,
                        null
                );

        when(onboardings.findByUtilisateurUuid(utilisateurUuid))
                .thenReturn(Optional.of(onboarding));

        when(roleExternalService.rechercherRoleDisponible(roleUuid))
                .thenReturn(role);

        when(planAbonnementExternalService.rechercherPlanDisponible(planUuid))
                .thenReturn(plan);

        when(entrepriseExternalService.creer(
                eq("Cabinet Pedia"),
                eq("770000000"),
                eq("contact@cabinet.sn"),
                eq("Dakar"),
                eq("MEDECIN_INDEPENDANT")
        )).thenReturn(entreprise);

        OnboardingResponse response = service.finaliserOnboarding();

        assertEquals(entrepriseUuid, response.entrepriseUuid());
        assertEquals(OnboardingStatus.TERMINE, response.onboardingStatus());
        assertEquals(OnboardingStepCode.VALIDATION, response.currentStep());
        assertNotNull(response.completedAt());

        verify(entrepriseExternalService).creer(
                eq("Cabinet Pedia"),
                eq("770000000"),
                eq("contact@cabinet.sn"),
                eq("Dakar"),
                eq("MEDECIN_INDEPENDANT")
        );

        verify(utilisateurExternalService)
                .rattacherEntreprise(utilisateurUuid, entrepriseUuid);

        verify(utilisateurExternalService)
                .affecterRole(utilisateurUuid, roleUuid);

        verify(abonnementExternalService)
                .creerEssai(
                        eq(entrepriseUuid),
                        eq(planUuid),
                        any(LocalDate.class)
                );
    }

    @Test
    void neDoitPasRecreerEntrepriseSiElleExisteDeja() {
        when(commonService.getCurrentUserUuid())
                .thenReturn(utilisateurUuid);

        Onboarding onboarding = creerOnboarding();
        onboarding.setRoleUuid(roleUuid);
        onboarding.setNomEntreprise("Cabinet Pedia");
        onboarding.setTelephoneEntreprise("770000000");
        onboarding.setEmailEntreprise("contact@cabinet.sn");
        onboarding.setAdresseEntreprise("Dakar");
        onboarding.setPlanUuid(planUuid);
        onboarding.setEntrepriseUuid(entrepriseUuid);
        onboarding.setCurrentStep(OnboardingStepCode.VALIDATION);

        RoleExternalService.RoleOnboardingInfo role =
                new RoleExternalService.RoleOnboardingInfo(
                        roleUuid,
                        "MEDECIN_INDEPENDANT",
                        "Médecin indépendant"
                );

        PlanAbonnementExternalService.PlanOnboardingInfo plan =
                new PlanAbonnementExternalService.PlanOnboardingInfo(
                        planUuid,
                        "ESSENTIEL",
                        "Essentiel",
                        new BigDecimal(10000),
                        1
                );

        when(onboardings.findByUtilisateurUuid(utilisateurUuid))
                .thenReturn(Optional.of(onboarding));

        when(roleExternalService.rechercherRoleDisponible(roleUuid))
                .thenReturn(role);

        when(planAbonnementExternalService.rechercherPlanDisponible(planUuid))
                .thenReturn(plan);

        OnboardingResponse response = service.finaliserOnboarding();

        assertEquals(entrepriseUuid, response.entrepriseUuid());
        assertEquals(OnboardingStatus.TERMINE, response.onboardingStatus());

        verify(entrepriseExternalService, never())
                .creer(any(), any(), any(), any(), any());

        verify(utilisateurExternalService)
                .rattacherEntreprise(utilisateurUuid, entrepriseUuid);

        verify(utilisateurExternalService)
                .affecterRole(utilisateurUuid, roleUuid);

        verify(abonnementExternalService)
                .creerEssai(
                        eq(entrepriseUuid),
                        eq(planUuid),
                        any(LocalDate.class)
                );
    }

    @Test
    void doitRetournerLesDonneesPersistesDansLaReponse() {
        Onboarding onboarding = creerOnboarding();

        onboarding.setEntrepriseUuid(entrepriseUuid);
        onboarding.setRoleUuid(roleUuid);
        onboarding.setNomEntreprise("Cabinet Pedia");
        onboarding.setTelephoneEntreprise("770000000");
        onboarding.setEmailEntreprise("contact@cabinet.sn");
        onboarding.setAdresseEntreprise("Dakar");
        onboarding.setPlanUuid(planUuid);
        onboarding.setCurrentStep(OnboardingStepCode.VALIDATION);

        when(onboardings.findByUtilisateurUuid(utilisateurUuid))
                .thenReturn(Optional.of(onboarding));

        OnboardingResponse response =
                service.rechercherParUtilisateur(utilisateurUuid);

        assertEquals(utilisateurUuid, response.utilisateurUuid());
        assertEquals(entrepriseUuid, response.entrepriseUuid());
        assertEquals(roleUuid, response.roleUuid());
        assertEquals("Cabinet Pedia", response.nomEntreprise());
        assertEquals("770000000", response.telephoneEntreprise());
        assertEquals("contact@cabinet.sn", response.emailEntreprise());
        assertEquals("Dakar", response.adresseEntreprise());
        assertEquals(planUuid, response.planUuid());
        assertEquals(OnboardingStepCode.VALIDATION, response.currentStep());
    }

    private Onboarding creerOnboarding() {
        Onboarding onboarding = new Onboarding();

        onboarding.setUtilisateurUuid(utilisateurUuid);
        onboarding.setOnboardingStatus(OnboardingStatus.EN_COURS);
        onboarding.setCurrentStep(OnboardingStepCode.CHOIX_ROLE);
        onboarding.setStartedAt(Instant.now());
        onboarding.setLastActivityAt(Instant.now());

        return onboarding;
    }
}