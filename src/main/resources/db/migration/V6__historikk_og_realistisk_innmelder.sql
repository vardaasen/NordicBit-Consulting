-- V6: Sørger for at alle utvidede demodata (V4/V5) har komplett sporbar historikk i avvik_historikk,
-- og sprer innmelder_id på tvers av faggrupper slik at Felttekniker (Henrik) kun eier et realistisk utvalg.

-- 1. Spre innmelder på utvidede avvik (ID > 6) som ikke er tildelt Henrik (bruker_id = 1)
UPDATE avvik
SET innmelder_id = CASE
    WHEN kategori_id = 4 THEN 3  -- Geolog
    WHEN kategori_id = 2 THEN 2  -- Feltingeniør
    ELSE 5                       -- Driftskoordinator
END
WHERE avvik_id > 6
  AND (ansvarlig_id IS NULL OR ansvarlig_id <> 1);

-- 2. Opprett initial 'opprettet'-historikk for alle avvik som mangler historikk
INSERT INTO avvik_historikk (avvik_id, endret_av_id, felt, gammel_verdi, ny_verdi, kommentar, endret_tid)
SELECT a.avvik_id,
       a.innmelder_id,
       'opprettet',
       NULL,
       'Registrert',
       'Registrert i RailTrack',
       a.opprettet_tid
FROM avvik a
WHERE NOT EXISTS (
    SELECT 1 FROM avvik_historikk h WHERE h.avvik_id = a.avvik_id
);

-- 3. Legg til tildelings-/statusinnslag for utvidede avvik som har passert 'Registrert'
INSERT INTO avvik_historikk (avvik_id, endret_av_id, felt, gammel_verdi, ny_verdi, kommentar, endret_tid)
SELECT a.avvik_id,
       5,
       'status',
       'Registrert',
       a.status,
       CASE
           WHEN a.status = 'Lukket' THEN 'Utbedret, kontrollert og lukket'
           WHEN a.status = 'Til kontroll' THEN 'Utført arbeid meldt klar for kvalitetskontroll'
           ELSE 'Prioritert og fulgt opp av driftskoordinator'
       END,
       COALESCE(a.lukket_tid, a.oppdatert_tid)
FROM avvik a
WHERE a.avvik_id > 6
  AND a.status <> 'Registrert';
