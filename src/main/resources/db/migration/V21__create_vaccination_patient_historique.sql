CREATE TABLE pediasaas.vaccination_patient_historique (
                                                          id BIGSERIAL PRIMARY KEY,
                                                          uuid UUID NOT NULL UNIQUE,

                                                          entreprise_uuid UUID NOT NULL,

                                                          vaccination_patient_uuid UUID NOT NULL,

                                                          ancien_etat_uuid UUID,

                                                          nouvel_etat_uuid UUID NOT NULL,

                                                          date_prevue DATE,

                                                          date_administration DATE,

                                                          remarque TEXT,

                                                          date_changement TIMESTAMP NOT NULL,

                                                          utilisateur_uuid UUID,

                                                          record_status VARCHAR(20) NOT NULL,

                                                          created_at TIMESTAMP NOT NULL,

                                                          updated_at TIMESTAMP NOT NULL,

                                                          created_by UUID,

                                                          version BIGINT NOT NULL DEFAULT 0
);

CREATE INDEX idx_vaccination_patient_historique_entreprise_uuid
    ON pediasaas.vaccination_patient_historique (entreprise_uuid);

CREATE INDEX idx_vaccination_patient_historique_vaccination_patient_uuid
    ON pediasaas.vaccination_patient_historique (
                                                 entreprise_uuid,
                                                 vaccination_patient_uuid
        );

CREATE INDEX idx_vaccination_patient_historique_date_changement
    ON pediasaas.vaccination_patient_historique (
                                                 entreprise_uuid,
                                                 vaccination_patient_uuid,
                                                 date_changement
        );