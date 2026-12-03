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
    Design["✓ Systemarkitektur, teknologivalg og datamodell"]

    DB["✓ Relasjonsdatabase (PostgreSQL) og testdata"]
    UX["✓ Use-cases, brukerreiser og UX-design"]
    Profil["✓ Bane NOR fargeprofil"]

    API["✓ REST API, forretningslogikk og tilgangsstyring"]

    Web["✓ Webapplikasjon (Vaadin)"]
    Mobil["✓ Mobilapplikasjon (PWA for felt)"]
    Tester["✓ Automatiske API- og databasetester"]

    Mote2["✓ Oppfølgingsmøte onsdag og endringshåndtering (END-01–03)"]
    Sluttest["▶ Sluttesting, sikkerhet og Checkpoint 4"]
    Pitch["Salgspitch, live demo og sluttleveranse"]

    Org --- Mote1
    Mote1 --- Krav
    Mote1 --- Design

    Design --- DB
    Krav --- UX
    Krav --- Profil
    Krav --- API
    DB --- API

    API --- Web
    UX --- Web
    Profil --- Web
    API --- Mobil
    UX --- Mobil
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

    class Org,Mote1,Krav,Design,DB,UX,Profil,API,Web,Mobil,Tester,Mote2 done;
    class Sluttest front;
    class Pitch todo;
```

---

## Statusoversikt mot prosjektleveranser

| Leveranse (oppgave side 35) | Innhold | Plassering | Status |
| :--- | :--- | :--- | :--- |
| Prosjektdokumentasjon | Organisering, ansvarsfordeling, fremdrift, rutiner | `docs/00-prosjektorganisering.md`, `docs/progress.md` | Etablert |
| Kundedokumentasjon | Spørsmålsguide + referat fra kundemøte 1 og 2 (`END-01`–`END-03`) | `docs/01-kundemote.md`, `docs/05-oppfolgingsmote.md` | Møte 1 & 2 ferdig |
| Kravspesifikasjon | Prioriterte krav (MoSCoW) og akseptansekriterier | `docs/02-kravspesifikasjon.md` | Ferdig (v1.2) |
| Systemdokumentasjon | Arkitektur, teknologivalg, 9-tabells 3NF ER-modell, sikkerhet og UU | `docs/03-systemdokumentasjon.md` | Ferdig (v1.2) |
| Database | ER-diagram, SQL-skript og fiktive testdata (`V1`–`V7`) | `database/`, `src/main/resources/db/migration/` | Ferdig (PostgreSQL 17, 9 tabeller 3NF) |
| API-dokumentasjon | Endepunkter, payloads, vedlegg, inspeksjonsoppdrag og feilhåndtering | `docs/04-api-dokumentasjon.md` | Ferdig (v1.2) |
| Kildekode | Backend/API, Vaadin Web og Mobil-PWA (`/felt/`) inkl. `END-01`–`END-03` | `src/main/java/no/nordicbit/railtrack/`, `src/main/resources/static/felt/` | v1.2 implementert og testet |
| Testdokumentasjon | Testtilfeller (`TC-01`–`TC-16`), forventet/faktisk resultat | `docs/06-testdokumentasjon.md` | Verifisert (15/15 PASS) |
| README | Installasjon, oppstart, arkitektur- og testguide | `README.md` | Oppdateres for v1.2 |
| Presentasjon | Salgspitch og live demonstrasjon (15 min) | `docs/07-salgspitch.*` | Neste (torsdag) |

## Statusoversikt mot vurderingsgrunnlag (oppgave side 38)

| Vurderingsområde | Vekt (forslag) | Status |
| :--- | :---: | :--- |
| Webutvikling | 20 % | MVP v1.0 ferdig (Vaadin 25, Bane NOR fargeprofil, WCAG AA) |
| Apputvikling | 20 % | MVP v1.0 ferdig (Mobil-PWA `/felt/` mot felles REST API) |
| Datastrukturer og databaser | 20 % | MVP v1.0 ferdig (PostgreSQL 17, 3NF, Flyway, parameterisert SQL) |
| Systemintegrasjon og sikkerhet | 15 % | MVP v1.0 ferdig (BCrypt, sesjonsautentisering, RBAC, SQLi-vern) |
| Kundedialog og prosjektprosess | 10 % | Møte 1 dokumentert; klar for oppfølgingsmøte onsdag |
| Testing og dokumentasjon | 10 % | 12/12 automatiserte tester grønne; API-, brukerreise- og møtedok klar |
| Salgspitch og demonstrasjon | 5 % | Planlagt torsdag etter endringshåndtering |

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
- **15:10** — Bygget og verifisert komplett vertikal **MVP v1.0** (`KI-006`):
  - **PostgreSQL 17 + Flyway (`#4`):** `compose.yaml`, `.env.example`, `V1__init_schema.sql`, `V2__seed_data.sql` (speilet i `database/`), 6 tabeller i 3NF og 100 % fiktive data for Område 1–3 og 6 roller.
  - **Backend + REST API + Sikkerhet (`#5`):** Java 25 / Spring Boot 4.1.1, parameterisert `JdbcClient`, sentral `TilgangsKontroll` (RBAC), dyp `AvvikService` (validering, duplikatsjekk, lovlige statusoverganger, myk arkivering, uforanderlig historikk, SQL `GROUP BY`-statistikk) og REST-endepunkter under `/api/*`.
  - **Webapplikasjon (`#6`):** Vaadin 25.2.8 (`/web/*`) med Bane NORs fargeprofil (`styles.css`), `LoginView`, `MainLayout`, `AvvikOversiktView` (søk/filter/sortering, opprett med live duplikatvarsel, detaljdialog med vurderinger og historikk) og `LedelseDashboardView` (`/web/ledelse`).
  - **Mobil-PWA (`#7`):** Frittstående mobilklient under `/felt/` (`index.html`, `felt.css`, `felt.js`, `manifest.webmanifest`, `sw.js`) koblet til felles `/api/*`.
  - **Testing & dokumentasjon (`#9`):** 10/10 automatiserte JUnit 5 + Testcontainers (PostgreSQL 17) + MockMvc-tester bestått (`./mvnw test`), live smoke-test mot kjørende server verifisert, samt `docs/04-api-dokumentasjon.md`, `docs/06-testdokumentasjon.md` og oppdatert `README.md`.
- **15:20** — Gjennomførte **Checkpoint 3** (uavhengig skrivebeskyttet `claude`, `KI-007`): `PASS WITH MINOR FIXES` (ingen hemmeligheter, maskinstier, ekte data eller `_Avoid_`-lekkasjer). Rettet samtlige 7 funn umiddelbart:
  - Synkroniserte all `FR-*`/`NFR-*`/`BR-*`-sporing i `docs/04-api-dokumentasjon.md` og `docs/06-testdokumentasjon.md` nøyaktig mot `docs/02-kravspesifikasjon.md`
  - La inn sesjons-ID-rotasjon (`changeSessionId()`) og enhetlig `AuthenticationException`-håndtering (`401`) i `AuthRestController`
  - Dokumenterte CSRF-avveining og JSON-kodeverksformat eksplisitt i `SecurityConfiguration` og `docs/04-api-dokumentasjon.md`
  - La til maks lengdevalidering (255 tegn) for `vedleggRef` og `kommentar` i `AvvikService` (`NFR-2`)
  - La til PostgreSQL-trigger (`V3__historikk_immutability_trigger.sql` + `database/schema.sql`) som håndhever uforanderlighet på `avvik_historikk` direkte i databasen (`FR-7`)
  - Utvidet testsuiten med `TC-12` (11/11 grønne tester).

### 2026-12-02 (Onsdag — Samlingsdag 3)
- **07:56** — Gjennomgikk brukeropplevelsen på tvers av alle 6 demokontoer og avdekket manglende rolletilpasning (alle roller landet på identisk tabellvisning). Utarbeidet komplett sett med brukerreiser (`UJ-01`–`UJ-06`) i `docs/02b-brukerreiser.md` med tydelig skille mellom signal og støy per rolle, stedshistorikk for felt og styrings-/trendfokus for ledelse, samt konkret beslutningsgrunnlag (Modell A vs. Modell B) for oppfølgingsmøtet.
- **08:50** — Gjennomførte multiagent-sparring (`claude` + `copilot`, `KI-008`), logget `AVV-005` (manglende feltinnsikt — kun ledelse i møte 1), oppdaterte `docs/05-oppfolgingsmote.md` etter fagskolens mal (`Del B`), og implementerte rolletilpassede arbeidsflater for alle 6 roller:
  - **Felttekniker (`UJ-01`):** Fjernet rått vedleggsfelt fra v1-skjema; innførte serverside dataminimering i `AvvikService` (ser kun egne oppdrag/innmeldinger på `GET /api/avvik`), stedsforslag per område (`stederPerOmrade`), skille mellom *Mulig duplikat* og *Relatert sted* i duplikatvarselet, samt delt visning *Tildelt meg — oppdrag å utføre* / *Mine øvrige innmeldte* i `/felt/`.
  - **Driftskoordinator / mellomledelse (`UJ-02`):** Klikkbar triage- og oppdragsstripe (*Ikke tildelt*, *Kritiske åpne*, *Til kontroll — klar for lukking*, *Alle åpne*).
  - **Fagspesialister (`UJ-03`–`UJ-05`):** Rolletilpassede startfiltre (Geolog → *Grunnforhold og ras*, Kvalitetsingeniør → *Til kontroll*, Feltingeniør → åpne tekniske avvik) med valgfri bryter til full liste.
  - **Ledelse (`UJ-06`):** Rutes direkte til `/web/ledelse` ved innlogging, utvidet med 4 KPI-kort, 7-dagers tidsserie (`trendSiste7Dager` i PostgreSQL) og valgfri skrivebeskyttet nedboring.
  - Utvidet `RailTrackIntegrationTest` med `TC-13` (12/12 grønne tester).
- **10:18** — Formaliserte systematisk sporbarhet for morgenens rolletilpasning (ingen «fri justering» uten kravkobling): registrerte `ADR-006` i `docs/decisions.md`, versjonerte `docs/02-kravspesifikasjon.md` til **v1.1** med eksplisitt endringslogg (`v1.0` kundemøte 1 → `v1.1` egen UX-/dataminimeringsjustering til bekreftelse i møte 2 → `v1.2` reservert for `END-*`), utvidet `docs/02b-brukerreiser.md` med 3 brukerflytdiagrammer (helhet, felt, kontor/ledelse) og rendret PNG-er i `backlog/`.
- **11:25** — Gjennomførte multiagent-triagering (`claude`, `copilot`, `agy`, `KI-009`) på domene-use-cases for ledelse/koordinering (`UC-L1`–`UC-L4`), rettet eierskapsformuleringen i `ADR-006` og bygget om grensesnittet bort fra databasevisning:
  - **`/web/ledelse` (Situasjonsbilde):** Erstattet rå tabeller og nakne tall med kontekst-KPI-er, *Krever oppmerksomhet nå*-kort, inline **SVG-trendgraf** (7 dager innmeldte vs. lukkede + konklusjon), **stablet horisontal stolpegraf** per område (Område 1–3 × alvorlighet) og **6-stegs flaskehalsoversikt** (statusløp).
  - **`/web/` (Arbeidsflate):** Skjulte 5 database-dropdowns bak sammenleggbar *Flere filtre og sortering*, fjernet teknisk ID-støy, la inn relative tider (*«6 t siden»*) og sammenleggbar historikk i detaljdialogen.
  - Rendret domene-use-case-diagrammet (`backlog/usecase-ledelse-orden.png`) og verifiserte 12/12 grønne tester (`./mvnw test`).

- **14:48** — Gjennomførte **Oppfølgingsmøte 2** med kunde (bekreftet at løsningen traff blink, godkjente fagkategorier og ledelsesvisning, avklarte at hele systemet er beskrevet uten ad-hoc-lokasjon og at prosjektet fortsetter etter uke 49) og implementerte alle tre vedtatte endringsbestillinger (`END-01`–`END-03`) i henhold til **Regel 10** (ledende dokumenter og diagrammer oppdatert først):
  - **Ledende dokumenter & diagrammer:** Oppdaterte `CONTEXT.md`, `docs/05-oppfolgingsmote.md`, `docs/02-kravspesifikasjon.md` (v1.2), `docs/02b-brukerreiser.md` (v1.2), `docs/03-systemdokumentasjon.md` (9 tabeller i 3NF), `docs/decisions.md` (`ADR-007`) og lukket `AVV-005` i `docs/deviations.md`.
  - **Database (`V7` + `database/schema.sql`):** La til `komponenter` (15 komponenter på tvers av Område 1–3 × 5 kategorier), `inspeksjonsoppdrag` (4 beskrevne oppdrag) og `avvik_vedlegg` (3 syntetiske PNG/PDF-vedlegg), samt `komponent_id`, `inspeksjonsoppdrag_id` og `oppdragsbeskrivelse` på `avvik`.
  - **Backend & sikkerhet:** Nye `InspeksjonsoppdragRepository` og `VedleggRepository`, MIME-hviteliste + magic-bytes-validering + sanitert filnavn + `X-Content-Type-Options: nosniff` (`END-01`), komponentbasert arv og eksakt duplikatkontroll (`END-02`), samt serverside valideringsvern som hindrer tildeling til `FELTTEKNIKER` uten `oppdragsbeskrivelse` (`END-03`).
  - **Mobil-PWA (`/felt/`) & Vaadin Web (`/web/`):** `/felt/` starter nå i **«Mine oppdrag»** (beskrevne inspeksjons- og utbedringsoppdrag) + komponentregister og vedleggsopplasting/-visning (`sw.js` v4); `/web/` utvidet med inspeksjonsoppdrag-dialog, komponentvelger, påkrevd oppdragsbeskrivelse og Vaadin 25 `Upload`.
  - **Verifisering:** 15/15 integrasjonstester grønne (`./mvnw test`, inkl. `TC-14`, `TC-15`, `TC-16`) med 0 kompilatoradvarsler. Oppdaterte `docs/04-api-dokumentasjon.md` og `docs/06-testdokumentasjon.md`.

---

## Neste steg
1. Visuell kontroll i nettleser av både Mobil-PWA (`/felt/`) og Vaadin Web (`/web/`) etter `V7` (og ta skjermbilder som reserve til torsdagens demo).
2. Legge til prosjektets tilpassede Java/Vaadin/PostgreSQL-skill i `.agents/skills/` og oppdatere `README.md` + `docs/ki-logg.md`.
3. Utarbeide salgspitch og 15-min demo-manus (`docs/07-salgspitch.md`) etter fagskolens 7-delte mal, og gjennomføre **Checkpoint 4** (uavhengig kryssmodell-revisjon med `claude` + `public-repo-security`).
