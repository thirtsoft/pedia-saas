-- ============================================================
-- V12 - Évolution du patient pour le suivi pédiatrique
-- ============================================================

-- ------------------------------------------------------------
-- 1. Informations pédiatriques du patient
-- ------------------------------------------------------------

ALTER TABLE patient ADD COLUMN poids_naissance_kg NUMERIC(4, 2);
ALTER TABLE patient ADD COLUMN groupe_sanguin VARCHAR(15);
ALTER TABLE patient ADD COLUMN statut_suivi VARCHAR(30) NOT NULL DEFAULT 'ACTIF';
ALTER TABLE patient ADD COLUMN date_changement_statut DATE;
ALTER TABLE patient ADD COLUMN motif_statut VARCHAR(250);

-- ------------------------------------------------------------
-- 2. Allergies du patient
--    Correspond à :
--    @ElementCollection
--    @CollectionTable(name = "patient_allergie")
-- ------------------------------------------------------------

CREATE TABLE patient_allergie (
                                  patient_id BIGINT NOT NULL,
                                  allergie VARCHAR(150) NOT NULL,

                                  CONSTRAINT fk_patient_allergie_patient
                                      FOREIGN KEY (patient_id)
                                          REFERENCES patient (id)
                                          ON DELETE CASCADE
);

CREATE INDEX idx_patient_allergie_patient ON patient_allergie (patient_id);

-- ------------------------------------------------------------
-- 3. Antécédents néonataux du patient
--    Correspond à :
--    @ElementCollection
--    @CollectionTable(name = "patient_antecedent_neonatal")
-- ------------------------------------------------------------

CREATE TABLE patient_antecedent_neonatal (
                                             patient_id BIGINT NOT NULL,
                                             antecedent VARCHAR(150) NOT NULL,

                                             CONSTRAINT fk_patient_antecedent_neonatal_patient
                                                 FOREIGN KEY (patient_id)
                                                     REFERENCES patient (id)
                                                     ON DELETE CASCADE
);

CREATE INDEX idx_patient_antecedent_neonatal_patient ON patient_antecedent_neonatal (patient_id);