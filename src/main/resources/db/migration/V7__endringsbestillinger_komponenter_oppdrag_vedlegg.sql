-- RailTrack (Bane NOR) — V7: Endringsbestillinger fra oppfølgingsmøte 2 (END-01, END-02, END-03)
-- 1) END-02: Normalisert komponentregister (hele systemet er beskrevet; ingen ad-hoc-lokasjoner)
-- 2) END-03: Beskrevne inspeksjonsoppdrag + obligatorisk oppdragsbeskrivelse før feltutsendelse
-- 3) END-01: Bilder og dokumenter på avvik (avvik_vedlegg med strenge typer og størrelsesgrense)

CREATE TABLE komponenter (
    komponent_id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    kode         VARCHAR(32)  NOT NULL UNIQUE,
    navn         VARCHAR(120) NOT NULL,
    omrade_id    BIGINT       NOT NULL REFERENCES omrader(omrade_id) ON DELETE RESTRICT,
    kategori_id  BIGINT       NOT NULL REFERENCES kategorier(kategori_id) ON DELETE RESTRICT,
    sted         VARCHAR(140) NOT NULL,
    beskrivelse  TEXT         NOT NULL DEFAULT '',
    aktiv        BOOLEAN      NOT NULL DEFAULT TRUE
);

CREATE TABLE inspeksjonsoppdrag (
    oppdrag_id     BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    komponent_id   BIGINT       NOT NULL REFERENCES komponenter(komponent_id) ON DELETE RESTRICT,
    tildelt_til_id BIGINT       NOT NULL REFERENCES brukere(bruker_id) ON DELETE RESTRICT,
    opprettet_av_id BIGINT      NOT NULL REFERENCES brukere(bruker_id) ON DELETE RESTRICT,
    tittel         VARCHAR(140) NOT NULL CHECK (char_length(trim(tittel)) >= 3),
    beskrivelse    TEXT         NOT NULL CHECK (char_length(trim(beskrivelse)) >= 5),
    status         VARCHAR(24)  NOT NULL DEFAULT 'Planlagt' CHECK (status IN ('Planlagt', 'Pågår', 'Fullført')),
    planlagt_dato  DATE         NOT NULL DEFAULT CURRENT_DATE,
    opprettet_tid  TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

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

ALTER TABLE avvik
    ADD COLUMN komponent_id BIGINT NULL REFERENCES komponenter(komponent_id) ON DELETE RESTRICT,
    ADD COLUMN inspeksjonsoppdrag_id BIGINT NULL REFERENCES inspeksjonsoppdrag(oppdrag_id) ON DELETE RESTRICT,
    ADD COLUMN oppdragsbeskrivelse TEXT NULL;

ALTER TABLE avvik_historikk
    DROP CONSTRAINT IF EXISTS avvik_historikk_felt_check;

ALTER TABLE avvik_historikk
    ADD CONSTRAINT avvik_historikk_felt_check CHECK (felt IN (
        'opprettet',
        'status',
        'alvorlighetsgrad',
        'ansvarlig',
        'oppdragsbeskrivelse',
        'vedlegg',
        'arkivert'
    ));

CREATE INDEX idx_komponenter_omrade           ON komponenter (omrade_id, kategori_id);
CREATE INDEX idx_inspeksjonsoppdrag_tildelt   ON inspeksjonsoppdrag (tildelt_til_id, status, planlagt_dato);
CREATE INDEX idx_avvik_komponent              ON avvik (komponent_id, status, arkivert);
CREATE INDEX idx_avvik_vedlegg_avvik          ON avvik_vedlegg (avvik_id, opprettet_tid ASC);

-- 15 beskrevne fiktive jernbanekomponenter (dekker alle 3 områder x 5 fagkategorier)
INSERT INTO komponenter (kode, navn, omrade_id, kategori_id, sted, beskrivelse) VALUES
    ('SPV-104', 'Sporveksel 14 — hovedspor',          1, 1, 'Stasjon Øst — sporveksel 14',   'Elektrisk drevet sporveksel med vekselvarme på innkjør øst.'),
    ('SIG-102', 'Hovedsignal 14B med signalskap',     1, 2, 'Stasjon Øst — sporveksel 14',   'Hovedsignal og tilhørende reléskap 14B ved innkjør Stasjon Øst.'),
    ('KL-112',  'Kontaktledning mast og utligger 112',1, 3, 'Strekning Øst km 48,2',         'Kontaktledningsmast med dobbel utligger i kurve.'),
    ('DRN-115', 'Stikkrenne og avskjæringsgrøft 115', 1, 4, 'Skjæring Øst km 52,0',          'Overvannsdrenering langs leirskråning på østre linje.'),
    ('SIK-107', 'Sikkerhetsgjerde planovergang 7',    1, 5, 'Planovergang 7 — sørside',      'Sikringsgjerde og varselskilt ved gangvei og planovergang 7.'),

    ('SPV-208', 'Sporveksel 8 — Fjordstasjon',        2, 1, 'Fjordstasjon — spor 2',         'Hovedsporveksel ved kryssingsspor på Fjordstasjon.'),
    ('SIG-211', 'Akselteller sektor 211',             2, 2, 'Dalstasjon — innkjør vest',     'Akselteller og balisegruppe ved vestre innkjør.'),
    ('KL-205',  'Bærelinje tunnelportal B',           2, 3, 'Fjelltunnel vest — portal B',   'Oppheng og strammefeste for kontaktledning ved tunnelinnslag.'),
    ('SKJ-204', 'Fjellskjæring km 142,8',             2, 4, 'Skjæring km 142,8',             'Boltesikret fjellskjæring med dreneringsgrøft i fjellstrekning.'),
    ('SIK-214', 'Rømningsskilt og tunnelbelysning',   2, 5, 'Fjelltunnel vest — portal A',   'Nødbelysning og rømningsskilt ved vestre tunnelportal.'),

    ('BRU-318', 'Skinnefeste Elvebru nord',           3, 1, 'Elvebru nord km 218',           'Bruoverbygning med direkte skinnefester og bolteforbindelser.'),
    ('SIG-303', 'Akselteller sidespor 3',             3, 2, 'Stasjon Nord — spor 3',         'Akselteller for togdeteksjon ved sidespor 3 på Stasjon Nord.'),
    ('KL-309',  'Strammeanlegg kontaktledning 309',   3, 3, 'Nordbane km 231,5',             'Loddstrammeanlegg og isolatorer for kontaktledning i nord.'),
    ('SKJ-312', 'Skråning og rassikringsnett km 240', 3, 4, 'Fjellside nord km 240,4',       'Rassikringsnett og fanggjerde mot bratt fjellside.'),
    ('SIK-310', 'Bom og varslingslys planovergang 12',3, 5, 'Planovergang 12 — nord',        'Vegsikringsanlegg med helbom og akustisk varsling.');

-- Koble alle eksisterende avvik deterministisk til riktig komponent i samme område og kategori
UPDATE avvik a
SET komponent_id = (
    SELECT k.komponent_id
    FROM komponenter k
    WHERE k.omrade_id = a.omrade_id
      AND k.kategori_id = a.kategori_id
    ORDER BY k.komponent_id ASC
    LIMIT 1
)
WHERE a.komponent_id IS NULL;

-- Beskrevne inspeksjonsoppdrag tildelt Felttekniker (Henrik Solberg, bruker_id = 1) av Driftskoordinator (bruker_id = 5)
INSERT INTO inspeksjonsoppdrag (komponent_id, tildelt_til_id, opprettet_av_id, tittel, beskrivelse, status, planlagt_dato) VALUES
    ((SELECT komponent_id FROM komponenter WHERE kode = 'SPV-104'), 1, 5,
     'Kvartalskontroll av sporveksel 14',
     'Kontroller tungespiss, glidestoler, vekselvarme og låsekraft på SPV-104. Mål sporvidde og ta bilde dersom slitasje eller slark avdekkes.',
     'Planlagt', CURRENT_DATE),
    ((SELECT komponent_id FROM komponenter WHERE kode = 'KL-309'), 1, 5,
     'Inspeksjon av strammevekter før frostperiode',
     'Kontroller loddhøyde, trinser og porselensisolatorer på strammeanlegg KL-309. Dokumenter med foto hvis ising eller skjevbelastning observeres.',
     'Pågår', CURRENT_DATE),
    ((SELECT komponent_id FROM komponenter WHERE kode = 'SKJ-204'), 1, 5,
     'Visuell kontroll av drenering ved skjæring km 142,8',
     'Inspiser stikkrenne, vannføring og løsmasser i nedre del av fjellskjæring SKJ-204 etter nedbør. Meld avvik umiddelbart ved ny bevegelse.',
     'Planlagt', CURRENT_DATE + INTERVAL '1 day'),
    ((SELECT komponent_id FROM komponenter WHERE kode = 'BRU-318'), 1, 5,
     'Rutinekontroll av skinnefester på Elvebru nord',
     'Kontroller samtlige skinnefester og bolteforbindelser på bruoverbygning BRU-318 langs nordre landkar.',
     'Fullført', CURRENT_DATE - INTERVAL '1 day');

-- Knytt avvik #3 (Elvebru nord) til fullført inspeksjonsoppdrag #4 for komplett sporbarhet
UPDATE avvik
SET inspeksjonsoppdrag_id = (SELECT oppdrag_id FROM inspeksjonsoppdrag ORDER BY oppdrag_id DESC LIMIT 1)
WHERE avvik_id = 3;

-- Fyll inn tydelig oppdragsbeskrivelse på eksisterende avvik tildelt Felttekniker (END-03)
UPDATE avvik
SET oppdragsbeskrivelse = 'Bytt relékort i signalskap 14B på Hovedsignal 14B, mål isolasjonsmotstand på signalkabel og last opp foto av ferdig kobling før status settes til Til kontroll.'
WHERE avvik_id = 2;

UPDATE avvik
SET oppdragsbeskrivelse = 'Etterstram bærelinje ved Fjelltunnel vest — portal B til nominell spenning, kontroller kontakttrådhøyde og dokumenter utførelse før kontroll.'
WHERE avvik_id = 4;

UPDATE avvik
SET oppdragsbeskrivelse = 'Utfør beskrevet kontroll og utbedring på komponenten i henhold til gjeldende teknisk prosedyre og dokumenter ferdig arbeid med foto.'
WHERE ansvarlig_id = 1 AND oppdragsbeskrivelse IS NULL;

-- 3 syntetiske, gyldige demovedlegg (ekte PNG-bilder og gyldig PDF-dokument) på åpne demoavvik (END-01)
INSERT INTO avvik_vedlegg (avvik_id, opplastet_av_id, filnavn, innholdstype, storrelse_bytes, data) VALUES
    (2, 2, 'signalskap-14b-oversikt.png', 'image/png',
     octet_length(decode('iVBORw0KGgoAAAANSUhEUgAAAHgAAABICAIAAACyfKYoAAAArklEQVR4nO3QQQ2DUBQAwSeiLlBSE+isJM6ce8DFp10mWQGbmdf21oLm9oOHBBp0K9CgW4EG3Qo06FagQbcCDboVaNCt5ji/WhBo0K1Ag24FGnQr0KBbgf4H6Nk/Tws06FagQbcCDboVaNCtQINuBRp0K9CgW4EG3Qo06FagQbe6B1qgfy7QoFuBBt0KNOhWoEG3Ag26FWjQrUCDbgUadCvQoFuBBt0KNOhWoBd1AfNF0J+AT6kZAAAAAElFTkSuQmCC', 'base64')),
     decode('iVBORw0KGgoAAAANSUhEUgAAAHgAAABICAIAAACyfKYoAAAArklEQVR4nO3QQQ2DUBQAwSeiLlBSE+isJM6ce8DFp10mWQGbmdf21oLm9oOHBBp0K9CgW4EG3Qo06FagQbcCDboVaNCt5ji/WhBo0K1Ag24FGnQr0KBbgf4H6Nk/Tws06FagQbcCDboVaNCtQINuBRp0K9CgW4EG3Qo06FagQbe6B1qgfy7QoFuBBt0KNOhWoEG3Ag26FWjQrUCDbgUadCvQoFuBBt0KNOhWoBd1AfNF0J+AT6kZAAAAAElFTkSuQmCC', 'base64')),
    (2, 5, 'prosedyre-hovedsignal-14b.pdf', 'application/pdf',
     octet_length(convert_to(E'%PDF-1.4\n1 0 obj << /Type /Catalog /Pages 2 0 R >> endobj\n2 0 obj << /Type /Pages /Kids [3 0 R] /Count 1 >> endobj\n3 0 obj << /Type /Page /Parent 2 0 R /MediaBox [0 0 595 842] /Contents 4 0 R /Resources << /Font << /F1 5 0 R >> >> >> endobj\n4 0 obj << /Length 96 >> stream\nBT /F1 14 Tf 50 760 Td (RailTrack Demo PDF - Prosedyre Hovedsignal 14B - Fiktive data) Tj ET\nendstream endobj\n5 0 obj << /Type /Font /Subtype /Type1 /BaseFont /Helvetica >> endobj\nxref\n0 6\n0000000000 65535 f \n0000000009 00000 n \n0000000058 00000 n \n0000000115 00000 n \n0000000241 00000 n \n0000000387 00000 n \ntrailer << /Size 6 /Root 1 0 R >>\nstartxref\n455\n%%EOF\n', 'UTF8')),
     convert_to(E'%PDF-1.4\n1 0 obj << /Type /Catalog /Pages 2 0 R >> endobj\n2 0 obj << /Type /Pages /Kids [3 0 R] /Count 1 >> endobj\n3 0 obj << /Type /Page /Parent 2 0 R /MediaBox [0 0 595 842] /Contents 4 0 R /Resources << /Font << /F1 5 0 R >> >> >> endobj\n4 0 obj << /Length 96 >> stream\nBT /F1 14 Tf 50 760 Td (RailTrack Demo PDF - Prosedyre Hovedsignal 14B - Fiktive data) Tj ET\nendstream endobj\n5 0 obj << /Type /Font /Subtype /Type1 /BaseFont /Helvetica >> endobj\nxref\n0 6\n0000000000 65535 f \n0000000009 00000 n \n0000000058 00000 n \n0000000115 00000 n \n0000000241 00000 n \n0000000387 00000 n \ntrailer << /Size 6 /Root 1 0 R >>\nstartxref\n455\n%%EOF\n', 'UTF8')),
    (1, 3, 'skjaering-km142-befaring.png', 'image/png',
     octet_length(decode('iVBORw0KGgoAAAANSUhEUgAAAHgAAABICAIAAACyfKYoAAAArklEQVR4nO3QQQ2DUBQAwSeiLlBSE+isJM6ce8DFp10mWQGbmdf21oLm9oOHBBp0K9CgW4EG3Qo06FagQbcCDboVaNCt5ji/WhBo0K1Ag24FGnQr0KBbgf4H6Nk/Tws06FagQbcCDboVaNCtQINuBRp0K9CgW4EG3Qo06FagQbe6B1qgfy7QoFuBBt0KNOhWoEG3Ag26FWjQrUCDbgUadCvQoFuBBt0KNOhWoBd1AfNF0J+AT6kZAAAAAElFTkSuQmCC', 'base64')),
     decode('iVBORw0KGgoAAAANSUhEUgAAAHgAAABICAIAAACyfKYoAAAArklEQVR4nO3QQQ2DUBQAwSeiLlBSE+isJM6ce8DFp10mWQGbmdf21oLm9oOHBBp0K9CgW4EG3Qo06FagQbcCDboVaNCt5ji/WhBo0K1Ag24FGnQr0KBbgf4H6Nk/Tws06FagQbcCDboVaNCtQINuBRp0K9CgW4EG3Qo06FagQbe6B1qgfy7QoFuBBt0KNOhWoEG3Ag26FWjQrUCDbgUadCvQoFuBBt0KNOhWoBd1AfNF0J+AT6kZAAAAAElFTkSuQmCC', 'base64'));
