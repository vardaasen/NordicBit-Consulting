# Testdokumentasjon — RailTrack

**Konsulentselskap:** NordicBit Consulting  
**Oppdragsgiver:** Bane NOR *(fiktiv driftsavdeling)*  
**Versjon:** v1.2 (verifisert etter implementasjon av endringsbestillingene `END-01`, `END-02`, `END-03`)  
**Testsuite:** [`RailTrackIntegrationTest.java`](../src/test/java/no/nordicbit/railtrack/RailTrackIntegrationTest.java)  
**Kjør alle automatiske tester:** `./mvnw test`

---

## 1. Teststrategi og testmiljø

I tråd med [`codebase-design`](../.agents/skills/codebase-design/SKILL.md) og [`tdd`](../.agents/skills/tdd/SKILL.md) testes RailTrack på **API- og databasesømmen** (dype integrasjonstester uten mocking av SQL eller sikkerhet):

- **Database:** Ekte **PostgreSQL 17** (`postgres:17-alpine`) startet isolert per testkjøring med **Testcontainers 2.0.1** (`@ServiceConnection`).
- **Migrering og testdata:** **Flyway** kjører samtlige 7 migreringer (`V1`–`V7`: 9 tabeller i 3NF, uforanderlighetstrigger, sesongdata, 15 komponenter, 4 inspeksjonsoppdrag og 3 syntetiske vedlegg) automatisk mot ren database i hver testkjøring.
- **HTTP, validering og sikkerhet:** **Spring Boot 4.1.1 + MockMvc + Spring Security** kjører hele filterkjeden, BCrypt-autentisering, sesjonsrotasjon, RBAC-kontroll, multipart-filvalidering (MIME + magic bytes), forretningslogikk og parameterisert SQL.

---

## 2. Automatisert testprotokoll (`TC-01`–`TC-16`)

Sist kjørt: **2026-12-02 kl. 14:48** med `./mvnw test` — **15 av 15 testmetoder bestått (0 feil, 0 hoppet over, 0 kompilatoradvarsler)**.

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
| **TC-12** | `FR-7`, `NFR-1`, `NFR-2`, `NFR-3` | `tc12_sikkerhetOgDataintegritet_sesjonsrotasjonLengdevalideringOgHistorikkTrigger` | Sesjonsrotasjon, >255 tegn-sperre, PostgreSQL immutability-trigger, Vaadin-annotasjoner og 0 avvik uten historikk | Alle 5 integritets- og sikkerhetssjekker består | Alle 5 bestått | **PASS** |
| **TC-13** | `FR-3`, `FR-4`, `FR-8`, `FR-9`, `NFR-1` | `tc13_rolletilpasning_feltteknikerDataminimeringStedsforslagOgLedelseTrend` | Dataminimering for Felttekniker, 12-mnd sesongtrend & 60 rader `sesongPerKategori` uten kartesisk duplisering | 0 → 1 treff ved tildeling; 12 mnd / 60 sesongrader med realistiske tall | Alle sjekker bestått | **PASS** |
| **TC-14** | `FR-11`, `END-01`, `NFR-1`, `NFR-2` | `tc14_end01_bilderOgDokumenterOpplastingNedlastingOgSikkerhet` | Demovedlegg på avvik #2 (`nosniff`), 401 uautentisert nedlasting, gyldig PNG/PDF-opplasting med sanitert filnavn, avvisning av HTML/XSS og forfalsket PNG (magic bytes), samt 403 for Ledelse | `200`/`401`/`201`/`400`/`403` som spesifisert | Alle 7 vedleggssjekker bestått | **PASS** |
| **TC-15** | `FR-1`, `FR-3`, `END-02`, `NFR-3` | `tc15_end02_komponentregisterArverOmradeKategoriStedOgEksaktDuplikat` | 15 komponenter i metadata, 0 migrerte avvik uten `komponent_id`, opprettelse med kun `komponentId` arver område/kategori/sted, og eksakt duplikatkontroll på `komponentId` | `SPV-104` utleder Område 1 / Spor / Stasjon Øst og treffer øverst i duplikatsjekk | Alle 4 komponentsjekker bestått | **PASS** |
| **TC-16** | `FR-4`, `FR-13`, `END-03`, `NFR-1` | `tc16_end03_beskrevneInspeksjonsoppdragOgPaakrevdOppdragsbeskrivelse` | Avviser ubeskrevet inspeksjonsoppdrag (`400`), blokkerer Felttekniker fra å opprette (`403`), oppretter beskrevet inspeksjon (`201`), melder avvik direkte fra oppdraget, avviser tildeling til Felttekniker uten `oppdragsbeskrivelse` (`400`), lykkes med beskrivelse (`200`), og fullfører inspeksjonen | Alle 7 forretnings- og RBAC-regler håndheves på serversiden | Alle 7 oppdragssjekker bestått | **PASS** |

---

## 3. Manuell live- og UU-verifisering

| Sjekkpunkt | Flate / Scope | Status |
| :--- | :--- | :--- |
| Flyway `V1`–`V7` mot lokal PostgreSQL 17 | `docker compose up -d` + `./mvnw spring-boot:run` | Verifiseres ved neste oppstart / visuell kontroll |
| Mobil-PWA (`/felt/`) — *Mine oppdrag* (inspeksjon + utbedring), komponentvelger og bilde/PDF-forhåndsvisning | Chrome (mobil- og desktopvisning) | Klargjort for visuell sjekk i nettleser |
| Vaadin Web (`/web/` & `/web/ledelse`) — *Inspeksjonsoppdrag*, komponentvelger, `oppdragsbeskrivelse`, Vaadin `Upload` og 12-mnd sesonggraf | Chrome (desktop) | Klargjort for visuell sjekk i nettleser |
| Offentlig repo-sikkerhet + uavhengig kryssmodell-revisjon (**Checkpoint 4**) | Hele repoet (`claude` + `public-repo-security`) | Planlagt før sluttcommit / torsdag |
