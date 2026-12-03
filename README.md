# NordicBit Consulting — RailTrack (Bane NOR)

**Konsulentselskap:** NordicBit Consulting  
**Oppdragsgiver:** Bane NOR *(fiktivt kundeoppdrag — driftsavdeling, 45 ansatte på Område 1, 2 og 3)*  
**Løsning:** **RailTrack** — Digitalt system for teknisk avvikshåndtering  
**Fag:** Programvareutvikling 2 — Samlingsuke 49 (30. november – 4. desember 2026), Fagskolen i Viken  
**Repository:** [github.com/vardaasen/NordicBit-Consulting](https://github.com/vardaasen/NordicBit-Consulting)

> **Merk om data:** Alle data, brukere, lokasjoner og avvik i dette prosjektet er 100 % fiktive (`@railtrack.example`, RFC 2606) og brukes kun til utdannings- og demonstrasjonsformål.

---

## Prosjektstatus

**Versjon v1.2 (etter oppfølgingsmøte 2 og endringsbestillingene `END-01`–`END-03`) er ferdig bygget og verifisert:**
- **Webutvikling (`01TD01C`):** Vaadin 25.2.8 Flow (`/web/*`) med Bane NORs fargeprofil (`#142B49`, `#005EB8`, `#E8F2FC`), WCAG AA-kontrast, triage-stripe, sorterbare kolonner, beskrevne inspeksjonsoppdrag, påkrevd oppdragsbeskrivelse, filopplasting/forhåndsvisning av bilder og PDF (`END-01`), komponentkobling (`END-02`) og interaktiv ledelsesoversikt med 12-måneders sesong × fagkategori (`/web/ledelse`).
- **Apputvikling (`01TD01D`):** Frittstående mobil-PWA (`/felt/`) for feltarbeid mot samme REST API (`/api/*`) og sesjon, som starter i **«Mine oppdrag»** (beskrevne inspeksjons- og utbedringsoppdrag med bilder og dokumenter) + komponentregister med eksakt duplikatvarsel.
- **Datastrukturer og databaser (`01TD01E`):** PostgreSQL 17 i 3NF (**9 normaliserte tabeller** via Flyway `V1`–`V7`, uforanderlighetstrigger på `avvik_historikk`), parameterisert SQL (`JdbcClient`), myk arkivering (`ON DELETE RESTRICT`) og **15 automatiserte integrasjonstester** (`TC-01`–`TC-16`, JUnit 5 + Testcontainers + MockMvc).

Se [`docs/progress.md`](./docs/progress.md) for fremdriftskart (Hasse-diagram) og tidsstemplet arbeidslogg.

---

## Installasjon, oppstart og testing

### Forutsetninger
- **Java 25+** (verifisert med Temurin OpenJDK 27; prosjektet bruker vedlagt Maven Wrapper `./mvnw`)
- **Docker** (Docker Desktop / OrbStack) for PostgreSQL 17 og Testcontainers

### 1. Start databasen (PostgreSQL 17)
```bash
docker compose up -d
```
*(Valgfritt: kopier [`.env.example`](./.env.example) til `.env` dersom du ønsker egne lokale databaseparametre.)*

### 2. Start RailTrack (Backend + REST API + Vaadin Web + Mobil-PWA)
```bash
./mvnw spring-boot:run
```
Flyway kjører automatisk samtlige migreringer (`V1`–`V7`) og oppretter 9 tabeller i 3NF samt syntetiske demodata (15 komponenter, inspeksjonsoppdrag, avvik og vedlegg) ved oppstart.

- **Webapplikasjon (Vaadin):** [http://localhost:8080/web/](http://localhost:8080/web/)
- **Ledelsesoversikt (Web):** [http://localhost:8080/web/ledelse](http://localhost:8080/web/ledelse)
- **Mobil-PWA for felt:** [http://localhost:8080/felt/](http://localhost:8080/felt/)
- **REST API:** `http://localhost:8080/api/*` (se [`docs/04-api-dokumentasjon.md`](./docs/04-api-dokumentasjon.md))

### 3. Kjør alle automatiserte integrasjonstester
```bash
./mvnw test
```
Starter en ren, isolert PostgreSQL 17-container via Testcontainers og verifiserer autentisering, RBAC, validering, SQL-injeksjonsvern, duplikatvarsel, livssyklus, vurderinger, myk arkivering, historikk og statistikk.

### Syntetiske demokontoer (passord for alle: `railtrack2026`)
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
| Prosjektdokumentasjon (organisering, roller, fremdrift) | [`docs/00-prosjektorganisering.md`](./docs/00-prosjektorganisering.md) & [`docs/progress.md`](./docs/progress.md) | Etablert |
| Kundedokumentasjon (referat, Hasse-diagram & `BR-*`) | [`docs/01-kundemote.md`](./docs/01-kundemote.md) | Møte 1 ferdig |
| Kravspesifikasjon (MoSCoW, `FR`/`NFR` & `BH-*`) | [`docs/02-kravspesifikasjon.md`](./docs/02-kravspesifikasjon.md) & [`docs/02b-brukerreiser.md`](./docs/02b-brukerreiser.md) | Ferdig (v1.2 + `UJ-01`–`UJ-06`) |
| Systemdokumentasjon (arkitektur, 9-tabells ER-modell, RBAC, UU) | [`docs/03-systemdokumentasjon.md`](./docs/03-systemdokumentasjon.md) | Ferdig (v1.2) |
| API-dokumentasjon (endepunkter, vedlegg, oppdrag & feilhåndtering) | [`docs/04-api-dokumentasjon.md`](./docs/04-api-dokumentasjon.md) | Ferdig (v1.2) |
| Oppfølgingsmøte & endringshåndtering (`END-01`–`END-03`) | [`docs/05-oppfolgingsmote.md`](./docs/05-oppfolgingsmote.md) | Gjennomført & vedtatt |
| Testdokumentasjon (`TC-01`–`TC-16` & resultater) | [`docs/06-testdokumentasjon.md`](./docs/06-testdokumentasjon.md) | Verifisert (15/15 PASS) |
| Database (SQL-skjema, seed & Flyway `V1`–`V7`) | [`database/`](./database/) & [`src/main/resources/db/migration/`](./src/main/resources/db/migration/) | Ferdig (9 tabeller 3NF, PostgreSQL 17) |
| Kildekode (Backend/API, Vaadin Web, Mobil-PWA, Tester) | [`src/main/java/no/nordicbit/railtrack/`](./src/main/java/no/nordicbit/railtrack/) & [`src/main/resources/static/felt/`](./src/main/resources/static/felt/) | v1.2 ferdig |
| Presentasjon (Salgspitch & live demo) | `docs/07-salgspitch.*` *(opprettes torsdag 3. des.)* | Planlagt |

### Støttedokumenter, agentisk metode og sporbarhetslogger
- [`AGENTS.md`](./AGENTS.md) — Prosessregler og sporbarhetsstandard (`BR`, `FR/NFR`, `END`, `TC`, `ADR`, `AVV`, `KI`)
- [`CONTEXT.md`](./CONTEXT.md) — Domeneordliste for RailTrack / Bane NOR
- [`docs/agentisk-metode.md`](./docs/agentisk-metode.md) & [`.agents/skills/`](./.agents/skills/) — Agentisk arbeidsmetode, portable skills og kryssmodell-kvalitetssikring (`agy`, `claude`, `copilot`)
- [`docs/decisions.md`](./docs/decisions.md) — Arkitektur- og prosessbeslutninger (`ADR-*`)
- [`docs/deviations.md`](./docs/deviations.md) — Avviks- og risikologg (`AVV-*`)
- [`docs/ki-logg.md`](./docs/ki-logg.md) — Dokumentert bruk av kunstig intelligens (`KI-*`)
- [`docs/refleksjonslogg.md`](./docs/refleksjonslogg.md) — Kort individuell refleksjon etter fagskolens mal
