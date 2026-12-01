CREATE TABLE mesure_croissance
(
    id                   BIGSERIAL   NOT NULL,
    uuid                 UUID        NOT NULL,
    entreprise_uuid      UUID        NOT NULL,

    created_at           TIMESTAMP   NOT NULL,
    updated_at           TIMESTAMP   NOT NULL,
    created_by           UUID,

    record_status        VARCHAR(20) NOT NULL,
    version              BIGINT      NOT NULL,

    patient_uuid         UUID        NOT NULL,
    date_mesure          TIMESTAMP   NOT NULL,

    poids_kg             NUMERIC(5, 2),
    taille_cm            NUMERIC(5, 1),
    perimetre_cranien_cm NUMERIC(4, 1),

    CONSTRAINT pk_mesure_croissance PRIMARY KEY (id),
    CONSTRAINT uk_mesure_croissance_uuid UNIQUE (uuid),

    CONSTRAINT fk_mesure_croissance_entreprise
        FOREIGN KEY (entreprise_uuid)
            REFERENCES entreprise (uuid)
);

CREATE INDEX idx_mesure_croissance_entreprise ON mesure_croissance (entreprise_uuid);

CREATE INDEX idx_mesure_croissance_patient ON mesure_croissance (entreprise_uuid, patient_uuid);

CREATE INDEX idx_mesure_croissance_patient_date
    ON mesure_croissance (entreprise_uuid, patient_uuid, date_mesure);