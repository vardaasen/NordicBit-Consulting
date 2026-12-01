-- Speil av Flyway-skjemaet (src/main/resources/db/migration/V1__init_schema.sql)
-- Kan kjøres direkte mot en ren PostgreSQL 17-database.

CREATE TABLE omrader (
    omrade_id    BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    navn         VARCHAR(60)  NOT NULL UNIQUE,
    beskrivelse  VARCHAR(255) NOT NULL
);

CREATE TABLE kategorier (
    kategori_id  BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    navn         VARCHAR(80)  NOT NULL UNIQUE
);

CREATE TABLE brukere (
    bruker_id     BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    navn          VARCHAR(120) NOT NULL,
    epost         VARCHAR(160) NOT NULL UNIQUE,
    passord_hash  VARCHAR(100) NOT NULL,
    rolle         VARCHAR(30)  NOT NULL CHECK (rolle IN (
        'FELTTEKNIKER',
        'FELTINGENIOR',
        'GEOLOG',
        'KVALITETSINGENIOR',
        'DRIFTSKOORDINATOR',
        'LEDELSE'
    )),
    aktiv         BOOLEAN      NOT NULL DEFAULT TRUE,
    opprettet_tid TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

CREATE TABLE avvik (
    avvik_id          BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    omrade_id         BIGINT       NOT NULL REFERENCES omrader(omrade_id) ON DELETE RESTRICT,
    kategori_id       BIGINT       NOT NULL REFERENCES kategorier(kategori_id) ON DELETE RESTRICT,
    innmelder_id      BIGINT       NOT NULL REFERENCES brukere(bruker_id) ON DELETE RESTRICT,
    ansvarlig_id      BIGINT       NULL     REFERENCES brukere(bruker_id) ON DELETE RESTRICT,
    tittel            VARCHAR(140) NOT NULL CHECK (char_length(trim(tittel)) >= 3),
    sted              VARCHAR(140) NOT NULL CHECK (char_length(trim(sted)) >= 2),
    beskrivelse       TEXT         NOT NULL CHECK (char_length(trim(beskrivelse)) >= 5),
    alvorlighetsgrad  VARCHAR(20)  NOT NULL CHECK (alvorlighetsgrad IN ('Lav', 'Middels', 'Høy', 'Kritisk')),
    status            VARCHAR(30)  NOT NULL DEFAULT 'Registrert' CHECK (status IN (
        'Registrert',
        'Tildelt',
        'Under vurdering',
        'Under utbedring',
        'Til kontroll',
        'Lukket'
    )),
    arkivert          BOOLEAN      NOT NULL DEFAULT FALSE,
    vedlegg_ref       VARCHAR(255) NULL,
    opprettet_tid     TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    oppdatert_tid     TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    lukket_tid        TIMESTAMPTZ  NULL
);

CREATE TABLE faglige_vurderinger (
    vurdering_id    BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    avvik_id        BIGINT      NOT NULL REFERENCES avvik(avvik_id) ON DELETE RESTRICT,
    forfatter_id    BIGINT      NOT NULL REFERENCES brukere(bruker_id) ON DELETE RESTRICT,
    vurderingstype  VARCHAR(40) NOT NULL CHECK (vurderingstype IN (
        'Teknisk tiltak',
        'Geologisk risiko',
        'Kvalitetskontroll',
        'Utført arbeid',
        'Koordinering'
    )),
    innhold         TEXT        NOT NULL CHECK (char_length(trim(innhold)) >= 3),
    opprettet_tid   TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE avvik_historikk (
    historikk_id   BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    avvik_id       BIGINT       NOT NULL REFERENCES avvik(avvik_id) ON DELETE RESTRICT,
    endret_av_id   BIGINT       NOT NULL REFERENCES brukere(bruker_id) ON DELETE RESTRICT,
    felt           VARCHAR(40)  NOT NULL CHECK (felt IN (
        'opprettet',
        'status',
        'alvorlighetsgrad',
        'ansvarlig',
        'arkivert'
    )),
    gammel_verdi   VARCHAR(160) NULL,
    ny_verdi       VARCHAR(160) NOT NULL,
    kommentar      VARCHAR(255) NULL,
    endret_tid     TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_avvik_omrade_status ON avvik (omrade_id, status, arkivert);
CREATE INDEX idx_avvik_opprettet     ON avvik (opprettet_tid DESC);
CREATE INDEX idx_vurderinger_avvik   ON faglige_vurderinger (avvik_id, opprettet_tid ASC);
CREATE INDEX idx_historikk_avvik     ON avvik_historikk (avvik_id, endret_tid ASC);

-- Uforanderlighet på avvik_historikk (speiler V3__historikk_immutability_trigger.sql)
CREATE OR REPLACE FUNCTION blokker_endring_i_avvik_historikk()
RETURNS TRIGGER AS $$
BEGIN
    RAISE EXCEPTION 'avvik_historikk er uforanderlig og kan ikke oppdateres eller slettes';
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER trg_avvik_historikk_uforanderlig
    BEFORE UPDATE OR DELETE ON avvik_historikk
    FOR EACH ROW
    EXECUTE FUNCTION blokker_endring_i_avvik_historikk();
