-- RailTrack v2 (Bane NOR) — Samlet, normalisert relasjonsskjema i 3NF (PostgreSQL 17)
-- 9 tabeller: omrader, kategorier, brukere, komponenter (END-02), inspeksjonsoppdrag (END-03),
-- avvik, faglige_vurderinger, avvik_vedlegg (END-01), avvik_historikk (uforanderlig trigger).
-- Sporbarhet til v1-prototypens V1..V7 er bevart i git tag prototype-v1.2 (ADR-008).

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

-- END-02: Hele jernbanesystemet er beskrevet; lokasjon, område, fagkategori og kartkoordinater er faste egenskaper på komponenten
CREATE TABLE komponenter (
    komponent_id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    kode         VARCHAR(32)       NOT NULL UNIQUE,
    navn         VARCHAR(120)      NOT NULL,
    omrade_id    BIGINT            NOT NULL REFERENCES omrader(omrade_id) ON DELETE RESTRICT,
    kategori_id  BIGINT            NOT NULL REFERENCES kategorier(kategori_id) ON DELETE RESTRICT,
    sted         VARCHAR(140)      NOT NULL,
    breddegrad   DOUBLE PRECISION  NOT NULL,
    lengdegrad   DOUBLE PRECISION  NOT NULL,
    km_posisjon  NUMERIC(6, 2)     NOT NULL DEFAULT 0,
    beskrivelse  TEXT              NOT NULL DEFAULT '',
    aktiv        BOOLEAN           NOT NULL DEFAULT TRUE
);

-- END-03: Felttekniker sendes aldri ut på et ubeskrevet inspeksjonsoppdrag
CREATE TABLE inspeksjonsoppdrag (
    oppdrag_id      BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    komponent_id    BIGINT       NOT NULL REFERENCES komponenter(komponent_id) ON DELETE RESTRICT,
    tildelt_til_id  BIGINT       NOT NULL REFERENCES brukere(bruker_id) ON DELETE RESTRICT,
    opprettet_av_id BIGINT       NOT NULL REFERENCES brukere(bruker_id) ON DELETE RESTRICT,
    tittel          VARCHAR(140) NOT NULL CHECK (char_length(trim(tittel)) >= 3),
    beskrivelse     TEXT         NOT NULL CHECK (char_length(trim(beskrivelse)) >= 5),
    status          VARCHAR(24)  NOT NULL DEFAULT 'Planlagt' CHECK (status IN ('Planlagt', 'Pågår', 'Fullført')),
    planlagt_dato   DATE         NOT NULL DEFAULT CURRENT_DATE,
    opprettet_tid   TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

CREATE TABLE avvik (
    avvik_id              BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    omrade_id             BIGINT       NOT NULL REFERENCES omrader(omrade_id) ON DELETE RESTRICT,
    kategori_id           BIGINT       NOT NULL REFERENCES kategorier(kategori_id) ON DELETE RESTRICT,
    komponent_id          BIGINT       NULL     REFERENCES komponenter(komponent_id) ON DELETE RESTRICT,
    inspeksjonsoppdrag_id BIGINT       NULL     REFERENCES inspeksjonsoppdrag(oppdrag_id) ON DELETE RESTRICT,
    innmelder_id          BIGINT       NOT NULL REFERENCES brukere(bruker_id) ON DELETE RESTRICT,
    ansvarlig_id          BIGINT       NULL     REFERENCES brukere(bruker_id) ON DELETE RESTRICT,
    tittel                VARCHAR(140) NOT NULL CHECK (char_length(trim(tittel)) >= 3),
    sted                  VARCHAR(140) NOT NULL CHECK (char_length(trim(sted)) >= 2),
    beskrivelse           TEXT         NOT NULL CHECK (char_length(trim(beskrivelse)) >= 5),
    oppdragsbeskrivelse   TEXT         NULL,
    alvorlighetsgrad      VARCHAR(20)  NOT NULL CHECK (alvorlighetsgrad IN ('Lav', 'Middels', 'Høy', 'Kritisk')),
    status                VARCHAR(30)  NOT NULL DEFAULT 'Registrert' CHECK (status IN (
        'Registrert',
        'Tildelt',
        'Under vurdering',
        'Under utbedring',
        'Til kontroll',
        'Lukket'
    )),
    arkivert              BOOLEAN      NOT NULL DEFAULT FALSE,
    vedlegg_ref           VARCHAR(255) NULL,
    opprettet_tid         TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    oppdatert_tid         TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    lukket_tid            TIMESTAMPTZ  NULL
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

-- END-01: Bilder (JPG/PNG/WebP) og dokumenter (PDF) knyttet til avvik (maks 5 MB)
CREATE TABLE avvik_vedlegg (
    vedlegg_id      BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    avvik_id        BIGINT       NOT NULL REFERENCES avvik(avvik_id) ON DELETE RESTRICT,
    opplastet_av_id BIGINT       NOT NULL REFERENCES brukere(bruker_id) ON DELETE RESTRICT,
    filnavn         VARCHAR(180) NOT NULL,
    innholdstype    VARCHAR(80)  NOT NULL CHECK (innholdstype IN (
        'image/jpeg',
        'image/png',
        'image/webp',
        'application/pdf'
    )),
    storrelse_bytes INT          NOT NULL CHECK (storrelse_bytes > 0 AND storrelse_bytes <= 5242880),
    data            BYTEA        NOT NULL,
    opprettet_tid   TIMESTAMPTZ  NOT NULL DEFAULT NOW()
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
        'oppdragsbeskrivelse',
        'vedlegg',
        'arkivert'
    )),
    gammel_verdi   VARCHAR(160) NULL,
    ny_verdi       VARCHAR(160) NOT NULL,
    kommentar      VARCHAR(255) NULL,
    endret_tid     TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

-- Indekser for O(log n) oppslag på køer, komponenter, oppdrag og historikk
CREATE INDEX idx_komponenter_omrade         ON komponenter (omrade_id, kategori_id);
CREATE INDEX idx_inspeksjonsoppdrag_tildelt ON inspeksjonsoppdrag (tildelt_til_id, status, planlagt_dato);
CREATE INDEX idx_avvik_omrade_status        ON avvik (omrade_id, status, arkivert);
CREATE INDEX idx_avvik_komponent            ON avvik (komponent_id, status, arkivert);
CREATE INDEX idx_avvik_opprettet            ON avvik (opprettet_tid DESC);
CREATE INDEX idx_vurderinger_avvik          ON faglige_vurderinger (avvik_id, opprettet_tid ASC);
CREATE INDEX idx_avvik_vedlegg_avvik        ON avvik_vedlegg (avvik_id, opprettet_tid ASC);
CREATE INDEX idx_historikk_avvik            ON avvik_historikk (avvik_id, endret_tid ASC);

-- Uforanderlighet på avvik_historikk (FR-7): blokkerer UPDATE og DELETE direkte i PostgreSQL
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
