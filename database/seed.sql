-- Speil av syntetiske seed-data (src/main/resources/db/migration/V2__seed_data.sql)
-- 100 % fiktive data og RFC 2606-domener (@railtrack.example).

INSERT INTO omrader (navn, beskrivelse) VALUES
    ('Område 1', 'Fiktivt driftsområde 1 — Østlig hovedstrekning'),
    ('Område 2', 'Fiktivt driftsområde 2 — Fjord- og fjellstrekning'),
    ('Område 3', 'Fiktivt driftsområde 3 — Nordlig banestrekning');

INSERT INTO kategorier (navn) VALUES
    ('Spor'),
    ('Signal'),
    ('Kontaktledning'),
    ('Grunnforhold og ras'),
    ('Sikkerhet og anlegg');

INSERT INTO brukere (navn, epost, passord_hash, rolle) VALUES
    ('Henrik Solberg',  'felttekniker@railtrack.example',      '$2a$10$znnxDDtg.ClBEb9orj1JOuOWxsBUFznBZptns0azntlcuH3Qf79Te', 'FELTTEKNIKER'),
    ('Ingrid Dalen',    'feltingenior@railtrack.example',      '$2a$10$znnxDDtg.ClBEb9orj1JOuOWxsBUFznBZptns0azntlcuH3Qf79Te', 'FELTINGENIOR'),
    ('Mads Fjeld',      'geolog@railtrack.example',            '$2a$10$znnxDDtg.ClBEb9orj1JOuOWxsBUFznBZptns0azntlcuH3Qf79Te', 'GEOLOG'),
    ('Nora Lindqvist',  'kvalitet@railtrack.example',          '$2a$10$znnxDDtg.ClBEb9orj1JOuOWxsBUFznBZptns0azntlcuH3Qf79Te', 'KVALITETSINGENIOR'),
    ('Kari Haugen',     'koordinator@railtrack.example',       '$2a$10$znnxDDtg.ClBEb9orj1JOuOWxsBUFznBZptns0azntlcuH3Qf79Te', 'DRIFTSKOORDINATOR'),
    ('Olav Strand',     'ledelse@railtrack.example',           '$2a$10$znnxDDtg.ClBEb9orj1JOuOWxsBUFznBZptns0azntlcuH3Qf79Te', 'LEDELSE');

INSERT INTO avvik (omrade_id, kategori_id, innmelder_id, ansvarlig_id, tittel, sted, beskrivelse, alvorlighetsgrad, status, opprettet_tid, oppdatert_tid, lukket_tid) VALUES
    (2, 4, 1, 2, 'Løse masser ved skjæring km 142', 'Skjæring km 142,8', 'Registrert vannsig og løs pukk i fjellskjæring etter kraftig regn. Behov for geologisk risikovurdering.', 'Kritisk', 'Under vurdering', NOW() - INTERVAL '18 hours', NOW() - INTERVAL '4 hours', NULL),
    (1, 2, 1, 1, 'Ustabilt hovedsignal ved sporveksel 14', 'Stasjon Øst — sporveksel 14', 'Signal skifter forsinket ved fuktig vær; observert på morgenskift og ettermiddagsskift.', 'Høy', 'Under utbedring', NOW() - INTERVAL '2 days', NOW() - INTERVAL '5 hours', NULL),
    (3, 1, 1, NULL, 'Slitasje på skinnefeste ved brufeste', 'Elvebru nord km 218', 'To løse skinnefester observert ved rutinebefaring. Foreløpig ingen sporviddefeil.', 'Middels', 'Registrert', NOW() - INTERVAL '6 hours', NOW() - INTERVAL '6 hours', NULL),
    (2, 3, 1, 1, 'Slakk i bærelinje ved tunnelinnslag', 'Fjelltunnel vest — portal B', 'Mindre avvik på stramming i kontaktledning; utbedring utført og dokumentert klar for kvalitetskontroll.', 'Høy', 'Til kontroll', NOW() - INTERVAL '3 days', NOW() - INTERVAL '2 hours', NULL),
    (1, 5, 1, 2, 'Skadet gjerde langs gangsti ved planovergang', 'Planovergang 7 — sørside', 'Gjerdestolpe bøyd etter snørydding. Midlertidig sperring satt opp.', 'Lav', 'Tildelt', NOW() - INTERVAL '1 day', NOW() - INTERVAL '12 hours', NULL),
    (3, 2, 1, 1, 'Feilmelding på akselteller ved sidespor', 'Stasjon Nord — spor 3', 'Akselteller kalibrert på nytt, testkjørt og verifisert i henhold til prosedyre.', 'Middels', 'Lukket', NOW() - INTERVAL '5 days', NOW() - INTERVAL '1 day', NOW() - INTERVAL '1 day');

INSERT INTO faglige_vurderinger (avvik_id, forfatter_id, vurderingstype, innhold, opprettet_tid) VALUES
    (1, 2, 'Teknisk tiltak',    'Anbefaler midlertidig hastighetsnedsettelse til 40 km/t inntil geolog har befart skjæringen.', NOW() - INTERVAL '10 hours'),
    (1, 3, 'Geologisk risiko',  'Befart område: overflatevann i dreneringsgrøft øker rasfare. Rensing av stikkrenne og bolting anbefales.', NOW() - INTERVAL '4 hours'),
    (2, 2, 'Teknisk tiltak',    'Bytt relékort i signalskap 14B og mål isolasjonsmotstand på kabel.', NOW() - INTERVAL '1 day'),
    (4, 1, 'Utført arbeid',     'Etterstrammet bærelinje til nominell spenning og verifisert høyde langs hele portalen.', NOW() - INTERVAL '3 hours'),
    (6, 4, 'Kvalitetskontroll', 'Dokumentasjon, måleverdier og testkjøring kontrollert og godkjent for lukking.', NOW() - INTERVAL '26 hours');

INSERT INTO avvik_historikk (avvik_id, endret_av_id, felt, gammel_verdi, ny_verdi, kommentar, endret_tid) VALUES
    (1, 1, 'opprettet', NULL, 'Registrert', 'Innmeldte avvik fra felt', NOW() - INTERVAL '18 hours'),
    (1, 5, 'ansvarlig', 'Ikke tildelt', 'Ingrid Dalen', 'Tildelt feltingeniør på tvers av område', NOW() - INTERVAL '14 hours'),
    (1, 5, 'status',    'Registrert', 'Tildelt', 'Koordinator tildelte oppgave', NOW() - INTERVAL '14 hours'),
    (1, 2, 'status',    'Tildelt', 'Under vurdering', 'Geolog koblet på i samme avvik', NOW() - INTERVAL '10 hours'),
    (2, 1, 'opprettet', NULL, 'Registrert', 'Innmeldte avvik fra felt', NOW() - INTERVAL '2 days'),
    (2, 5, 'status',    'Registrert', 'Tildelt', 'Prioritert Høy av koordinator', NOW() - INTERVAL '36 hours'),
    (2, 1, 'status',    'Tildelt', 'Under utbedring', 'Arbeid startet i signalskap', NOW() - INTERVAL '5 hours'),
    (3, 1, 'opprettet', NULL, 'Registrert', 'Innmeldte avvik fra felt', NOW() - INTERVAL '6 hours'),
    (4, 1, 'opprettet', NULL, 'Registrert', 'Innmeldte avvik fra felt', NOW() - INTERVAL '3 days'),
    (4, 1, 'status',    'Under utbedring', 'Til kontroll', 'Utført arbeid sendt til kvalitetsingeniør', NOW() - INTERVAL '2 hours'),
    (5, 1, 'opprettet', NULL, 'Registrert', 'Innmeldte avvik fra felt', NOW() - INTERVAL '1 day'),
    (5, 5, 'status',    'Registrert', 'Tildelt', 'Tildelt feltingeniør', NOW() - INTERVAL '12 hours'),
    (6, 1, 'opprettet', NULL, 'Registrert', 'Innmeldte avvik fra felt', NOW() - INTERVAL '5 days'),
    (6, 5, 'status',    'Til kontroll', 'Lukket', 'Lukket etter godkjent kvalitetskontroll', NOW() - INTERVAL '1 day');

-- Utvidede historiske demodata, sesongdata, komponentregister (15 komponenter),
-- beskrevne inspeksjonsoppdrag og demovedlegg (PNG + PDF) ligger i Flyway-migreringene:
--   src/main/resources/db/migration/V4__utvidet_demodata_historikk.sql
--   src/main/resources/db/migration/V5__sesong_historikk_demodata.sql
--   src/main/resources/db/migration/V6__historikk_og_realistisk_innmelder.sql
--   src/main/resources/db/migration/V7__endringsbestillinger_komponenter_oppdrag_vedlegg.sql
