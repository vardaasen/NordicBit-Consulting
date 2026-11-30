# Logg for bruk av kunstig intelligens (KI)

I tråd med retningslinjene i oppgavebeskrivelsen (side 34) kan KI benyttes som faglig støtteverktøy under prosjektperioden, forutsatt at vesentlig bruk dokumenteres og at utvikleren selv forstår, kontrollerer, tester og kan forklare alle tekniske valg og all levert kode.

## Prinsipper for KI-bruk i NordicBit Consulting
- **Støtte, ikke erstatning:** KI brukes til sparringspartner, strukturering av dokumentasjonsmaler, feilsøking og kvalitetssikring.
- **Egen kontroll:** All generert tekst og kode gjennomgås, tilpasses domenet og verifiseres mot krav og tester.
- **Sikkerhet:** Ingen ekte personopplysninger, driftsdata eller hemmeligheter deles med KI-verktøy.

---

## Registrert bruk

| ID | Dato | Fase / Område | Formål og bruk | Egen vurdering og kontroll |
| :--- | :--- | :--- | :--- | :--- |
| **KI-001** | 2026-11-30 | Prosjektorganisering og møteforberedelse | Sparring på oppstartsstruktur, tilpasning av tidligere dokumentasjons- og sporbarhetsrammeverk (`AGENTS.md`, `CONTEXT.md`, ADR-/avviks-/fremdriftslogger) til Bane NOR / RailTrack, samt utkast til strukturert spørsmålsguide for kundemøte 1. | Valg av konsulentselskap, oppdragsgiver og arbeidsmetodikk er besluttet av prosjektansvarlig. Spørsmålsguiden og organiseringen gjennomgås og tilpasses før møtet med kunden. |
| **KI-002** | 2026-11-30 | Agentisk metode & prosjektskills | Kuratering og rensing av 8 portable skills i `.agents/skills/` (tilpasset RailTrack / Bane NOR uten lokale stier eller fremmed verktøylekkasje), oppsett av kryss-harness-pekere (`CLAUDE.md`, `.github/copilot-instructions.md`) og dokumentasjon i `docs/agentisk-metode.md` (`ADR-003`). | Bygger på eget forarbeid og metode fra tidligere prosjekter; samtlige skills gjennomgått for domenesamsvar og sikkerhet i offentlig repo. |
| **KI-003** | 2026-11-30 | Checkpoint 1 — Kryssmodell-revisjon | Uavhengig, skrivebeskyttet to-akset revisjon med Claude Code (`claude -p --allowedTools Read Glob Grep -- ...`, null delt samtalehistorikk) av domeneordliste, organisering, sikkerhet og kundemøteforberedelse. Dom: `PASS WITH MINOR FIXES` (11 standardfunn, 10 krav-/møtefunn). | Alle 4 harde standardfunn og prioriterte møte-/domenefunn ble gjennomgått og rettet umiddelbart: brutte Copilot-lenker, `*.key`/`*.pem` i `.gitignore`, fjernet kanalbinding og `_Avoid_`-konflikter i `CONTEXT.md`, fjernet lokal søskensti i `progress.md`, RFC 2606-domene i `deviations.md`, mindre ledende spørsmål samt eskalering/dekning/10-min hurtigplan i `docs/01-kundemote.md`. |
