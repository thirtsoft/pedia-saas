CREATE TABLE medicament (
                            id BIGSERIAL PRIMARY KEY,
                            uuid UUID NOT NULL UNIQUE,
                            entreprise_uuid UUID NOT NULL,
                            nom VARCHAR(200) NOT NULL,
                            forme_galenique VARCHAR(100) NOT NULL,
                            record_status VARCHAR(20) NOT NULL,
                            created_at TIMESTAMP NOT NULL,
                            updated_at TIMESTAMP NOT NULL,
                            created_by UUID,
                            version BIGINT NOT NULL DEFAULT 0
);

CREATE INDEX idx_medicament_entreprise ON medicament (entreprise_uuid);

CREATE INDEX idx_medicament_entreprise_nom ON medicament (entreprise_uuid, nom);


CREATE TABLE prescription (
                              id BIGSERIAL PRIMARY KEY,
                              uuid UUID NOT NULL UNIQUE,
                              entreprise_uuid UUID NOT NULL,
                              patient_uuid UUID NOT NULL,
                              consultation_uuid UUID NOT NULL,
                              date_prescription TIMESTAMP NOT NULL,
                              record_status VARCHAR(20) NOT NULL,
                              created_at TIMESTAMP NOT NULL,
                              updated_at TIMESTAMP NOT NULL,
                              created_by UUID,
                              version BIGINT NOT NULL DEFAULT 0
);

CREATE INDEX idx_prescription_entreprise ON prescription (entreprise_uuid);

CREATE INDEX idx_prescription_patient ON prescription (entreprise_uuid, patient_uuid);

CREATE INDEX idx_prescription_consultation ON prescription (entreprise_uuid, consultation_uuid);

CREATE INDEX idx_prescription_date ON prescription (entreprise_uuid, date_prescription);


CREATE TABLE ligne_prescription (
                                    id BIGSERIAL PRIMARY KEY,
                                    uuid UUID NOT NULL UNIQUE,
                                    entreprise_uuid UUID NOT NULL,
                                    prescription_id BIGINT NOT NULL,
                                    medicament_uuid UUID NOT NULL,
                                    posologie VARCHAR(250) NOT NULL,
                                    voie_administration VARCHAR(100),
                                    frequence VARCHAR(100),
                                    duree VARCHAR(100),
                                    quantite VARCHAR(100),
                                    instructions VARCHAR(500),
                                    record_status VARCHAR(20) NOT NULL,
                                    created_at TIMESTAMP NOT NULL,
                                    updated_at TIMESTAMP NOT NULL,
                                    created_by UUID,
                                    version BIGINT NOT NULL DEFAULT 0,

                                    CONSTRAINT fk_ligne_prescription_prescription
                                        FOREIGN KEY (prescription_id)
                                            REFERENCES prescription (id)
                                            ON DELETE CASCADE
);

CREATE INDEX idx_ligne_prescription_entreprise
    ON ligne_prescription (entreprise_uuid);

CREATE INDEX idx_ligne_prescription_prescription
    ON ligne_prescription (entreprise_uuid, prescription_id);

CREATE INDEX idx_ligne_prescription_medicament
    ON ligne_prescription (entreprise_uuid, medicament_uuid);