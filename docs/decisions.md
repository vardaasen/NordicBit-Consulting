# Arkitektur- og prosessbeslutninger (ADR)

Beslutninger registreres her når et valg har reelle alternativer, påvirker løsningen eller prosessen merkbart, og skal kunne begrunnes faglig i presentasjon og individuell fagsamtale.

---

## ADR-001: Prosjektrammeverk med monorepo, ID-sporbarhet og løpende logging

### Status
Akseptert (2026-11-30)

### Problem
Prosjektet gjennomføres på fire intensive arbeidsdager (mandag–torsdag) med ti formelle leveranser (kildekode, database, kravspesifikasjon, kundedokumentasjon, systemdokumentasjon, API-dokumentasjon, testdokumentasjon, prosjektdokumentasjon, README og salgspitch) samt krav om dokumentert KI-bruk og individuell fagsamtale. Uten tydelig struktur oppstår risiko for manglende sporbarhet og dokumentasjonsetterslep mot innlevering.

### Alternativer
- **Ad-hoc dokumentasjon mot slutten av uken:** Raskere de første timene, men høy risiko for glemte begrunnelser, hull i sporbarhet og tidspress torsdag.
- **Separate repositorier per komponent (`backend`, `web`, `app`, `docs`):** Mer realistisk for store organisasjoner, men gir unødvendig koordinerings- og oppsettkostnad i en firedagers sprint.
- **Ett strukturert monorepo med faste sporbarhets-ID-er og løpende logger (`AGENTS.md`, `CONTEXT.md`, `progress.md`, `decisions.md`, `deviations.md`, `ki-logg.md`):** Speiler leveranselisten fra dag 1 og holder kode, database og dokumentasjon synkronisert i én git-historikk.

### Valg
Vi velger ett **monorepo** på GitHub (`vardaasen/NordicBit-Consulting`) kombinert med et fast sporbarhetsrammeverk (`BR-* → FR-*/NFR-* → END-* → TC-*`, samt `ADR-*`, `AVV-*`, `KI-*`) og Kanban-tavle i GitHub Projects.

### Konsekvens
- Hver funksjon, endringsbestilling og test kan spores tilbake til et dokumentert kundebehov.
- Lavere friksjon ved installasjon og gjennomgang for kunde/sensor (alt er samlet i ett repo).
- Krever disiplin til å oppdatere loggene fortløpende ved hver milepæl.

---

## ADR-002: Valg av oppdragsgiver — Bane NOR (RailTrack)

### Status
Akseptert (2026-11-30)

### Problem
Oppgaven gir valg mellom tre fiktive kundeoppdrag med identiske tekniske minimumskrav: **Bane NOR (RailTrack — avvikshåndtering)**, **Statnett (GridFlow — vedlikeholdsplanlegging)** og **Kongsberg Gruppen (QualityHub — kvalitetskontroll)**. Valget må gjøres før kundemøte 1.

### Alternativer
- **Bane NOR — RailTrack:** Fokus på teknisk avvikshåndtering mellom feltteknikere (mobil) og driftskoordinator/leder (web) på tvers av tre geografiske områder.
- **Statnett — GridFlow:** Fokus på utstyrsregister (120 installasjoner), inspeksjonsplaner og tidsfrister.
- **Kongsberg Gruppen — QualityHub:** Fokus på produksjonskontroller, godkjenningsflyt og kvalitetsstatistikk.

### Valg
Vi velger **Bane NOR — RailTrack**.

### Begrunnelse og konsekvens
- **Tydelig skille mellom mobil og web:** Feltteknikere har et åpenbart behov for en enkel, mobiltilpasset brukerflyt ute langs sporet, mens driftskoordinator og leder trenger en rikere webapplikasjon for prioritering, fordeling, filtrering og statistikk.
- **Sterk relasjonsdatamodell:** Domeneentiteter som brukere, roller, områder, lokasjoner, avvik og endringshistorikk gir naturlig grunnlag for normalisering, fremmednøkler, `JOIN`-spørringer og aggregeringer.
- **Tydelig sikkerhets- og sporbarhetsprofil:** Samfunnskritisk infrastruktur gjør rollebasert tilgangsstyring, validering og uforanderlig avvikshistorikk direkte forretningskritisk.
- **Avgrensning før kundemøte:** Teknologistakk, eksakt datamodell og funksjonsomfang holdes bevisst åpne frem til behovskartlegging i kundemøte 1 er gjennomført.

---

## ADR-003: Portable prosjektskills i `.agents/skills/` og kryssmodell-kvalitetssikring

### Status
Akseptert (2026-11-30)

### Problem
Prosjektet utvikles solo under stram tidsramme med krav om høy faglig kvalitet, dokumentert KI-bruk (oppgave side 34) og full portabilitet i et offentlig GitHub-repo. Uten strukturerte skills og uavhengig kvalitetssikring øker risikoen for inkonsistent domenespråk, *alignment bias* fra én enkelt modell og utilsiktet lekkasje av maskinspesifikke stier eller fremmede repo-regler.

### Alternativer
- **Ad-hoc bruk av KI uten prosjektskills:** Raskest å starte, men ujevn kvalitet, ingen gjenbrukbar metode og vanskelig å etterprøve i fagsamtale.
- **Lokal `.agents/skills.json` med absolutte stier til eksterne mapper:** Fungerer kun på utviklerens egen maskin og bryter portabiliteten i et offentlig repo.
- **Kuraterte, rensede skills direkte i `.agents/skills/` kombinert med tynne harness-pekere (`CLAUDE.md`, `.github/copilot-instructions.md`) og skrivebeskyttet kryssmodell-revisjon (`claude`/`copilot`):** Fullt portabelt, etterprøvbart på GitHub og gir uavhengig kvalitetskontroll ved faste sjekkpunkter.

### Valg
Vi legger åtte rensede, RailTrack-tilpassede skills i `.agents/skills/` (`domain-modeling`, `customer-meeting-prep`, `grilling`, `intent-grounding`, `codebase-design`, `tdd`, `two-axis-review`, `public-repo-security`), oppretter tynne pekere for `claude` og `copilot`, og dokumenterer hele multiagent-oppsettet i [`docs/agentisk-metode.md`](./agentisk-metode.md).

### Konsekvens
- Alle tre tilgjengelige agent-harnesser (`agy`, `claude`, `copilot`) deler én kilde til sannhet (`AGENTS.md`, `CONTEXT.md` og `.agents/skills/`) uten absolutte maskinstier.
- Kritiske milepæler gjennomgår uavhengig to-akset revisjon (Standarder vs. Krav/Spec) uten delt samtalehistorikk.
- All vesentlig KI-bruk og revisjon spores løpende i [`docs/ki-logg.md`](./ki-logg.md) og [`docs/progress.md`](./progress.md).

---

## ADR-004: Teknologivalg — Java 25, Spring Boot 4.1.1, Vaadin 25, Mobil-PWA og PostgreSQL

### Status
Akseptert (2026-12-01)

### Problem
Etter kundemøte 1 og prosjektvedlegget skal RailTrack levere en sikker, sterkt typet og vedlikeholdbar løsning med felles database, REST API, webgrensesnitt for administrasjon/ledelse og mobiltilpasset applikasjon for feltbruk — innenfor en stram 3-dagers solo-sprint.

### Alternativer
- **Node.js / Python FastAPI + SQLite + ren HTML/JS:** Lav oppsettsterskel, men SQLite har svak dynamisk typing (*type affinity*) som ikke håndhever strenge datatyper slik enterprise-systemer krever, og utvikleren har sterkere erfaring i Java/Vaadin.
- **Spring Boot 4.2.0 (helt ny november-utgivelse):** Siste versjon, men ikke verifisert i lokal Maven-cache mot Vaadin 25.2.8.
- **Java 25 (Temurin OpenJDK 27) + Spring Boot 4.1.1 + Vaadin 25.2.8 (Web) + selvstendig Mobil-PWA (`/felt/`) over `/api/*` + PostgreSQL 17 (Flyway + Testcontainers):** Sterk typing i både kode og database, produksjonslik arkitektur som matcher Bane NOR, bevist kompatibilitet i lokal cache, og fullverdig REST API (HTTP/JSON) mellom mobilklient og backend.

### Valg
Vi velger **Java 25 + Spring Boot 4.1.1 + Vaadin 25.2.8 + Mobil-PWA (`/felt/`) + PostgreSQL 17** med Flyway-migreringer, parameterisert SQL (`JdbcClient`) og Testcontainers for integrasjonstesting. Sekundær stack i parallell velges bevisst bort for å beskytte kvalitet og leveransetid.

### Konsekvens
- Ekte, strenge datatyper (`BIGINT`, `VARCHAR`, `BOOLEAN`, `TIMESTAMPTZ`, `CHECK`, `FOREIGN KEY`) i hele databaselaget — ingen SQLite-kompromisser.
- Mobil-PWA-en kaller Spring Boots REST API (`/api/*`) direkte over HTTP/JSON, slik at flerlags klient-server-arkitektur demonstreres tydelig ved siden av Vaadin-webapplikasjonen.
- Krever Docker (Docker Compose) for lokal PostgreSQL-oppstart og Testcontainers-kjøring; dokumenteres med én-linjes oppstart i `README.md`.

---

## ADR-005: Normalisert datamodell i 3NF (6 tabeller) med område knyttet til avvik

### Status
Akseptert (2026-12-01)

### Problem
Prosjektvedlegget fastslår at fagpersonell arbeider på tvers av Område 1, 2 og 3, og at seks faggrupper skal samarbeide på samme avvik uten å opprette egne dupliserte registreringer, samtidig som all endringshistorikk må bevares.

### Alternativer
- **Flat 4-tabellsmodell (brukere, lokasjoner, avvik, historikk) med kommentar-tekstfelt på avvik:** Enklere, men blander ulike fagvurderinger (teknisk tiltak, geologisk risiko, kvalitetskontroll) i én ustrukturert tekstkolonne.
- **Normalisert 6-tabellsmodell i 3NF (`omrader`, `kategorier`, `brukere`, `avvik`, `faglige_vurderinger`, `avvik_historikk`):** Tydelig skille mellom kjerneavvik, tverrfaglige vurderinger (1:N) og uforanderlig endringshistorikk (1:N), samt `omrade_id` som fremmednøkkel på `avvik` (ikke på `brukere`).

### Valg
Vi velger den **normaliserte 6-tabellsmodellen i 3NF** i PostgreSQL, uten transitivt avhengig rang-kolonne (prioritetssortering skjer deterministisk via `CASE` i SQL), med myk arkivering (`arkivert = TRUE`) + `ON DELETE RESTRICT` for uforanderlig historikk, og `vedlegg_ref` klargjort for fremtidig bildeopplasting (v2).

### Konsekvens
- Ingen dataduplisering eller oppdateringsanomalier på områder, kategorier eller brukere.
- Alle seks faggrupper kan dokumentere sine vurderinger strukturert på samme avvik, og all historikk bevares uforanderlig.

---

## ADR-006: Rolletilpassede arbeidsflater (`UJ-01`–`UJ-06`), serverside dataminimering og myk stedsstruktur

### Status
Midlertidig akseptert (2026-12-02) — bekreftes med kunde i oppfølgingsmøtet (avklaringspunkter `A1` og `A2` i [`docs/05-oppfolgingsmote.md`](./05-oppfolgingsmote.md))

### Problem
Ved manuell gjennomgang av alle seks demokontoer i MVP v1.0 fremstod webflaten som én felles tabellvisning der alle roller landet identisk, uten brukertilpasning for ulike arbeidsoppgaver. Samtidig hadde *Felttekniker* tilgang til hele avdelingens avviksliste i `/felt/`, og registreringsskjemaet eksponerte et uferdig tekstfelt for vedleggsreferanse. I tillegg ble kundemøte 1 gjennomført uten felttekniker til stede (`AVV-005`), slik at eksakt lokasjonskodeverk ute ved sporet ikke er bekreftet.

### Alternativer
- **Beholde felles tabellvisning for alle roller:** Enklest å vedlikeholde, men skaper støy i faganalysen, bryter med dataminimering for felttekniker og gir svak brukeropplevelse for ledelse og mellomledelse (driftskoordinator).
- **Hardt, låst anleggsregister + full bildeopplasting/GPS i v1:** Høy risiko for feil domeneantakelser (`AVV-005`) og uferdig sikkerhet (EXIF/filopplasting/personvern) dagen før presentasjon.
- **Rolletilpassede startflater + serverside dataminimering for felttekniker + myk stedsstruktur:** Hver rolle lander på en flate tilpasset sin brukerreise (`UJ-01`–`UJ-06`); `FELTTEKNIKER` begrenses på tjeneren (`AvvikService`) til egne oppdrag/innmeldinger pluss live steds-/duplikatkontroll; kjente steder foreslås per område uten å blokkere nye steder; rått vedleggsfelt fjernes fra v1-UI (kolonnen beholdes i DB).

### Valg
Vi velger **rolletilpassede startflater, serverside dataminimering for `FELTTEKNIKER` og myk stedsstruktur** (`stederPerOmrade`), og legger inn en valgfri bryter (*«Vis alle aktive avvik»*) for fagspesialister frem til kunden velger mellom streng avgrensning (Modell A) og myk overgang (Modell B) i oppfølgingsmøtet.

### Konsekvens
- Kravspesifikasjonen versjoneres kontrollert fra `v1.0` til `v1.1` med full sporbarhet til `ADR-006`, `AVV-005`, `UJ-01`–`UJ-06` og ny automatisk test `TC-13`.
- Ledelse lander direkte på styringsoversikt med 7-dagers trend; driftskoordinator får triage-stripe for oppdrag og lukking; fagspesialister får fokuserte fagkøer; felttekniker skjermes for støy og ser egne tildelte oppdrag + duplikat-/sammenhengskontroll ved rapportering.
- Eventuelle endringer fra kunden i oppfølgingsmøtet logges deretter som formelle `END-*` (v1.2).
