# Testdokumentasjon — RailTrack

**Konsulentselskap:** NordicBit Consulting  
**Oppdragsgiver:** Bane NOR *(fiktiv driftsavdeling)*  
**Versjon:** v2.0 (ren domenemodell og package-by-feature etter `ADR-008`, inkl. `END-01`–`END-03` og konfigurerbar `Driftsmodell`)  
**Testsuiter:**
- [`DomeneEnhetsTest.java`](../src/test/java/no/nordicbit/railtrack/DomeneEnhetsTest.java) (`TC-17`–`TC-19` — rene, Spring-frie domenetester)
- [`RailTrackIntegrationTest.java`](../src/test/java/no/nordicbit/railtrack/RailTrackIntegrationTest.java) (`TC-01`–`TC-16`, `TC-20` — ende-til-ende API- og databasetester i `KOORDINATOR_STYRT`)
- [`DriftsmodellUtvidetIntegrationTest.java`](../src/test/java/no/nordicbit/railtrack/DriftsmodellUtvidetIntegrationTest.java) (`TC-21` — ende-til-ende integrasjonstest for `FELTINGENIOR_UTVIDET`)

**Kjør alle automatiske tester:** `./mvnw clean test`

---

## 1. Teststrategi og testmiljø

I tråd med [`codebase-design`](../.agents/skills/codebase-design/SKILL.md) og [`tdd`](../.agents/skills/tdd/SKILL.md) kombinerer v2.0 to komplementære testnivåer uten mocking av SQL eller sikkerhet:

1. **Rene domene-enhetstester (`DomeneEnhetsTest`, < 0,1 s):** Verifiserer verdityper (*Parse, Don't Validate*: `KomponentKode`, `Oppdragsbeskrivelse`, `VedleggFil`), `Tildeling`-invarianten, `Statusovergang` og begge strategiene i konfigurerbar `Driftsmodell` (`KOORDINATOR_STYRT` og `FELTINGENIOR_UTVIDET`) direkte uten Spring-kontekst.
2. **Dype API- og database-integrasjonstester (`RailTrackIntegrationTest` + `DriftsmodellUtvidetIntegrationTest`):**
   - **Database:** Ekte **PostgreSQL 17** (`postgres:17-alpine`) startet isolert per testkjøring med **Testcontainers 2.0.1** (`@ServiceConnection`).
   - **Migrering og testdata:** **Flyway** kjører de konsoliderte migreringene **`V1__init_schema.sql`** (9 tabeller i 3NF + uforanderlighetstrigger) og **`V2__seed_data.sql`** (3 områder, 5 kategorier, 6 brukere, 15 komponenter, 4 inspeksjonsoppdrag, 58 sesong- og aktive avvik, 3 syntetiske vedlegg) automatisk mot ren database.
   - **HTTP, validering og sikkerhet:** **Spring Boot 4.2.0 + Vaadin 25.3.7 + PostgreSQL JDBC 42.7.15 + MockMvc + Spring Security** kjører hele filterkjeden, BCrypt-autentisering, sesjonsrotasjon, RBAC- og IDOR-kontroll, multipart-filvalidering (MIME + magic bytes), forretningslogikk og parameterisert SQL.

---

## 2. Automatisert testprotokoll (`TC-01`–`TC-21`)

Sist kjørt: **2026-12-04** med `./mvnw test` — **20 av 20 testmetoder bestått (0 feil, 0 hoppet over, 0 kompilatoradvarsler)**.

| Test-ID | Kravsporing | Testmetode | Hva som testes | Forventet resultat | Faktisk resultat | Status |
| :--- | :--- | :--- | :--- | :--- | :--- | :---: |
| **TC-01** | `NFR-1`, `NFR-2` | `tc01_uautentisertForesporselOgFeilPassordGir401Json` | Uautentisert `GET /api/avvik` og feil passord til `POST /api/login` | `401 Unauthorized` med ren JSON (`{"feil": ...}`) | `401` JSON returnert for begge kall | **PASS** |
| **TC-02** | `BR-2`, `FR-1`, `NFR-1`, `NFR-4` | `tc02_metadataInneholderTreOmraderFemKategorierOgSeksBrukereUtenPassordHash` | `GET /api/metadata` etter innlogging som Felttekniker | 3 områder, 5 kategorier, 6 brukere; ingen `passordHash`/`$2a$` | 3/5/6 returnert uten passord-hash | **PASS** |
| **TC-03** | `FR-1`, `FR-7`, `NFR-2` | `tc03_opprettAvvikValideringOgInitialHistorikk` | `POST /api/avvik` med ugyldige data og med gyldige data | `400` uten stacktrace ved feil; `201` med `REGISTRERT` og initial historikk | `400` og `201` bekreftet | **PASS** |
| **TC-04** | `FR-2`, `NFR-2` | `tc04_filtreringPrioriteringOgSqlInjeksjonsVern` | Sortering (`alvorlighet`), områdefilter og SQL-injeksjonsstreng (`' OR '1'='1`) | `KRITISK` først via SQL `CASE`; 0 treff på SQLi | Riktig rekkefølge og 0 treff på SQLi | **PASS** |
| **TC-05** | `BR-3`, `FR-3` | `tc05_duplikatvarselFinnerEksisterendeAapentAvvikISammeOmradeOgSted` | `GET /api/avvik/duplikater` for `Område 2`, kategori `4`, sted `km 142` | Returnerer ≥ 1 åpent avvik i `Område 2` | Treff returnert | **PASS** |
| **TC-06** | `BR-4`, `FR-4`, `FR-8`, `NFR-1` | `tc06_rbacBlokkererUautoriserteHandlingerMed403` | Uautoriserte kall for Felttekniker og Ledelse + autorisert statistikk for Ledelse | `403` på 5 uautoriserte kall; `200` på statistikk for Ledelse | Alle 5 sperrer ga `403`; statistikk `200` | **PASS** |
| **TC-07** | `BR-6`, `FR-4`, `FR-6`, `FR-7` | `tc07_og_tc08_lovligLivssyklusTverrfagligeVurderingerOgUlovligOvergang` | Ulovlig hopp `Registrert → Lukket` + full livssyklus med påkrevd oppdragsbeskrivelse | `400` på snarvei; full livssyklus med `lukketTid` og ≥ 6 historikkrader | Verifisert ende-til-ende | **PASS** |
| **TC-08** | `BR-5`, `FR-5` | `tc07_og_tc08_lovligLivssyklusTverrfagligeVurderingerOgUlovligOvergang` | Geolog, Felttekniker og Kvalitetsingeniør legger inn vurderinger på samme avvik | Alle 3 lagres med `201` og riktig rolle | 3 vurderinger bekreftet | **PASS** |
| **TC-09** | `FR-10`, `FR-7`, `NFR-3` | `tc09_mykArkiveringSkjulerAvvikMenBevarerHistorikkIDatabasen` | `DELETE /api/avvik/{id}` som Driftskoordinator + oppslag etterpå | `204`, deretter `404`, men ≥ 2 rader bevart i `avvik_historikk` | Bekreftet mot PostgreSQL | **PASS** |
| **TC-10** | `BR-7`, `FR-8` | `tc10_ledelsesstatistikkOppdateresDynamiskEtterNyttKritiskAvvik` | Leser `/api/statistikk`, oppretter kritisk avvik, leser på nytt | `totaltKritiskeAapne` øker med `+1` | Dynamisk `+1` bekreftet | **PASS** |
| **TC-11** | `BR-8`, `FR-9`, `NFR-5` | `tc11_mobilPwaOgRotRedirectErTilgjengelige` | `GET /`, `GET /felt/index.html`, `GET /felt/manifest.webmanifest` | `302 /web/` og `200 OK` på PWA-filer | Alle 3 bestått | **PASS** |
| **TC-12** | `FR-7`, `NFR-1`, `NFR-2`, `NFR-3` | `tc12_sikkerhetOgDataintegritet_sesjonsrotasjonLengdevalideringOgHistorikkTrigger` | Sesjonsrotasjon, >255 tegn-sperre, PostgreSQL immutability-trigger, alle 5 Vaadin-annotasjoner (`MainLayout`, `AvvikOversiktView`, `InspeksjonView`, `LedelseDashboardView`, `LoginView`) og 0 avvik uten historikk | Alle 5 integritets- og sikkerhetssjekker består | Alle 5 bestått | **PASS** |
| **TC-13** | `FR-3`, `FR-4`, `FR-8`, `FR-9`, `NFR-1` | `tc13_rolletilpasning_feltteknikerDataminimeringStedsforslagOgLedelseTrend` | Dataminimering for Felttekniker, 12-mnd sesongtrend & 60 rader `sesongPerKategori` uten kartesisk duplisering | 0 → 1 treff ved tildeling; 12 mnd / 60 sesongrader med realistiske tall | Alle sjekker bestått | **PASS** |
| **TC-14** | `FR-11`, `END-01`, `NFR-1`, `NFR-2` | `tc14_end01_bilderOgDokumenterOpplastingNedlastingOgSikkerhet` | Demovedlegg på avvik #2 (`nosniff`), 401 uautentisert nedlasting, gyldig PNG/PDF-opplasting med sanitert filnavn, avvisning av HTML/XSS og forfalsket PNG (magic bytes), samt 403 for Ledelse | `200`/`401`/`201`/`400`/`403` som spesifisert | Alle 7 vedleggssjekker bestått | **PASS** |
| **TC-15** | `FR-1`, `FR-3`, `END-02`, `NFR-3` | `tc15_end02_komponentregisterArverOmradeKategoriStedOgEksaktDuplikat` | 15 komponenter i metadata, 0 seedede avvik uten `komponent_id`, opprettelse med kun `komponentId` arver område/kategori/sted, og eksakt duplikatkontroll på `komponentId` | `SPV-104` utleder Område 1 / Spor / Stasjon Øst og treffer øverst i duplikatsjekk | Alle 4 komponentsjekker bestått | **PASS** |
| **TC-16** | `FR-4`, `FR-13`, `END-03`, `NFR-1` | `tc16_end03_beskrevneInspeksjonsoppdragOgPaakrevdOppdragsbeskrivelse` | Avviser ubeskrevet inspeksjonsoppdrag (`400`), blokkerer Felttekniker fra å opprette (`403`), oppretter beskrevet inspeksjon (`201`), melder avvik direkte fra oppdraget, avviser tildeling til Felttekniker uten `oppdragsbeskrivelse` (`400`), lykkes med beskrivelse (`200`), og fullfører inspeksjonen | Alle 7 forretnings- og RBAC-regler håndheves på serversiden | Alle 7 oppdragssjekker bestått | **PASS** |
| **TC-17** | `END-01`, `END-02`, `END-03`, `ADR-008` | `DomeneEnhetsTest.tc17_verdityperParseDontValidate_...` | Rene enhetstester for verditypene `KomponentKode`, `Oppdragsbeskrivelse` og `VedleggFil` (path traversal, MIME, magic bytes, 5 MB-grense) | Gyldige verdier normaliseres; ugyldige kaster `ValideringsException` | Alle verdityper bestått på 48 ms | **PASS** |
| **TC-18** | `BR-4`, `END-03`, `ADR-008` | `DomeneEnhetsTest.tc18_tildelingOgKonfigurerbarDriftsmodell_beggeLoepVerifisert` | `Tildeling.til(...)`-invarianten + begge `Driftsmodell`-strategiene (`KOORDINATOR_STYRT` vs. `FELTINGENIOR_UTVIDET`) | Felttekniker krever oppdragsbeskrivelse; Feltingeniør bytter tilgangsprofil rent via strategi | Begge driftsmodeller verifisert | **PASS** |
| **TC-19** | `FR-6`, `NFR-1`, `ADR-008` | `DomeneEnhetsTest.tc19_statusovergang_geologKanIkkeSetteTilKontrollOgKvalitetKanReturnere` | `Statusovergang.valider(...)` for Geolog, Kvalitetsingeniør og ulovlig snarvei | Geolog blokkeres fra `Til kontroll`; Kvalitet kan returnere men ikke lukke | Alle overgangssjekker bestått | **PASS** |
| **TC-20** | `FR-6`, `NFR-1`, `ADR-008` | `tc20_v2_godkjentAvKvalitetDriftsmodellOgRolleavgrensning` | `/api/me` + `/api/metadata` eksponerer `driftsmodell`, `avvik #4` returnerer `godkjentAvKvalitet = true`, Geolog får `403` på `Til kontroll`, Feltingeniør kan skrive `oppdragsbeskrivelse` (`200`) men får `403` på tildeling/lukking i `KOORDINATOR_STYRT`, forfalskning av `Kvalitetskontroll`/`Teknisk tiltak` gir `403`, og `/api/avvik/abc` gir `400` | Alle 10 v2-kontrakter, anti-forfalskning og RBAC-regler håndheves på serversiden | Alle 10 sjekker bestått | **PASS** |
| **TC-21** | `BR-4`, `END-03`, `ADR-008` | `DriftsmodellUtvidetIntegrationTest.tc21_driftsmodellUtvidet_...` | Ende-til-ende HTTP-test med `@TestPropertySource(railtrack.driftsmodell=FELTINGENIOR_UTVIDET)`: Feltingeniør tildeler med oppdragsbeskrivelse (`200`), oppretter inspeksjonsoppdrag (`201`) og lukker kvalitetskontrollert avvik (`200`) | Skifte av driftsmodell fungerer ende-til-ende uten kodeendring | Alle 4 ende-til-ende sjekker bestått | **PASS** |

---

## 3. Live-verifisering, statisk sikkerhet og kvalitetssikring

| Sjekkpunkt | Flate / Scope | Resultat |
| :--- | :--- | :--- |
| Ren Docker PostgreSQL 17 + Flyway `V1`+`V2` | `docker compose down -v && docker compose up -d` + `./mvnw spring-boot:run` | **PASS** — startet rent på 2,55 s med 2 migreringer |
| Live HTTP smoke-test (Web, Mobil-PWA og API) | `/web/login`, `/felt/`, `/felt/*.js`, `/api/login`, `/api/avvik`, `/api/inspeksjonsoppdrag`, `/api/statistikk` | **PASS** — alle returnerte `200 OK` med `driftsmodell: KOORDINATOR_STYRT` |
| ES-modul syntakskontroll (Mobil-PWA) | `node --check` på `api.js`, `fokuskort.js`, `komponentView.js`, `felt.js`, `sw.js` | **PASS** — 0 syntaksfeil |
| Trivy (CVE & konfigurasjonsskanning) | `aquasec/trivy` mot `pom.xml` og repo (etter bump til Spring Boot `4.2.0`, Vaadin `25.3.7`, Tomcat `11.0.27`, PostgreSQL JDBC `42.7.15`, `jsoup 1.23.2`) | **PASS** — 0 HIGH/CRITICAL CVE-er |
| Semgrep (SAST Java & JavaScript) | `semgrep/semgrep` (`p/java`, `p/javascript`, `p/security-audit`) | **PASS** — 176 regler på 76 filer: **0 funn** |
| Gitleaks (Hemmeligheter i git-historikk) | `zricethezav/gitleaks` over samtlige commits | **PASS** — **0 lekkasjer** |
| Uavhengig kryssmodell-revisjon (**Checkpoint 4**) | Hele repoet (`claude` + `two-axis-review` + `public-repo-security`) | **PASS WITH MINOR FIXES → utbedret** (`S1`–`S6`, `S8`, `K1`–`K8`, inkl. IDOR-vern, anti-forfalskning av `Kvalitetskontroll` og `TC-21`) |

---

## 4. UU-, kontrast- og testbegrensninger (ærlig revisjon 04.12)

For full sporbarhet og etterprøvbarhet skiller vi tydelig mellom hva som faktisk er maskinelt verifisert, og hva som er kjente begrensninger ved leveransen etter kodefrys:

1. **Testdekning — hva som IKKE er automatisert:**
   - **Ingen nettleser-E2E (Playwright/Selenium):** Mobil-PWA JavaScript (`felt.js`, `fokuskort.js`, `komponentView.js`) er verifisert med syntakskontroll (`node --check`), HTTP `200 OK`-smoke og manuell bruk, ikke automatiserte klikktester i nettleser.
   - **Ingen automatisert UU-skanner (Axe/Lighthouse) eller skjermlesertest:** Visuell kontroll er gjort manuelt av utvikler; CLI-agentene har ikke tatt nettleser-skjermbilder.
2. **Eksakt målt WCAG 2.1-kontrast (`04.12`):**
   - **Bestått (`≥ 4,5:1`):** Hele Bane NOR-hovedprofilen (`#202B38/#FFFFFF` = `14,34:1`, `#FFFFFF/#005EB8` = `6,38:1`, `#465466/#FFFFFF` = `7,72:1`) og samtlige alvorlighets-/status-badges (`5,56:1`–`6,68:1`).
   - **Kjente kontrastavvik under `4,5:1` (prioritert etter samlingsuken):**
     - `0`-tall i veikart-stasjoner (`#94A3B8` på `#FFFFFF` = `2,56:1`) og piler mellom stasjoner (`#8A9BAE` på `#FFFFFF` = `2,85:1`) i `LedelseDashboardView` / `styles.css`.
     - Liten hvit tekst (`0.76rem`) inni tre fargede stolpesegmenter i `LedelseDashboardView`: *Høy* (`#E37400` = `3,10:1`), *Inntak & fordeling* (`#D97706` = `3,19:1`) og *Lav* (`#1E8E3E` = `4,21:1`).
3. **Tastaturnavigasjon og typografi (kjente forbedringspunkter):**
   - Skjemaer, knapper, tabeller og Mobil-PWA-kort er semantiske HTML-kontroller, men tre klikkbare `Div`-elementer i Vaadin (`LedelseDashboardView` områdeblokker og veikart-stasjoner, samt kort i `FlyttavleKomponent`) mangler `tabindex="0"`, `role="button"` og Enter/Space-håndtering.
   - `LedelseDashboardView` (879 l), `AvvikDetaljPanel` (756 l) og `AvvikOversiktView` (708 l) vokste over målgrensen i `ADR-008` (`< ~200` linjer) under UX-innspurten og har mange ulike inline `font-size`-verdier (12–17 størrelser) som bør konsolideres til et stramt 4–5-stegs typografisystem i neste iterasjon.
