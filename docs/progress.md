# Fremdrifts- og arbeidslogg

Sporer leveransen for **NordicBit Consulting — RailTrack (Bane NOR)** løpende mot prosjektleveransene (oppgave side 35), tekniske minimumskrav (side 16) og vurderingsgrunnlaget (side 38).

---

## Statusoversikt mot prosjektleveranser

| Leveranse (oppgave side 35) | Innhold | Plassering | Status |
| :--- | :--- | :--- | :--- |
| Prosjektdokumentasjon | Organisering, ansvarsfordeling, fremdrift, rutiner | `docs/00-prosjektorganisering.md`, `docs/progress.md` | Etablert |
| Kundedokumentasjon | Spørsmålsguide + referat fra kundemøte 1 og 2 | `docs/01-kundemote.md`, `docs/05-oppfolgingsmote.md` | Klar for møte 1 |
| Kravspesifikasjon | Prioriterte krav (MoSCoW) og akseptansekriterier | `docs/02-kravspesifikasjon.md` | Avventer møte 1 |
| Systemdokumentasjon | Arkitektur, teknologivalg, sikkerhet og UU | `docs/03-systemdokumentasjon.md` | Avventer møte 1 |
| Database | ER-diagram, SQL-skript og fiktive testdata | `database/` | Planlagt |
| API-dokumentasjon | Endepunkter, payloads og feilhåndtering | `docs/04-api-dokumentasjon.md` | Planlagt |
| Kildekode | Backend/API, Web og Mobil/App | `backend/`, `web/`, `app/` | Planlagt |
| Testdokumentasjon | Testtilfeller (`TC-*`), forventet/faktisk resultat | `docs/06-testdokumentasjon.md` | Planlagt |
| README | Installasjon, oppstart, arkitektur- og testguide | `README.md` | Opprettet (grunnstruktur) |
| Presentasjon | Salgspitch og live demonstrasjon (15 min) | `docs/07-salgspitch.*` | Planlagt |

## Statusoversikt mot vurderingsgrunnlag (oppgave side 38)

| Vurderingsområde | Vekt (forslag) | Status |
| :--- | :---: | :--- |
| Webutvikling | 20 % | Ikke påbegynt |
| Apputvikling | 20 % | Ikke påbegynt |
| Datastrukturer og databaser | 20 % | Ikke påbegynt |
| Systemintegrasjon og sikkerhet | 15 % | Ikke påbegynt |
| Kundedialog og prosjektprosess | 10 % | Pågår (organisering + møteforberedelse klar) |
| Testing og dokumentasjon | 10 % | Pågår (rammeverk og logger etablert) |
| Salgspitch og demonstrasjon | 5 % | Ikke påbegynt |

---

## Tidsstemplet arbeidslogg

### 2026-11-30 (Mandag — Samlingsdag 1)
- **11:56** — Gjennomgikk oppgavegrunnlaget i `backlog/Samlingsuke 49 (Prosjektoppgave) PRG2.pdf` og `backlog/Samlingsuke 49 – Programvareutvikling 2.pdf`. Kartla felles tekniske minimumskrav, de tre oppdragsgiverne, ukeplan og vurderingskriterier.
- **12:10** — Besluttet konsulentselskap (**NordicBit Consulting**), valgt oppdragsgiver (**Bane NOR — RailTrack**) og felles GitHub-repository (`https://github.com/vardaasen/NordicBit-Consulting`). Overførte dokumentasjons- og sporbarhetspraksis fra tidligere referanseprosjekt.
- **12:15** — Etablerte komplett prosjektrammeverk før kundemøte 1:
  - `.gitignore`, `README.md`, `AGENTS.md` og foreløpig domeneordliste i `CONTEXT.md`
  - `docs/00-prosjektorganisering.md` (alle 7 punkter før kundemøtet)
  - `docs/decisions.md` (`ADR-001`, `ADR-002`), `docs/deviations.md` (`AVV-001`, `AVV-002`), `docs/ki-logg.md` (`KI-001`) og `docs/progress.md`
  - `docs/01-kundemote.md` (kjøreplan, introduksjon, skreddersydd spørsmålsguide for Bane NOR og referatmal)
- **12:18** — Avklarte individuell (solo) gjennomføring: oppdaterte rollefordeling og forenklet Kanban-oppsettet til 4 kolonner i `docs/00-prosjektorganisering.md`, og dokumenterte avvik/tiltak i `docs/deviations.md` (`AVV-003`).
- **12:26** — Første commit (`ca8c6d4`) på `main` med `backlog/` ekskludert i `.gitignore`.
- **12:40** — Etablerte strengt, portabelt rammeverk for agentisk utvikling (`ADR-003`, `KI-002`):
  - La inn 8 kuraterte, rensede skills i `.agents/skills/` (`domain-modeling`, `customer-meeting-prep`, `grilling`, `intent-grounding`, `codebase-design`, `tdd`, `two-axis-review`, `public-repo-security`)
  - La inn tynne kryss-harness-pekere (`CLAUDE.md`, `.github/copilot-instructions.md`) for samspill mellom `agy`, `claude` og `copilot`
  - Dokumenterte standarder, harness-haker, skill-register og Checkpoint-strategi i `docs/agentisk-metode.md`
- **12:46** — Gjennomførte uavhengig kryssmodell-revisjon (**Checkpoint 1** med skrivebeskyttet `claude`, `KI-003`) med dom **`PASS WITH MINOR FIXES`**. Utbedret samtlige prioriterte funn før kundemøte 1:
  - Rettet brutte relative lenker i `.github/copilot-instructions.md` (`../`) og la til `*.key`/`*.pem` i `.gitignore`
  - Renset `CONTEXT.md` for kanalbinding og `_Avoid_`-konflikter, og la til `Ansvarlig` og `Kategori`
  - Fjernet lokal søskensti fra arbeidsloggen, byttet demodomene til RFC 2606 (`@railtrack.example`) og renset harness-spesifikk term + oppdaterte Claude CLI-syntaks i `two-axis-review` og `docs/agentisk-metode.md`
  - Skjerpet `docs/01-kundemote.md`: 10-min + 15-min kjøreplan, 6 `[MÅ]`-spørsmål, ikke-ledende formuleringer, deltakerfelt for kunde, samt Bane NOR-spørsmål om eskalering/frister, mobildekning i felt/tunneler, bistand på tvers av områder og lukking/gjenåpning
- **13:10** — Gjennomgikk de 10 nye offisielle malene fra Fagskolen i Viken i `backlog/` (Kundemøte, Kravspesifikasjon, Oppfølgingsmøte, Testprotokoll, Salgspitch, Prosjektmal, Individuell refleksjon, Leveringsinstruks, Vurderingsveiledning, Hovedtema). Opprettet stram `docs/refleksjonslogg.md` direkte etter fagskolens mal, samt oppdaterte `docs/00-prosjektorganisering.md` (5-kolonners Kanban med `Review / Verifisering` + solo-kommunikasjon) og `docs/agentisk-metode.md` (tydelig rollefordeling for `agy`, `claude`, `copilot` og `gh`).
- **13:20** — Koblet labels og start-issues (`#1`–`#3`) mot GitHub Project #6 (`Prosjektoppgave`, 5 kolonner) og slettet duplikatprosjekt.
- **13:27** — Gjennomførte uavhengig re-verifisering før commit (**Checkpoint 1b** med skrivebeskyttet `claude`): `PASS WITH MINOR FIXES` (ingen blokkere, ingen hemmeligheter/maskinstier/`_Avoid_`-lekkasjer). Rettet 4 siste småfeil (anker i `docs/00`, synkronisert 5 kolonner i `AVV-003`/`progress.md`, mappetre i `docs/00`, presisert Checkpoint 1-ordlyd i `docs/agentisk-metode.md`).
- **13:37** — Kundemøte 1 flyttet fra mandag 30.11 til tirsdag 01.12. Logget avvik/tiltak som `AVV-004` i `docs/deviations.md` og oppdatert fremdriftsplan i `docs/00-prosjektorganisering.md` samt dato i `docs/01-kundemote.md`.
- **13:40** — Rundet av mandagens økt: fylte ut mandagens linje i `docs/refleksjonslogg.md` og gjorde slutt-commit for dagen. Alt klart for kundemøte 1 tirsdag (evt. teknisk preflight i kveld).

### 2026-12-01 (Tirsdag — Samlingsdag 2)
- **06:21** — Gjennomførte miljø-preflight lokalt (`Node v24.22.3`, `SQLite 3.54.0`, `Python 3.15.2` + `uv`). Bekreftet Issue `#1` flyttet til `Ferdig` på Project #6 og byttet git `origin` fra HTTPS til SSH.
- **07:04** — Gjennomførte multiagent-sparring (`agy`, `claude`, `copilot`, `KI-004`) om RailTrack som operativt triageringssystem og harmoneringskonflikten mellom felttekniker, driftskoordinator og leder. Oppdaterte `docs/01-kundemote.md` med visuelt Mermaid-beslutningskart (`S1`–`S7`), 7 skarpe alternativ-spørsmål og stegvis beslutningslogg, samt ryddet kolonneoverskrift i `docs/refleksjonslogg.md`.

---

## Neste steg
1. Gjennomføre **Kundemøte 1** steg for steg langs beslutningskartet (`S0`–`S7`) i [`docs/01-kundemote.md`](./01-kundemote.md) og logge hvert svar.
2. Synkronisere `CONTEXT.md`, utlede `BR-*`, og utarbeide prioritert kravspesifikasjon (`docs/02-kravspesifikasjon.md`), teknologivalg (`ADR`) og ER-datamodell (`docs/03-systemdokumentasjon.md`) + Checkpoint 2.
3. Bygge vertikal MVP (database, REST API + auth/RBAC, Web og Mobil/PWA) klar for oppfølgingsmøtet onsdag 2. desember.
