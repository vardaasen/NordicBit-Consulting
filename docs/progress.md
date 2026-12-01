# Fremdrifts- og arbeidslogg

Sporer leveransen for **NordicBit Consulting — RailTrack (Bane NOR)** løpende mot prosjektleveransene (oppgave side 35), tekniske minimumskrav (side 16) og vurderingsgrunnlaget (side 38).

---

## Fremdriftskart (Hasse-diagram — leses nedenfra og opp)

Kun direkte avhengigheter er tegnet inn. Noder på samme nivå er uavhengige og kan tas i valgfri rekkefølge.
- **Grønn (`✓`)** = Ferdig
- **Blå (`▶`)** = På fronten nå (klar / aktiv)
- **Hvit** = Avventer underliggende leveranse

```mermaid
flowchart BT
    Org["✓ Prosjektorganisering og metode"]
    Mote1["✓ Kundemøte 1 og domenespråk"]

    Krav["✓ Kravspesifikasjon (MoSCoW)"]
    Design["✓ Arkitektur, teknologivalg og datamodell"]

    DB["▶ Relasjonsdatabase (PostgreSQL) og testdata"]
    Profil["▶ Bane NOR fargeprofil og design"]

    API["REST API, forretningslogikk og tilgangsstyring"]

    Web["Webapplikasjon (Vaadin)"]
    Mobil["Mobilapplikasjon (PWA for felt)"]
    Tester["Automatiske API- og databasetester"]

    Mote2["Oppfølgingsmøte onsdag og endringshåndtering"]
    Sluttest["Sluttesting, sikkerhet og testprotokoll"]
    Pitch["Salgspitch, live demo og sluttleveranse"]

    Org --- Mote1
    Mote1 --- Krav
    Mote1 --- Design

    Design --- DB
    Krav --- Profil
    Krav --- API
    DB --- API

    API --- Web
    Profil --- Web
    API --- Mobil
    Profil --- Mobil
    API --- Tester

    Web --- Mote2
    Mobil --- Mote2
    Tester --- Mote2

    Mote2 --- Sluttest
    Sluttest --- Pitch

    classDef done fill:#E6F4EA,stroke:#137333,color:#0D652D,stroke-width:2px;
    classDef front fill:#E8F2FC,stroke:#005EB8,color:#142B49,stroke-width:2px;
    classDef todo fill:#FFFFFF,stroke:#9AA0A6,color:#202B38;

    class Org,Mote1,Krav,Design done;
    class DB,Profil front;
    class API,Web,Mobil,Tester,Mote2,Sluttest,Pitch todo;
```

---

## Statusoversikt mot prosjektleveranser

| Leveranse (oppgave side 35) | Innhold | Plassering | Status |
| :--- | :--- | :--- | :--- |
| Prosjektdokumentasjon | Organisering, ansvarsfordeling, fremdrift, rutiner | `docs/00-prosjektorganisering.md`, `docs/progress.md` | Etablert |
| Kundedokumentasjon | Spørsmålsguide + referat fra kundemøte 1 og 2 | `docs/01-kundemote.md`, `docs/05-oppfolgingsmote.md` | Møte 1 ferdig (`BR-1`–`BR-8`) |
| Kravspesifikasjon | Prioriterte krav (MoSCoW) og akseptansekriterier | `docs/02-kravspesifikasjon.md` | Ferdig (v1.0) |
| Systemdokumentasjon | Arkitektur, teknologivalg, ER-modell, sikkerhet og UU | `docs/03-systemdokumentasjon.md` | Ferdig (v1.0) |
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
- **11:26** — Gjennomførte **Kundemøte 1** med Bane NOR og mottok prosjektvedlegg (`BaneNOR RailTrack FSV.pdf`, `BaneNOR fargeprofil.pdf`). Dokumenterte referat, fargekodet etter-møtet Hasse-diagram og `BR-1`–`BR-8` i `docs/01-kundemote.md`, samt synkroniserte alle 6 roller og Område 1–3 i `CONTEXT.md`.
- **13:39** — Fullførte kravspesifikasjon (`docs/02-kravspesifikasjon.md`: `FR-1`–`FR-12`, `NFR-1`–`NFR-6`, `BH-01`–`BH-06`) og systemdokumentasjon (`docs/03-systemdokumentasjon.md`: arkitektur, normalisert 6-tabells ER-modell i 3NF, RBAC-matrise, Big O/datastrukturer og WCAG AA-kontrast for Bane NORs fargeprofil). Registrerte `ADR-004` (Java 25/Temurin JDK 27 + Spring Boot 4.1.1 + Vaadin 25.2.8 + Mobil-PWA + PostgreSQL 17, verifisert lokal `~/.m2`-cache og Docker 29) og `ADR-005` (3NF-datamodell).
- **13:44** — Gjennomførte **Checkpoint 2** (uavhengig skrivebeskyttet `claude`, `KI-005`): `PASS WITH MINOR FIXES`. Rettet samtlige funn før koding: fjernet transitiv `alvorlighet_rang` for ekte 3NF, løste `FR-10`/`FR-7`-konflikt med myk arkivering (`arkivert = TRUE`) + `ON DELETE RESTRICT`, rettet `_Avoid_`-lekkasjer, la til `Kilde` i NFR, forenklet til én felles Spring Security-sesjon og enkel SQL-duplikatsjekk for realistisk solo-MVP til onsdag.

---

## Neste steg
1. Gjennomføre **Checkpoint 2** (uavhengig `claude`-revisjon av kravspesifikasjon, ER-modell og ADR-er), committe og flytte `#2` og `#3` på Project #6.
2. Starte OrbStack/Docker, sette opp Spring Boot 4.1.1 + Vaadin 25.2.8 + Docker Compose (PostgreSQL 17) + Flyway-skjema og fiktive seed-data (`#4`).
3. Implementere REST API (`/api/*`), BCrypt/RBAC, duplikatsjekk, faglige vurderinger og historikk (`#5`) + Vaadin Web (`#6`) + Mobil-PWA `/felt/` (`#7`) + JUnit 5/Testcontainers-tester (`#9`) klar for demo i oppfølgingsmøtet i morgen onsdag.
