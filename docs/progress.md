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
    CleanV2["✓ Rent domenenybygg v2.0 (Lean UX, Driftsmodell, 20/20 tester)"]
    Sluttest["✓ Checkpoint 4, Trivy/Semgrep/Gitleaks & PR klar"]
    Pitch["✓ Salgspitch, live-demo, fagsamtale & sluttinnlevering"]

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

    Mote2 --- CleanV2
    CleanV2 --- Sluttest
    Sluttest --- Pitch

    classDef done fill:#E6F4EA,stroke:#137333,color:#0D652D,stroke-width:2px;
    classDef front fill:#E8F2FC,stroke:#005EB8,color:#142B49,stroke-width:2px;
    classDef todo fill:#FFFFFF,stroke:#9AA0A6,color:#202B38;

    class Org,Mote1,Krav,Design,DB,UX,Profil,API,Web,Mobil,Tester,Mote2,CleanV2,Sluttest,Pitch done;
```

---

## Statusoversikt mot prosjektleveranser

| Leveranse (oppgave side 35) | Innhold | Plassering | Status |
| :--- | :--- | :--- | :--- |
| Prosjektdokumentasjon | Organisering, ansvarsfordeling, fremdrift, rutiner og kodekart | `docs/00-prosjektorganisering.md`, `docs/00b-begreps-og-kodekart.md`, `docs/progress.md` | Etablert |
| Kundedokumentasjon | Spørsmålsguide + referat fra kundemøte 1 og 2 (`END-01`–`END-03`) | `docs/01-kundemote.md`, `docs/05-oppfolgingsmote.md` | Møte 1 & 2 ferdig |
| Kravspesifikasjon | Prioriterte krav (MoSCoW) og akseptansekriterier + brukerreiser | `docs/02-kravspesifikasjon.md`, `docs/02b-brukerreiser.md` | Ferdig (v2.0) |
| Systemdokumentasjon | Package-by-feature, 9-tabells 3NF ER-modell, `Driftsmodell`, sikkerhet og UU | `docs/03-systemdokumentasjon.md` | Ferdig (v2.0) |
| Database | ER-diagram, konsolidert `V1`+`V2` og fiktive testdata | `database/`, `src/main/resources/db/migration/` | Ferdig (PostgreSQL 17, 9 tabeller 3NF) |
| API-dokumentasjon | Endepunkter, payloads, vedlegg, inspeksjonsoppdrag og `Driftsmodell` | `docs/04-api-dokumentasjon.md` | Ferdig (v2.0) |
| Kildekode | Rent v2.0-nybygg (Backend/API, Vaadin Flyttavle, Mobil-PWA `WIP = 1`) | `src/main/java/no/nordicbit/railtrack/`, `src/main/resources/static/felt/` | v2.0 implementert og testet |
| Testdokumentasjon | Testtilfeller (`TC-01`–`TC-21`), forventet/faktisk resultat | `docs/06-testdokumentasjon.md` | Verifisert (20/20 PASS) |
| README | Installasjon, oppstart, `RAILTRACK_DRIFTSMODELL` og testguide | `README.md` | Oppdatert for v2.0 |
| Presentasjon | Salgspitch og live demonstrasjon (15 min, uten intern sjargong) | `docs/07-salgspitch.md` | Ferdig manus |

## Statusoversikt mot vurderingsgrunnlag (oppgave side 38)

| Vurderingsområde | Vekt (forslag) | Status |
| :--- | :---: | :--- |
| Webutvikling | 20 % | v2.0 ferdig (Vaadin 25, Banekart, 5-kolonners Flyttavle + side-ved-side detaljpanel, `/web/inspeksjoner`, `/web/ledelse`, Bane NOR fargeprofil; kjente UU-/typografiavvik dokumentert i `06-testdokumentasjon.md`) |
| Apputvikling | 20 % | v2.0 ferdig (Modulær Mobil-PWA `/felt/` med koordinatorstyrt `WIP = 1` Fokuskort og låst feltflyt) |
| Datastrukturer og databaser | 20 % | v2.0 ferdig (PostgreSQL 17, 9 tabeller 3NF, konsolidert `V1`+`V2`, immutability-trigger, parameterisert SQL) |
| Systemintegrasjon og sikkerhet | 15 % | v2.0 ferdig (BCrypt, sesjonsrotasjon, konfigurerbar `Driftsmodell` RBAC, magic-bytes filvalidering, SQLi-vern, GitHub Actions CI/Security med Trivy/Semgrep/Gitleaks) |
| Kundedialog og prosjektprosess | 10 % | Møte 1 og 2 dokumentert (`BR-1`–`BR-8`, `END-01`–`END-03`), tydelig faseovergang Prototype (`prototype-v1.2`) → Rent nybygg v2.0 |
| Testing og dokumentasjon | 10 % | 20/20 automatiserte tester grønne (`TC-01`–`TC-21`, inkl. 6-rolle `AvvikOversiktView` + `LedelseDashboardView`), begreps- og kodekart, oppdatert API-, system- og testdok |
| Salgspitch og demonstrasjon | 5 % | 7-delt salgspitch-manus og 15-min demoplan klar i `docs/07-salgspitch.md` |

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
  - **Verifisering:** 15/15 integrasjonstester grønne (`./mvnw test`, inkl. `TC-14`, `TC-15`, `TC-16`) med 0 kompilatoradvarsler. Tagget som sikker demo-reserve **`prototype-v1.2`** (`655e950`) på `main`.

### 2026-12-03 (Torsdag — Samlingsdag 4: Rent domenenybygg v2.0 & Salgspitch)
- **02:15** — Besluttet faseovergang fra **Fase 1 (Prototype `prototype-v1.2` på `main`)** til **Fase 2 (Rent grøntfelt-nybygg `v2.0` på gren `feat/clean-v2`)** etter strukturert UX- og arkitektur-grilling (`ADR-008`, `AVV-006`). Oppgraderte prosjektets kuraterte skill-sett i `.agents/skills/` med `grill-with-docs`, `research`, `diagnosing-bugs`, `improve-codebase-architecture` og `java-ddd-vaadin`, og vurderte ekstern PR-skanning (senere erstattet av native GitHub Actions CI/Security).
- **03:15** — Fullførte uavhengig designtriagering med både `claude` og `copilot` (`KI-011`, dom: `GO WITH ADJUSTMENTS`), opprettet leseguiden [`docs/00b-begreps-og-kodekart.md`](./00b-begreps-og-kodekart.md), oppdaterte ledende dokumenter (`CONTEXT.md`, `docs/02b-brukerreiser.md`, `docs/03-systemdokumentasjon.md`, `docs/decisions.md` inkl. konfigurerbar `Driftsmodell` Strategy Pattern) og rendret 7 høyoppløselige arkitektur- og brukerflyt-PNG-er.
- **05:15** — Gjennomførte komplett rent nybygg v2.0 på `feat/clean-v2`:
  - **Database:** Konsoliderte `V1`–`V7` til ren `V1__init_schema.sql` (9 tabeller i 3NF + immutability-trigger) og `V2__seed_data.sql` (speilet i `database/`), verifisert mot frisk PostgreSQL 17 Docker-container.
  - **Backend (package-by-feature):** 8 rene feature-pakker (`avvik`, `inspeksjon`, `komponent`, `vedlegg`, `bruker`, `statistikk`, `felles`, `web`), verdityper (*Parse, Don't Validate*: `KomponentKode`, `Oppdragsbeskrivelse`, `VedleggFil`, `Tildeling`), 2 tydelige porter (`VedleggLagring`, `AvvikLager`) og Strategy Pattern `Driftsmodell` (`KOORDINATOR_STYRT` vs. `FELTINGENIOR_UTVIDET`).
  - **Vaadin 25 Web (`/web/`):** 5-kolonners **Flyttavle** ↔ **sorterbar tabell** + **side-ved-side `AvvikDetaljPanel`** (uten blokkerende modaler), `✓ Godkjent av kvalitet`-merking, dedikert `/web/inspeksjoner` og kunde-godkjent 12-mnd sesonggraf i `/web/ledelse` (`SesongGrafKomponent`).
  - **Mobil-PWA (`/felt/`):** Modulære ES-moduler (`api.js`, `fokuskort.js`, `komponentView.js`, `felt.js`, `sw.js` v5) rundt koordinatorstyrt **Fokuskort (`WIP = 1` visningsregel)** med deterministisk prioritering, eksplisitt *«Start utbedring» → «Dokumenter utført og send til kontroll»* og sammenleggbar *Neste i køen*.
  - **Verifisering:** **19 av 19 tester bestått** (`./mvnw clean test` — 0 advarsler, 9,7 s: `DomeneEnhetsTest` `TC-17`–`TC-19` + `RailTrackIntegrationTest` `TC-01`–`TC-16`, `TC-20`), live HTTP smoke-test mot fersk Docker-database (`200 OK` på alle endepunkter) og `node --check` bestått på alle ES-moduler.
- **05:20** — Oppdaterte synkronisert dokumentasjon (`docs/04-api-dokumentasjon.md`, `docs/06-testdokumentasjon.md`, `README.md`, `.env.example`) og utarbeidet komplett 7-delt salgspitch- og demo-manus i [`docs/07-salgspitch.md`](./07-salgspitch.md).
- **05:29** — Oppgraderte avhengigheter (`Spring Boot 4.2.0`, `Vaadin 25.3.7`, `Tomcat 11.0.27`, `PostgreSQL JDBC 42.7.15`, `jsoup 1.23.2`), satte opp gratis GitHub Actions CI/sikkerhets-pipeline (`.github/workflows/ci-security.yml`: **Maven-tester + Trivy + Semgrep + Gitleaks**) og `.github/dependabot.yml` (lokalt verifisert: **0 Trivy CVE**, **0 Semgrep-funn**, **0 Gitleaks-lekkasjer**). Gjennomførte uavhengig **Checkpoint 4** (`claude`, `KI-012`, `PASS WITH MINOR FIXES`) og utbedret samtlige prioriterte funn (`S1`–`S6`, `S8`, `K1`–`K8`): serverside rollekontroll på `Vurderingstype` + `KVALITETSINGENIOR`-join i `godkjentAvKvalitet`, IDOR-vern `krevInnsyn` for `FELTTEKNIKER`, ekte kompakte konstruktører i `Tildeling`/`VedleggFil`, synkronisert `api.js`, `400`-håndtering og logging i `ApiExceptionHandler`, rettet komponentkode `BRU-318` i `docs/07-salgspitch.md`, og ny ende-til-ende integrasjonstest `TC-21` for `FELTINGENIOR_UTVIDET` (**20/20 grønne tester** på 12,7 s).

- **09:02** — Løftet brukeropplevelsen i `/web/` fra generisk tabelluttrykk til domenenær jernbanedrift:
  - **Banekart (`BanekartKomponent` + `railtrack-map.js` + lokalt vendoret Leaflet 1.9.4):** Utvidet `komponenter` med `breddegrad`, `lengdegrad` og `km_posisjon` for samtlige 15 syntetiske anleggskomponenter langs Område 1 (Øst), Område 2 (Sør-Vest/Fjell) og Område 3 (Nord). Driftskoordinator lander nå rett i et interaktivt **Banekart** over **Kartverket gråtone (NLOD) + OpenRailwayMap sporlag**, med pulserende røde kritiske markører, friske grønne komponenter, område-zoom, komponent-fokuspanel og ett-klikks veksling mellom **Banekart | Flyttavle | Tabell**.
  - **Ny splittet `LoginView`:** Erstattet prototype-skjermen med en profesjonell Bane NOR driftsportal (venstre navy profilpanel med stilisert SVG-banekorridor, høyre rent innloggingskort med sammenleggbar 1-klikks rolle-velger for demo).
  - **Verifisering:** 63 Java-filer kompilert med 0 advarsler, **20/20 tester PASS** (inkl. `breddegrad`/`lengdegrad`/`kmPosisjon` og `/vendor/leaflet/leaflet.js` i `TC-15`), `node --check` OK og frisk Docker PostgreSQL-database resatt.
- **11:23** — Gjennomførte avsluttende UX-polering og feilretting på `feat/clean-v2` (`1310cf1`, `e734f61`, `444d88e`):
  - **Kartflis & visuell kontroll:** Byttet kartstandard til **Kartverket Topografisk (NLOD)** + Gråtone (fjernet `403` OpenRailwayMap), fikset `opplastetAvNavn` i PWA og `setWidthFull()` i `AvvikOversiktView`.
  - **Lavfriksjons koordinatorflyt:** Gult `!`-utropstegn på utildelte kartmarkører, **Hurtigtildeling** med deterministisk **3-stegs instruksjonsdiagram (`Handling → Komponent → Dokumentasjon`)** og 1-klikks malknapper øverst i detaljpanelet, 1-klikks `+ Send på inspeksjon`, live **Driftsmodell-velger** i sidemenyen, og utildelt avvik (`avvik #5` / `SIK-107`) også i Område 1 slik at alle 3 områder har utildelte oppdrag.
  - **Geolog/Kvalitetsingeniør krasjfiks:** Fikset `ComboBox`-initialisering i `AvvikOversiktView` før `initRolleStandard(...)` + regresjonstest for samtlige 6 roller.
  - **Felt-minikart i Mobil-PWA (`/felt/`):** Kompakt Kartverket Topografisk minikart + `km`-posisjon og 1-klikks «Åpne i kart ↗» inne i både utbedrings- og inspeksjons-Fokuskortet (`sw.js` v6).
  - **Koblet Banekart + Område-filtrering i `/web/ledelse`:** Interaktivt Banekart koblet mot områdestolpediagrammet (Område 1–3) og 5-stegs flytlinje (klikk på område eller komponent filtrerer synkront). Verifisert **20/20 tester PASS**, **0 Semgrep-funn**, **0 Gitleaks-funn**.

### 2026-12-04 (Fredag — Fagsamtale, UX-post-mortem & sluttinnlevering)
- **10:05** — Gjennomførte grundig post-mortem etter torsdagens live-demo og utbedret samtlige fire UX- og feilhåndteringsfunn (`AVV-007`) før endelig innlevering:
  - **Norsk tilgangsfeilside (`TilgangNektetView`):** Erstatter Vaadins engelske `Access is denied`-feil med tydelig rollemelding + 1-klikks «Logg ut og bytt bruker →» og «← Tilbake til din startside».
  - **Låst Felttekniker-flyt (`/felt/`, `sw.js` v10):** Fjernet toppfanen «Komponenter» for `FELTTEKNIKER` og skjulte komponent-dropdown + ekstra komponentramme ved innmelding fra inspeksjonsoppdrag (100 % låst oppdrag).
  - **Fokusert tildelingsmodus for Driftskoordinator (`/web/`):** `! Må tildeles` legger kart og komponentramme til side, kollapser sekundære seksjoner bak `Details`, og viser kategoribasert **faggruppe-guide** (f.eks. *Grunnforhold og ras → Geolog*) med 1-klikks valg.
  - **Beslutningsguide + faner på Ledelsesoversikten (`/web/ledelse`):** Nytt toppkort «Hva bør ledelsen ta stilling til nå?» + 3 fokuserte faner (*Arbeidsflyt & risikomatrise*, *Banekart & driftsområder*, *Sesong & planlegging*).

- **16:55** — **Kontrollert pause-handoff (etter gjennomført fagsamtale):** Prosjektet settes på midlertidig pause på gren `feat/clean-v2` (`cf4667e`, `20/20` tester PASS, `0` Semgrep/Gitleaks-funn, `prototype-v1.2` urørt på `main`) mens kontrollflyt- og styringsverktøyet **`fate-of-man`** etableres i eget repo. Når `fate-of-man` har nådd nivået der den kan styre og verifisere arbeidsflyten, gjenopptas RailTrack herfra.
- **21:07** — **Gjenopptok RailTrack — Punkt 1 (Kontrollflyt & kontraktsynk, `KI-014`):** Krympet `CLAUDE.md` til ren 3-linjers pekerfil, la inn `## Invarianter` (L1, med `CONTEXT.md` urørt på rot) og `Regel 11` (Stopp-port, L2) i `AGENTS.md`, og dokumenterte 5-lags kontrollflyt (`L1`–`L5`, bevisst uten Claude-spesifikke L4-hooks) i `docs/agentisk-metode.md`. Verifisert etter-måling med `fate scan .`: **`0` kontraktsdrift i `CLAUDE.md`**, L1 (`AGENTS.md` + invarianter) og L2 (`Stopp-port`) på plass, L5 `hard_port` via `.github/workflows/ci-security.yml` + `src/test/`.
- **21:38** — **Punkt 2 fullført (Subtraktiv UX-sluttgjennomgang i 4 godkjente steg + `AVV-008`):** Strammet inn `/felt/` (`sw.js` v11, låst `UJ-01`), Driftskoordinator-triage og kontekstuell tildelingsguide i `/web/`, rolletilpassede fagkø-tekster + kvalitetskontrollkort for `Kvalitetsingeniør`, samt fjernet dupliserte diagnose-piller i `/web/ledelse`. Logget `AVV-008` (prosessobservasjoner for innstramming av `fate`). Samtlige 20/20 tester PASS.
- **22:41** — **Kodefrys (Nivå B), refleksjon, opprydding i presentasjon og samlet prosjektrapport (PDF):** Gjennomførte ærlig arkitektur- og UU-triage, synkroniserte dokumentasjonen (`350ab97`), slettet overflødige presentasjonseksporter (`RailTrack-iA-Presenter.md`, `RailTrack-Salgspitch.pptx`), ryddet regianvisninger til rene talepunkter i `07-salgspitch.md` og `RailTrack-Salgspitch.html`, fullførte `docs/refleksjonslogg.md`, og utarbeidet samlet sluttrapport (`docs/prosjektrapport.md` + 5-siders A4-PDF `docs/RailTrack-Prosjektrapport.pdf`).

---

## Pause-handoff (gjenopptakelsespunkt etter `fate-of-man`)
1. **✓ Kontrollflyt & kontraktsynk (ferdig 21:07):** Synket `CLAUDE.md` (ren 3-linjers pekerfil, `0` kontraktsdrift), lagt inn `## Invarianter` (L1) + `Regel 11` (Stopp-port, L2) i `AGENTS.md`, og lagt inn 5-lags kontrollflyt-seksjon i `docs/agentisk-metode.md` + `KI-014` (bevisst uten Claude-spesifikke L4-hooks).
2. **✓ Subtraktiv UX-sluttgjennomgang (ferdig 21:38):** Gjennomført ett godkjent steg av gangen for `/felt/` (`c048c75`), `/web/` tildelingsguide (`1369b57`), fagkøer/kontrollkø (`7b906ea` + `AVV-008`) og `/web/ledelse` (`88c7caa`, `20/20` tester PASS).
3. **✓ Egen refleksjon, presentasjonsopprydding & samlet PDF-rapport (ferdig 22:41):** Utfylt `docs/refleksjonslogg.md`, ryddet `docs/07-salgspitch.md` + `docs/RailTrack-Salgspitch.html`, slettet ubrukte eksportfiler og generert `docs/prosjektrapport.md` + `docs/RailTrack-Prosjektrapport.pdf`.
4. **Endelig leveranse på GitHub:** `gh auth refresh -s workflow` → `git push -u origin feat/clean-v2` → opprette og flette PR mot `main` når GitHub Actions (**Maven 20/20 + Trivy + Semgrep + Gitleaks**) er grønn, og flytte ferdige Kanban-kort.
