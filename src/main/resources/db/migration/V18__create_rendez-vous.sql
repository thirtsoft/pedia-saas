CREATE TABLE etat (
                      id BIGSERIAL PRIMARY KEY,
                      uuid UUID NOT NULL UNIQUE,
                      code VARCHAR(50) NOT NULL UNIQUE,
                      libelle VARCHAR(120) NOT NULL UNIQUE,
                      record_status VARCHAR(20) NOT NULL,
                      created_at TIMESTAMP NOT NULL,
                      updated_at TIMESTAMP NOT NULL,
                      created_by UUID,
                      version BIGINT NOT NULL DEFAULT 0
);



CREATE TABLE rendez_vous (
                             id BIGSERIAL PRIMARY KEY,
                             uuid UUID NOT NULL UNIQUE,
                             entreprise_uuid UUID NOT NULL,
                             patient_uuid UUID NOT NULL,
                             medecin_uuid UUID NOT NULL,
                             date_heure_debut TIMESTAMP NOT NULL,
                             duree_minutes INTEGER NOT NULL,
                             type_rendez_vous VARCHAR(50) NOT NULL,
                             motif VARCHAR(500) NOT NULL,
                             note VARCHAR(1000),
                             etat_uuid UUID NOT NULL,
                             record_status VARCHAR(20) NOT NULL,
                             created_at TIMESTAMP NOT NULL,
                             updated_at TIMESTAMP NOT NULL,
                             created_by UUID,
                             version BIGINT NOT NULL DEFAULT 0,

                             CONSTRAINT uk_rendez_vous_entreprise_medecin_date
                                 UNIQUE (
                                         entreprise_uuid,
                                         medecin_uuid,
                                         date_heure_debut
                                     ),

                             CONSTRAINT uk_rendez_vous_entreprise_patient_date
                                 UNIQUE (
                                         entreprise_uuid,
                                         patient_uuid,
                                         date_heure_debut
                                     )
);

CREATE INDEX idx_rendez_vous_entreprise
    ON rendez_vous (entreprise_uuid);

CREATE INDEX idx_rendez_vous_patient
    ON rendez_vous (entreprise_uuid, patient_uuid);

CREATE INDEX idx_rendez_vous_medecin
    ON rendez_vous (entreprise_uuid, medecin_uuid);

CREATE INDEX idx_rendez_vous_date
    ON rendez_vous (entreprise_uuid, date_heure_debut);

CREATE INDEX idx_rendez_vous_etat
    ON rendez_vous (etat_uuid);

INSERT INTO etat (
    uuid,
    code,
    libelle,
    record_status,
    created_at,
    updated_at,
    version
)
VALUES
    (
        'b1111111-1111-4111-8111-111111111111',
        'PROGRAMME',
        'Programmé',
        'ACTIVE',
        CURRENT_TIMESTAMP,
        CURRENT_TIMESTAMP,
        0
    ),
    (
        'b2222222-2222-4222-8222-222222222222',
        'CONFIRME',
        'Confirmé',
        'ACTIVE',
        CURRENT_TIMESTAMP,
        CURRENT_TIMESTAMP,
        0
    ),
    (
        'b3333333-3333-4333-8333-333333333333',
        'EN_ATTENTE',
        'En attente',
        'ACTIVE',
        CURRENT_TIMESTAMP,
        CURRENT_TIMESTAMP,
        0
    ),
    (
        'b4444444-4444-4444-8444-444444444444',
        'EN_COURS',
        'En cours',
        'ACTIVE',
        CURRENT_TIMESTAMP,
        CURRENT_TIMESTAMP,
        0
    ),
    (
        'b5555555-5555-4555-8555-555555555555',
        'TERMINE',
        'Terminé',
        'ACTIVE',
        CURRENT_TIMESTAMP,
        CURRENT_TIMESTAMP,
        0
    ),
    (
        'b6666666-6666-4666-8666-666666666666',
        'REPORTE',
        'Reporté',
        'ACTIVE',
        CURRENT_TIMESTAMP,
        CURRENT_TIMESTAMP,
        0
    ),
    (
        'b7777777-7777-4777-8777-777777777777',
        'ANNULE',
        'Annulé',
        'ACTIVE',
        CURRENT_TIMESTAMP,
        CURRENT_TIMESTAMP,
        0
    ),
    (
        'b8888888-8888-4888-8888-888888888888',
        'ABSENT',
        'Absent',
        'ACTIVE',
        CURRENT_TIMESTAMP,
        CURRENT_TIMESTAMP,
        0
    ),
    (
        'b9999999-9999-4999-8999-999999999999',
        'REFUSE',
        'Refusé',
        'ACTIVE',
        CURRENT_TIMESTAMP,
        CURRENT_TIMESTAMP,
        0
    ),
    (
        'baaaaaa1-aaaa-4aaa-8aaa-aaaaaaaaaaa1',
        'NON_HONORE',
        'Non honoré',
        'ACTIVE',
        CURRENT_TIMESTAMP,
        CURRENT_TIMESTAMP,
        0
    );