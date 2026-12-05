CREATE TABLE pediasaas.vaccin_referentiel
(
    id                     BIGSERIAL PRIMARY KEY,
    uuid                   UUID         NOT NULL UNIQUE,

    code                   VARCHAR(50)  NOT NULL,
    libelle                VARCHAR(150) NOT NULL,
    numero_dose            INTEGER,

    categorie              VARCHAR(30)  NOT NULL,

    age_recommande         INTEGER      NOT NULL,
    unite_age              VARCHAR(20)  NOT NULL,

    ordre                  INTEGER      NOT NULL,

    version_calendrier     VARCHAR(20)  NOT NULL,
    date_debut_application DATE         NOT NULL,
    date_fin_application   DATE,

    genere_automatiquement BOOLEAN      NOT NULL DEFAULT TRUE,

    record_status           VARCHAR(20)  NOT NULL,
    created_at              TIMESTAMP    NOT NULL,
    updated_at              TIMESTAMP    NOT NULL,
    created_by              UUID,
    version                 BIGINT       NOT NULL DEFAULT 0,

    CONSTRAINT uk_vaccin_referentiel_version_code
        UNIQUE (version_calendrier, code)
);

CREATE INDEX idx_vaccin_referentiel_categorie
    ON pediasaas.vaccin_referentiel (categorie);

CREATE INDEX idx_vaccin_referentiel_version_calendrier
    ON pediasaas.vaccin_referentiel (version_calendrier);

CREATE INDEX idx_vaccin_referentiel_application
    ON pediasaas.vaccin_referentiel (
                                     date_debut_application,
                                     date_fin_application
        );

CREATE INDEX idx_vaccin_referentiel_ordre
    ON pediasaas.vaccin_referentiel (ordre);


CREATE TABLE pediasaas.vaccination_patient
(
    id                      BIGSERIAL PRIMARY KEY,
    uuid                    UUID         NOT NULL UNIQUE,

    entreprise_uuid         UUID         NOT NULL,

    patient_uuid            UUID         NOT NULL,
    vaccin_referentiel_uuid UUID,

    nom_vaccin              VARCHAR(150) NOT NULL,
    numero_dose             INTEGER,

    date_prevue             DATE         NOT NULL,
    date_administration     DATE,

    etat_uuid               UUID         NOT NULL,

    numero_lot              VARCHAR(100),
    site_injection          VARCHAR(100),
    remarque                TEXT,

    record_status           VARCHAR(20)  NOT NULL,
    created_at              TIMESTAMP    NOT NULL,
    updated_at              TIMESTAMP    NOT NULL,
    created_by              UUID,
    version                 BIGINT       NOT NULL DEFAULT 0
);

CREATE INDEX idx_vaccination_patient_entreprise
    ON pediasaas.vaccination_patient (entreprise_uuid);

CREATE INDEX idx_vaccination_patient_patient
    ON pediasaas.vaccination_patient (
                                      entreprise_uuid,
                                      patient_uuid
        );

CREATE INDEX idx_vaccination_patient_vaccin_referentiel
    ON pediasaas.vaccination_patient (
                                      vaccin_referentiel_uuid
        );

CREATE INDEX idx_vaccination_patient_etat
    ON pediasaas.vaccination_patient (
                                      entreprise_uuid,
                                      etat_uuid
        );

CREATE INDEX idx_vaccination_patient_date_prevue
    ON pediasaas.vaccination_patient (
                                      entreprise_uuid,
                                      date_prevue
        );


INSERT INTO pediasaas.vaccin_referentiel (
    uuid,
    code,
    libelle,
    numero_dose,
    categorie,
    age_recommande,
    unite_age,
    ordre,
    version_calendrier,
    date_debut_application,
    date_fin_application,
    genere_automatiquement,
    record_status,
    created_at,
    updated_at,
    created_by,
    version
)
VALUES
    (
        '10000000-0000-4000-8000-000000000001',
        'BCG_0',
        'BCG',
        0,
        'PEV',
        0,
        'JOURS',
        1,
        '2025',
        '2025-07-01',
        NULL,
        TRUE,
        'ACTIVE',
        CURRENT_TIMESTAMP,
        CURRENT_TIMESTAMP,
        NULL,
        0
    ),
    (
        '10000000-0000-4000-8000-000000000002',
        'VPO_0',
        'Vaccin polio oral - dose naissance',
        0,
        'PEV',
        0,
        'JOURS',
        2,
        '2025',
        '2025-07-01',
        NULL,
        TRUE,
        'ACTIVE',
        CURRENT_TIMESTAMP,
        CURRENT_TIMESTAMP,
        NULL,
        0
    ),
    (
        '10000000-0000-4000-8000-000000000003',
        'HEPB_0',
        'Hépatite B - dose naissance',
        0,
        'PEV',
        0,
        'JOURS',
        3,
        '2025',
        '2025-07-01',
        NULL,
        TRUE,
        'ACTIVE',
        CURRENT_TIMESTAMP,
        CURRENT_TIMESTAMP,
        NULL,
        0
    ),
    (
        '10000000-0000-4000-8000-000000000004',
        'HEXA_1',
        'Vaccin hexavalent - dose 1',
        1,
        'PEV',
        6,
        'SEMAINES',
        4,
        '2025',
        '2025-07-01',
        NULL,
        TRUE,
        'ACTIVE',
        CURRENT_TIMESTAMP,
        CURRENT_TIMESTAMP,
        NULL,
        0
    ),
    (
        '10000000-0000-4000-8000-000000000005',
        'PNEUMO_1',
        'Vaccin pneumococcique - dose 1',
        1,
        'PEV',
        6,
        'SEMAINES',
        5,
        '2025',
        '2025-07-01',
        NULL,
        TRUE,
        'ACTIVE',
        CURRENT_TIMESTAMP,
        CURRENT_TIMESTAMP,
        NULL,
        0
    ),
    (
        '10000000-0000-4000-8000-000000000006',
        'ROTA_1',
        'Vaccin rotavirus - dose 1',
        1,
        'PEV',
        6,
        'SEMAINES',
        6,
        '2025',
        '2025-07-01',
        NULL,
        TRUE,
        'ACTIVE',
        CURRENT_TIMESTAMP,
        CURRENT_TIMESTAMP,
        NULL,
        0
    ),
    (
        '10000000-0000-4000-8000-000000000007',
        'HEXA_2',
        'Vaccin hexavalent - dose 2',
        2,
        'PEV',
        10,
        'SEMAINES',
        7,
        '2025',
        '2025-07-01',
        NULL,
        TRUE,
        'ACTIVE',
        CURRENT_TIMESTAMP,
        CURRENT_TIMESTAMP,
        NULL,
        0
    ),
    (
        '10000000-0000-4000-8000-000000000008',
        'PNEUMO_2',
        'Vaccin pneumococcique - dose 2',
        2,
        'PEV',
        10,
        'SEMAINES',
        8,
        '2025',
        '2025-07-01',
        NULL,
        TRUE,
        'ACTIVE',
        CURRENT_TIMESTAMP,
        CURRENT_TIMESTAMP,
        NULL,
        0
    ),
    (
        '10000000-0000-4000-8000-000000000009',
        'HEXA_3',
        'Vaccin hexavalent - dose 3',
        3,
        'PEV',
        14,
        'SEMAINES',
        9,
        '2025',
        '2025-07-01',
        NULL,
        TRUE,
        'ACTIVE',
        CURRENT_TIMESTAMP,
        CURRENT_TIMESTAMP,
        NULL,
        0
    ),
    (
        '10000000-0000-4000-8000-000000000010',
        'RR_1',
        'Rougeole-Rubéole - dose 1',
        1,
        'PEV',
        9,
        'MOIS',
        10,
        '2025',
        '2025-07-01',
        NULL,
        TRUE,
        'ACTIVE',
        CURRENT_TIMESTAMP,
        CURRENT_TIMESTAMP,
        NULL,
        0
    );