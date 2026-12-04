# NordicBit Consulting — RailTrack (Bane NOR)

**Konsulentselskap:** NordicBit Consulting  
**Oppdragsgiver:** Bane NOR *(fiktivt kundeoppdrag — driftsavdeling, 45 ansatte på Område 1, 2 og 3)*  
**Løsning:** **RailTrack** — Digitalt system for teknisk avvikshåndtering  
**Fag:** Programvareutvikling 2 — Samlingsuke 49 (30. november – 4. desember 2026), Fagskolen i Viken  
**Repository:** [github.com/vardaasen/NordicBit-Consulting](https://github.com/vardaasen/NordicBit-Consulting)

> **Merk om data:** Alle data, brukere, komponenter, lokasjoner og avvik i dette prosjektet er 100 % fiktive (`@railtrack.example`, RFC 2606) og brukes kun til utdannings- og demonstrasjonsformål.

---

## Prosjektstatus (v2.0)

**RailTrack v2.0** (rent domenebasert nybygg, med tidligere prototype trygt tagget som `prototype-v1.2`) er ferdig bygget og verifisert:

- **Webutvikling (`01TD01C`):** Vaadin 25.3.7 Flow (`/web/*`) med splittet Bane NOR driftsportal på innlogging, **interaktivt Banekart** (lokalt vendoret Leaflet 1.9.4 over **OpenStreetMap** som standard + **Kartverket NLOD** i lagvelger, med tydelige områdegrenser for Område 1–3) som hovedflate for Driftskoordinator med 15 kartfestede anleggskomponenter, ett-klikks veksling til **5-kolonners Flyttavle** og **sorterbar tabell**, **side-ved-side detaljpanel** med **Hurtigtildeling + 3-stegs instruksjonsveileder**, `Navn (Stilling)` overalt, `✓ Godkjent av kvalitet`-merking, egen visning for **Inspeksjonsoppdrag** (`/web/inspeksjoner`), bilde-/PDF-vedlegg (`END-01`) og ledelsesoversikt (`/web/ledelse`) med koblet Banekart, horisontalt **arbeidsflyt-veikart** (liggetid/flaskehals), **3×3 risikomatrise** og interaktiv 12-måneders sesong × fagkategori-graf.
- **Apputvikling (`01TD01D`):** Frittstående, modulær **Mobil-PWA** (`/felt/`) mot samme REST API (`/api/*`) og sesjon, bygget rundt koordinatorstyrt **Fokuskort (`WIP = 1` visningsregel)** med kompakt **OpenStreetMap-minikart**, km-posisjon og 1-klikks navigasjon, eksplisitt *«Start utbedring» → «Dokumenter utført og send til kontroll»*, sammenleggbar *Neste i køen*, 3×3 risikomatrise ved innmelding og låst oppdragsflyt for `Felttekniker` (`END-02`, `END-03`, `AVV-007`; øvrige fagroller beholder tilgang til *Komponenter*-fanen).
- **Datastrukturer og databaser (`01TD01E`):** PostgreSQL 17 i 3NF (**9 normaliserte tabeller** via konsoliderte Flyway `V1`+`V2`, uforanderlighetstrigger på `avvik_historikk`), parameterisert SQL (`JdbcClient`), myk arkivering (`ON DELETE RESTRICT`) og **20 automatiserte tester** (`TC-01`–`TC-21`: 3 raske domene-enhetstester + 17 JUnit 5/Testcontainers/MockMvc-integrasjonstester inkl. begge driftsmodeller).
- **Arkitektur & konfigurerbar driftsmodell (`ADR-008`):** Package-by-feature (`avvik`, `inspeksjon`, `komponent`, `vedlegg`, `bruker`, `statistikk`, `felles`, `web`), *Parse, Don't Validate*-verdityper (`KomponentKode`, `Oppdragsbeskrivelse`, `VedleggFil`, `Tildeling`), to målrettede lagringsporter (`VedleggLagring`, `AvvikLager`), og konfigurerbar driftsmodell (`RAILTRACK_DRIFTSMODELL`, implementert som `EnumMap`-matrise i `TilgangsKontroll`) som lar Bane NOR velge mellom `KOORDINATOR_STYRT` (anbefalt standard) og `FELTINGENIOR_UTVIDET` uten kodeendring.
- **Sikkerhet og kvalitet:** Native **GitHub Actions CI/Security** ([`.github/workflows/ci-security.yml`](./.github/workflows/ci-security.yml)) er konfigurert for **Maven-tester, Trivy (0 CVE lokalt), Semgrep SAST (0 funn lokalt) og Gitleaks (0 lekkasjer lokalt)** ved push og Pull Request, supplert med **Dependabot** og uavhengige kryssmodell-revisjoner (`Checkpoint 1`–`4`).

Se [`docs/progress.md`](./docs/progress.md) for fremdriftskart (Hasse-diagram) og tidsstemplet arbeidslogg, og [`docs/00b-begreps-og-kodekart.md`](./docs/00b-begreps-og-kodekart.md) for en enkel norsk leseguide til alle prosjektkoder og fagbegreper.

---

## Installasjon, oppstart og testing

### Forutsetninger
- **Java 25+** (kompilert til Java 25; kjørt lokalt på Temurin OpenJDK 27 og i CI på Java 25; prosjektet bruker vedlagt Maven Wrapper `./mvnw`)
- **Docker** (Docker Desktop / OrbStack) for PostgreSQL 17 og Testcontainers

### 1. Start ren database (PostgreSQL 17)
```bash
docker compose down -v && docker compose up -d
```
*(Kopier eventuelt [`.env.example`](./.env.example) til `.env` for lokale parametere.)*

### 2. Start RailTrack (Backend + REST API + Vaadin Web + Mobil-PWA)
```bash
./mvnw spring-boot:run
```
For å starte med utvidet feltingeniør-fullmakt (Scenario B i `ADR-008`):
```bash
RAILTRACK_DRIFTSMODELL=FELTINGENIOR_UTVIDET ./mvnw spring-boot:run
```
Flyway kjører automatisk `V1__init_schema.sql` og `V2__seed_data.sql` og oppretter 9 tabeller i 3NF samt syntetiske demodata (15 komponenter, 4 inspeksjonsoppdrag, 58 avvik og 3 vedlegg).

- **Webapplikasjon (Vaadin — Banekart / Flyttavle / Fagkø):** [http://localhost:8080/web/](http://localhost:8080/web/)
- **Inspeksjonsoppdrag (Web):** [http://localhost:8080/web/inspeksjoner](http://localhost:8080/web/inspeksjoner)
- **Ledelsesoversikt (Web):** [http://localhost:8080/web/ledelse](http://localhost:8080/web/ledelse)
- **Mobil-PWA for felt (`WIP = 1` Fokuskort):** [http://localhost:8080/felt/](http://localhost:8080/felt/)
- **REST API:** `http://localhost:8080/api/*` (se [`docs/04-api-dokumentasjon.md`](./docs/04-api-dokumentasjon.md))

### 3. Kjør alle automatiserte tester
```bash
./mvnw clean test
```
Kjører `DomeneEnhetsTest` (`TC-17`–`TC-19`, Spring-frie verdityper og begge driftsmodeller), `RailTrackIntegrationTest` (`TC-01`–`TC-16`, `TC-20`) og `DriftsmodellUtvidetIntegrationTest` (`TC-21`, utvidet feltingeniør-modell) mot isolert PostgreSQL 17 via Testcontainers.

### Syntetiske demokontoer (passord for alle: `railtrack2026` — kun lokalt demomiljø)
| Rolle | E-postadresse |
| :--- | :--- |
| Driftskoordinator | `koordinator@railtrack.example` |
| Felttekniker | `felttekniker@railtrack.example` |
| Feltingeniør | `feltingenior@railtrack.example` |
| Geolog | `geolog@railtrack.example` |
| Kvalitetsingeniør | `kvalitet@railtrack.example` |
| Ledelse | `ledelse@railtrack.example` |

---

## Leveranseoversikt

| Leveranse | Plassering | Status |
| :--- | :--- | :--- |
| Samlet prosjektrapport (kap. 01–12, 4 diagrammer + A4-PDF) | [`docs/prosjektrapport.md`](./docs/prosjektrapport.md), [`docs/figurer/`](./docs/figurer/) & [`docs/RailTrack-Prosjektrapport.pdf`](./docs/RailTrack-Prosjektrapport.pdf) | Ferdig (v2.0) |
| Prosjektdokumentasjon (organisering, roller, fremdrift) | [`docs/00-prosjektorganisering.md`](./docs/00-prosjektorganisering.md) & [`docs/progress.md`](./docs/progress.md) | Etablert |
| Begreps- og kodekart (leseguide til rapport og pitch) | [`docs/00b-begreps-og-kodekart.md`](./docs/00b-begreps-og-kodekart.md) | Ferdig |
| Kundedokumentasjon (referat, Hasse-diagram & `BR-*`) | [`docs/01-kundemote.md`](./docs/01-kundemote.md) & [`docs/05-oppfolgingsmote.md`](./docs/05-oppfolgingsmote.md) | Møte 1 & 2 ferdig |
| Kravspesifikasjon (MoSCoW, `FR`/`NFR`, `BH-*` & `UJ-*`) | [`docs/02-kravspesifikasjon.md`](./docs/02-kravspesifikasjon.md) & [`docs/02b-brukerreiser.md`](./docs/02b-brukerreiser.md) | Ferdig (v2.0) |
| Systemdokumentasjon (package-by-feature, 9-tabells ER-modell, RBAC, UU) | [`docs/03-systemdokumentasjon.md`](./docs/03-systemdokumentasjon.md) | Ferdig (v2.0) |
| API-dokumentasjon (endepunkter, vedlegg, oppdrag & `Driftsmodell`) | [`docs/04-api-dokumentasjon.md`](./docs/04-api-dokumentasjon.md) | Ferdig (v2.0) |
| Oppfølgingsmøte & endringshåndtering (`END-01`–`END-03`) | [`docs/05-oppfolgingsmote.md`](./docs/05-oppfolgingsmote.md) | Gjennomført & vedtatt |
| Testdokumentasjon (`TC-01`–`TC-21` & resultater) | [`docs/06-testdokumentasjon.md`](./docs/06-testdokumentasjon.md) | Verifisert (20/20 PASS) |
| Database (SQL-skjema, seed & Flyway `V1`+`V2`) | [`database/`](./database/) & [`src/main/resources/db/migration/`](./src/main/resources/db/migration/) | Ferdig (9 tabeller 3NF, PostgreSQL 17) |
| Kildekode (Backend/API, Vaadin Web, Mobil-PWA, Tester) | [`src/main/java/no/nordicbit/railtrack/`](./src/main/java/no/nordicbit/railtrack/) & [`src/main/resources/static/felt/`](./src/main/resources/static/felt/) | v2.0 ferdig |
| Presentasjon (Salgspitch & 2-skjerms HTML-presentasjon) | [`docs/07-salgspitch.md`](./docs/07-salgspitch.md) & [`docs/RailTrack-Salgspitch.html`](./docs/RailTrack-Salgspitch.html) | Ferdig & ryddet |

### Støttedokumenter, agentisk metode og sporbarhetslogger
- [`AGENTS.md`](./AGENTS.md) — Invarianter, prosessregler (inkl. Stopp-port) og sporbarhetsstandard (`BR`, `FR/NFR`, `END`, `TC`, `ADR`, `AVV`, `KI`)
- [`CONTEXT.md`](./CONTEXT.md) — Domeneordliste for RailTrack / Bane NOR
- [`docs/agentisk-metode.md`](./docs/agentisk-metode.md) & [`.agents/skills/`](./.agents/skills/) — Agentisk arbeidsmetode, portable skills og kryssmodell-kvalitetssikring (`agy`, `claude`, `copilot`)
- [`docs/decisions.md`](./docs/decisions.md) — Arkitektur- og prosessbeslutninger (`ADR-*`)
- [`docs/deviations.md`](./docs/deviations.md) — Avviks- og risikologg (`AVV-*`)
- [`docs/ki-logg.md`](./docs/ki-logg.md) — Dokumentert bruk av kunstig intelligens (`KI-*`)
- [`docs/refleksjonslogg.md`](./docs/refleksjonslogg.md) — Kort individuell refleksjon etter fagskolens mal
