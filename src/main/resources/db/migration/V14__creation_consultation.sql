-- V13 - Création des consultations médicales

CREATE TABLE consultation
(
    id                   BIGINT       NOT NULL,
    uuid                 UUID         NOT NULL,
    entreprise_uuid      UUID         NOT NULL,

    patient_uuid         UUID         NOT NULL,
    medecin_uuid         UUID         NOT NULL,
    rendez_vous_uuid     UUID,

    date_consultation    TIMESTAMP    NOT NULL,
    type_consultation    VARCHAR(30)  NOT NULL,
    statut_consultation               VARCHAR(20)  NOT NULL,

    motif                VARCHAR(250) NOT NULL,

    anamnese             TEXT,
    examen_clinique      TEXT,
    diagnostic           TEXT,
    conduite_a_tenir     TEXT,

    poids_kg             NUMERIC(5, 2),
    taille_cm            NUMERIC(5, 1),
    perimetre_cranien_cm NUMERIC(4, 1),
    temperature_celsius  NUMERIC(4, 1),

    created_at           TIMESTAMP    NOT NULL,
    updated_at           TIMESTAMP    NOT NULL,
    created_by           UUID,
    record_status        VARCHAR(20)  NOT NULL,
    version              BIGINT       NOT NULL,

    CONSTRAINT pk_consultation PRIMARY KEY (id),

    CONSTRAINT uk_consultation_uuid UNIQUE (uuid),

    CONSTRAINT ck_consultation_type
        CHECK (
            type_consultation IN (
                                  'PREMIERE_CONSULTATION',
                                  'SUIVI',
                                  'URGENCE',
                                  'PREVENTIVE',
                                  'TELECONSULTATION',
                                  'AUTRE'
                )
            ),

    CONSTRAINT ck_consultation_statut_consultation
        CHECK (
            statut_consultation IN (
                       'EN_COURS',
                       'TERMINEE',
                       'ANNULEE'
                )
            ),

    CONSTRAINT ck_consultation_record_status
        CHECK (
            record_status IN (
                              'ACTIVE',
                              'INACTIVE',
                              'ARCHIVED',
                              'DELETED'
                )
            ),

    CONSTRAINT ck_consultation_poids
        CHECK (
            poids_kg IS NULL OR poids_kg > 0
            ),

    CONSTRAINT ck_consultation_taille
        CHECK (
            taille_cm IS NULL OR taille_cm > 0
            ),

    CONSTRAINT ck_consultation_perimetre_cranien
        CHECK (
            perimetre_cranien_cm IS NULL
                OR perimetre_cranien_cm > 0
            ),

    CONSTRAINT ck_consultation_temperature
        CHECK (
            temperature_celsius IS NULL
                OR (
                temperature_celsius >= 20
                    AND temperature_celsius <= 45
                )
            ),

    CONSTRAINT fk_consultation_patient
        FOREIGN KEY (patient_uuid)
            REFERENCES patient (uuid)
);

CREATE INDEX idx_consultation_entreprise
    ON consultation (entreprise_uuid);

CREATE INDEX idx_consultation_patient
    ON consultation (entreprise_uuid, patient_uuid);

CREATE INDEX idx_consultation_date
    ON consultation (entreprise_uuid, date_consultation);

CREATE INDEX idx_consultation_medecin
    ON consultation (entreprise_uuid, medecin_uuid);

CREATE INDEX idx_consultation_patient_date
    ON consultation (entreprise_uuid, patient_uuid, date_consultation);

CREATE INDEX idx_consultation_medecin_date
    ON consultation (entreprise_uuid, medecin_uuid, date_consultation);

CREATE INDEX idx_consultation_rendez_vous
    ON consultation (entreprise_uuid, rendez_vous_uuid);