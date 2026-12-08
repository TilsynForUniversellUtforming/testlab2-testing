ALTER TABLE styringsdata_loeysing
    ADD COLUMN varsel_sendt_dato DATE,
    ADD COLUMN status VARCHAR(255),
    ADD COLUMN foerebels_rapport_sendt_dato DATE,
    ADD COLUMN svar_foerebels_rapport_dato DATE,
    ADD COLUMN endelig_rapport_dato DATE,
    ADD COLUMN kontroll_avslutta_dato DATE,
    ADD COLUMN rapport_publisert_dato DATE;

ALTER TABLE styringsdata_kontroll
    ADD COLUMN reaksjon VARCHAR(255),
    ADD COLUMN paalegg_reaksjon VARCHAR(255),
    ADD COLUMN paalegg_klage_reaksjon VARCHAR(255),
    ADD COLUMN bot_reaksjon VARCHAR(255),
    ADD COLUMN bot_klage_reaksjon VARCHAR(255),
    ADD COLUMN paalegg_id INTEGER,
    ADD COLUMN paalegg_klage_id INTEGER,
    ADD COLUMN bot_id INTEGER,
    ADD COLUMN bot_klage_id INTEGER;
