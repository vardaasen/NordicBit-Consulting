# Testdokumentasjon — RailTrack

**Konsulentselskap:** NordicBit Consulting  
**Oppdragsgiver:** Bane NOR *(fiktiv driftsavdeling)*  
**Versjon:** v1.0 (MVP-verifisering før oppfølgingsmøte onsdag 2. desember 2026)  
**Testsuite:** [`RailTrackIntegrationTest.java`](../src/test/java/no/nordicbit/railtrack/RailTrackIntegrationTest.java)  
**Kjør alle automatiske tester:** `./mvnw test`

---

## 1. Teststrategi og testmiljø

I tråd med [`codebase-design`](../.agents/skills/codebase-design/SKILL.md) og [`tdd`](../.agents/skills/tdd/SKILL.md) testes RailTrack på **API- og databasesømmen** (dype integrasjonstester uten mocking av SQL eller sikkerhet):

- **Database:** Ekte **PostgreSQL 17** (`postgres:17-alpine`) startet isolert per testkjøring med **Testcontainers 2.0.1** (`@ServiceConnection`).
- **Migrering og testdata:** **Flyway** kjører `V1__init_schema.sql`, `V2__seed_data.sql` og `V3__historikk_immutability_trigger.sql` automatisk mot ren database i hver testkjøring.
- **HTTP, validering og sikkerhet:** **Spring Boot 4.1.1 + MockMvc + Spring Security** kjører hele filterkjeden, BCrypt-autentisering, sesjonsrotasjon, RBAC-kontroll, forretningslogikk og parameterisert SQL.
- **Live-verifisering:** Kjørende applikasjon (`./mvnw spring-boot:run`) mot lokal Docker Compose PostgreSQL 17 verifisert mot `/`, `/web/`, `/web/login`, `/web/ledelse`, `/felt/` og `/api/*`.

---

## 2. Automatisert testprotokoll (`TC-01`–`TC-13`)

Sist kjørt: **2026-12-02** med `./mvnw test` — **12 av 12 testmetoder bestått (0 feil, 0 hoppet over)**.

| Test-ID | Kravsporing | Testmetode | Hva som testes | Forventet resultat | Faktisk resultat | Status |
| :--- | :--- | :--- | :--- | :--- | :--- | :---: |
| **TC-01** | `NFR-1`, `NFR-2` | `tc01_uautentisertForesporselOgFeilPassordGir401Json` | Uautentisert `GET /api/avvik` og feil passord til `POST /api/login` | `401 Unauthorized` med ren JSON (`{"feil": ...}`), ingen HTML-redirect | `401` JSON returnert for begge kall | **PASS** |
| **TC-02** | `BR-2`, `FR-1`, `NFR-1`, `NFR-4` | `tc02_metadataInneholderTreOmraderFemKategorierOgSeksBrukereUtenPassordHash` | `GET /api/metadata` etter innlogging som Felttekniker | 3 områder (`Område 1–3`), 5 kategorier, 6 brukere; ingen `passordHash` eller `$2a$` i JSON | 3/5/6 returnert, ingen passord-hash eksponert | **PASS** |
| **TC-03** | `FR-1`, `FR-7`, `NFR-2` | `tc03_opprettAvvikValideringOgInitialHistorikk` | `POST /api/avvik` med ugyldige data (ukjent område, for korte felt) og med gyldige data | `400` uten stacktrace ved feil; `201` med status `REGISTRERT` og 1 `opprettet`-historikkrad ved gyldige data | `400` rent feilsvar; `201` med historikk bekreftet | **PASS** |
| **TC-04** | `FR-2`, `NFR-2` | `tc04_filtreringPrioriteringOgSqlInjeksjonsVern` | Sortering (`alvorlighet`), områdefilter (`omradeId=2`) og SQL-injeksjonsstreng (`' OR '1'='1`) i `sok` | `KRITISK` først via SQL `CASE`; kun `Område 2`; 0 treff på injeksjonsstreng (parameterisert SQL) | Riktig rekkefølge, riktig filter, 0 treff på SQLi | **PASS** |
| **TC-05** | `BR-3`, `FR-3` | `tc05_duplikatvarselFinnerEksisterendeAapentAvvikISammeOmradeOgSted` | `GET /api/avvik/duplikater` for `Område 2`, kategori `4`, sted `km 142` | Returnerer ≥ 1 eksisterende åpent avvik i `Område 2` | Treff returnert for åpent avvik i `Område 2` | **PASS** |
| **TC-06** | `BR-4`, `FR-4`, `FR-8`, `NFR-1` | `tc06_rbacBlokkererUautoriserteHandlingerMed403` | Felttekniker forsøker å endre alvorlighet, lukke, arkivere og lese statistikk; Ledelse forsøker å opprette avvik, og leser statistikk | `403 Forbidden` på alle uautoriserte kall; `200 OK` for Ledelse på `/api/statistikk` | Alle 5 sperrer ga `403`; statistikk ga `200` | **PASS** |
| **TC-07** | `BR-6`, `FR-4`, `FR-6`, `FR-7` | `tc07_og_tc08_lovligLivssyklusTverrfagligeVurderingerOgUlovligOvergang` | Ulovlig snarvei `Registrert → Lukket` + full livssyklus `Registrert → Tildelt → Under vurdering → Under utbedring → Til kontroll → Lukket` | `400` på snarvei; full livssyklus lykkes med `lukketTid` og ≥ 6 uforanderlige historikkrader | `400` på snarvei; full livssyklus + historikk verifisert | **PASS** |
| **TC-08** | `BR-5`, `FR-5` | `tc07_og_tc08_lovligLivssyklusTverrfagligeVurderingerOgUlovligOvergang` | Geolog, Felttekniker og Kvalitetsingeniør legger inn vurderinger på samme avvik | Alle 3 lagres med `201` og riktig forfatterrolle på samme avvik | 3 vurderinger med korrekte roller bekreftet | **PASS** |
| **TC-09** | `FR-10`, `FR-7`, `NFR-3` | `tc09_mykArkiveringSkjulerAvvikMenBevarerHistorikkIDatabasen` | `DELETE /api/avvik/{id}` som Driftskoordinator + oppslag etterpå + sletting av ukjent ID | `204` ved arkivering, `404` ved oppslag og ukjent ID, men ≥ 2 historikkrader bevart i PostgreSQL | `204`, `404` og bevarte rader i `avvik_historikk` bekreftet | **PASS** |
| **TC-10** | `BR-7`, `FR-8` | `tc10_ledelsesstatistikkOppdateresDynamiskEtterNyttKritiskAvvik` | Leser `/api/statistikk`, oppretter nytt `Kritisk` avvik, leser `/api/statistikk` på nytt | `totaltKritiskeAapne` øker med nøyaktig `+1` | Dynamisk økning `+1` verifisert direkte mot PostgreSQL | **PASS** |
| **TC-11** | `BR-8`, `FR-9`, `NFR-5` | `tc11_mobilPwaOgRotRedirectErTilgjengelige` | `GET /`, `GET /felt/index.html`, `GET /felt/manifest.webmanifest` | `302` til `/web/`, og `200 OK` på PWA-filer | Alle 3 sjekker bestått | **PASS** |
| **TC-12** | `FR-7`, `NFR-1`, `NFR-2`, `NFR-3` | `tc12_sikkerhetOgDataintegritet_sesjonsrotasjonLengdevalideringOgHistorikkTrigger` | Sesjonsrotasjon ved innlogging, `vedleggRef` > 255 tegn, direkte `UPDATE`/`DELETE` mot `avvik_historikk`, samt Vaadin sikkerhetsannotasjoner | Ny sesjons-ID ved login; `400` for for lang tekst; PostgreSQL-trigger avviser `UPDATE`/`DELETE`; annotasjoner bekreftet | Alle 4 sjekker bestått | **PASS** |
| **TC-13** | `FR-3`, `FR-4`, `FR-8`, `FR-9`, `NFR-1` | `tc13_rolletilpasning_feltteknikerDataminimeringStedsforslagOgLedelseTrend` | Serverside dataminimering for Felttekniker (ser ikke andres avvik før tildeling, ser umiddelbart etter tildeling), `stederPerOmrade` i `/api/metadata`, og `trendSiste7Dager` + triage-tellere i `/api/statistikk` | 0 treff før tildeling → 1 treff etter tildeling; stedsforslag-arrays for Område 1–2; 7 trendrader og tellere | Alle 3 sjekker bestått | **PASS** |

---

## 3. Manuell live-verifisering (2026-12-01)

Verifisert mot kjørende applikasjon (`./mvnw spring-boot:run`) og lokal PostgreSQL 17 (`docker compose up -d`):

| Sjekkpunkt | Kommando / Flate | Resultat |
| :--- | :--- | :--- |
| Flyway-migrering på lokal PostgreSQL | Oppstart av Spring Boot 4.1.1 | `V1`, `V2` og `V3` kjørt uten feil |
| Rot-videresending og Vaadin-sikkerhet | `GET /`, `GET /web/`, `GET /web/ledelse`, `GET /web/login` | `/` → `302 /web/`; beskyttede ruter → `302 /web/login`; `/web/login` → `200 OK` |
| Mobil-PWA | `GET /felt/` | `200 OK` (Bane NOR fargeprofil, manifest og service worker) |
| Ende-til-ende REST API | `POST /api/login` → `GET /api/statistikk` | `200 OK` med live aggregerte tall for Område 1, 2 og 3 |

---

## 4. Planlagte tester etter oppfølgingsmøtet (onsdag–torsdag)

- Regresjonstester for endringsbestillinger (`END-*`) fra oppfølgingsmøtet onsdag 2. desember.
- Manuell gjennomgang av brukergrensesnitt og tilgjengelighet (tastaturnavigasjon, kontrast, mobilvisning på `/felt/` og Vaadin-skjemaer på `/web/`).
- Sluttverifisering av offentlig repository med [`public-repo-security`](../.agents/skills/public-repo-security/SKILL.md).
