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

## ADR-006: Domenedrevet brukergrensesnitt — styrings-use-cases (`UC-L1`–`UC-L4`), visuelle grafer og dataminimering

### Status
Akseptert for prototype v1.1 (2026-12-02) — bekreftes med kunde i oppfølgingsmøtet (`A1`, `A2`, `A5` i [`docs/05-oppfolgingsmote.md`](./05-oppfolgingsmote.md))

### Problem
Første tekniske iterasjon (tirsdag) fokuserte bevisst på å etablere vertikal kjørbarhet i database, REST API og sikkerhet før brukergrensesnittene ble utformet ut fra en fullstendig use-case-analyse. Resultatet ble en felles tabellvisning med mange filterfelt og nakne nøkkeltall uten kontekst. Samtidig viste analysen av kundemøte 1 at vi har solid kunnskap om **ledelsens og koordinatorens behov for orden** (`BR-2`, `BR-4`, `BR-7`), mens detaljkunnskapen om feltarbeid har kjente hull fordi kun ledelsen deltok i møte 1 (`AVV-005`).

### Alternativer
- **Beholde en generell tabellvisning for alle roller:** Raskt teknisk, men tvinger ledelse og mellomledelse til å tolke rå datatabeller i stedet for å gi direkte beslutningsstøtte, og gir unødvendig eksponering av avvik til feltrollen.
- **Bygge detaljert spesialgrensesnitt med antatt anleggsregister og GPS/bildeopplasting for felt:** Høy risiko for feil domeneantakelser (`AVV-005`) før vi har snakket med feltpersonell.
- **Forankre grensesnittene i verifiserte styrings-use-cases (`UC-L1`–`UC-L4`) og tydelig dataminimering:** Utforme `/web/ledelse` som et visuelt situasjonsbilde med kontekst og grafer (innmeldt vs. lukket trend, områdebelastning per alvorlighet, visuelt statusløp og handlingskø), forenkle `/web/` ved å skjule avanserte databasefiltre bak «Flere filtre», og avgrense `FELTTEKNIKER` på serversiden til egne oppdrag + steds-/duplikatkontroll med myk stedsstruktur (`stederPerOmrade`).

### Valg
Vi forankrer grensesnittene direkte i de fire domene-use-casene for ledelse/koordinering (`UC-L1`–`UC-L4` i [`docs/02b-brukerreiser.md`](./02b-brukerreiser.md)), erstatter nakne tabeller i `/web/ledelse` med inline SVG-/CSS-grafer uten nye eksterne biblioteker, forenkler `/web/` til operativt verktøy fremfor databasevisning, og håndhever serverside dataminimering for `FELTTEKNIKER`.

### Konsekvens
- Kravspesifikasjonen er oppdatert kontrollert til **v1.1** med full sporbarhet til `ADR-006`, `AVV-005`, `UC-L1`–`UC-L4` og `TC-13`.
- Ledelsen får umiddelbart svar på hva som brenner, hvor flaskehalsene sitter, hvilket område som har størst trykk og om etterslepet vokser — uten å navigere i filter-dropdowns.
- Eventuelle justeringer og nye bestillinger fra kunden i oppfølgingsmøtet kl. 12:30 logges som formelle `END-*` (v1.2).

---

## ADR-007: Utvidelse til v1.2 etter oppfølgingsmøte — komponentregister, beskrevne oppdrag og sikker vedleggslagring (`END-01`–`END-03`)

### Status
Akseptert (2026-12-02)

### Problem
I oppfølgingsmøtet 2. desember bekreftet kunden retningen for RailTrack, men avklarte tre sentrale driftsregler som krevde utvidelse av datamodell, API og brukerflyt (og som samtidig lukker `AVV-005`):
1. Felttekniker trenger **bilder og dokumenter** (PDF/foto) på avvik (`END-01`).
2. **Hele systemet er beskrevet**, ingen avvik skjer ad-hoc, og hvert avvik viser alltid til en **komponent som inspiseres** — lokasjon er dermed en egenskap på komponenten, ikke fritekst (`END-02`).
3. Felttekniker **sendes aldri på et oppdrag som ikke er beskrevet** (`END-03`), og det må være tydelig i brukerflyten hvordan et avvik oppstår (enten fra et beskrevet inspeksjonsoppdrag eller direkte fra en inspisert komponent i komponentregisteret). I tillegg skal prosjektet videreføres etter samlingsuke 49.

### Alternativer
- **Alternativ A — Lokal fillagring på disk (`./uploads/`) + fritekstfelt for komponentkode:** Raskt lokalt, men brekker i Docker/Testcontainers/sky-migrering, krever separat backup og gir svak referanseintegritet på komponenter.
- **Alternativ B — Normalisert 9-tabellsmodell i 3NF (`komponenter`, `inspeksjonsoppdrag`, `avvik_vedlegg` med `BYTEA`) + serverside validering av `oppdragsbeskrivelse`:** Alt lagres atomisk og portabelt i PostgreSQL (Flyway `V7`), full referanseintegritet (`FOREIGN KEY`, `ON DELETE RESTRICT`, `CHECK`), enkel fremtidig migrering av binærdata til objektlagring (S3/Azure Blob) bak samme `VedleggRepository`-grensesnitt etter uke 49.

### Valg
Vi velger **Alternativ B**:
1. **Komponentregister (`komponenter`):** Unik komponentkode, navn, `omrade_id`, `kategori_id`, fast `sted` og beskrivelse. Når et avvik knyttes til en `komponent_id`, arves område, kategori og sted deterministisk fra komponenten, og duplikatkontroll treffer eksakt på samme komponent.
2. **Beskrevne oppdrag (`inspeksjonsoppdrag` + `avvik.oppdragsbeskrivelse`):**
   - Egen tabell `inspeksjonsoppdrag` lar driftskoordinator/feltingeniør opprette beskrevne inspeksjonsoppdrag på en komponent og tildele dem til felttekniker; felttekniker kan melde avvik direkte fra inspeksjonsoppdraget (koblet via `avvik.inspeksjonsoppdrag_id`) eller direkte fra en komponent i komponentregisteret.
   - Tildeling av et avvik (utbedringsoppdrag) til `FELTTEKNIKER` håndheves på serversiden (`AvvikService`) til å kreve ikke-tom `oppdragsbeskrivelse` (eller registrert `Teknisk tiltak`), ellers returneres `400 Bad Request`.
3. **Sikker vedleggslagring (`avvik_vedlegg`):** Binære bilder (`image/jpeg`, `image/png`, `image/webp`) og PDF-dokumenter (`application/pdf`) inntil 5 MB lagres som `BYTEA` i PostgreSQL med MIME-hviteliste, filsignatursjekk (magic bytes), sanitert filnavn, autentisert nedlasting med RBAC-kontroll og `X-Content-Type-Options: nosniff`.

### Konsekvens
- Datamodellen utvides kontrollert fra 6 til **9 tabeller i 3NF** via fremoverkompatibel Flyway-migrering `V7` (uten å endre `V1`–`V6`).
- Brukerflyten i `/felt/` starter nå i **«Mine oppdrag»** (beskrevne inspeksjons- og utbedringsoppdrag) kombinert med **«Komponenter & meld avvik»** — aldri i et tomt ad-hoc-skjema.
- Løsningen gir en ren, portabel og testet grunnmur klar for videreutvikling etter samlingsuke 49 (f.eks. ekstern anleggsregister-synk eller skylagring bak samme repository-grensesnitt).

---

## ADR-008: Ren v2-arkitektur på `feat/clean-v2` — Lean flytstyring (WIP = 1), package-by-feature og type-drevet Java 25

### Status
Akseptert til designport og multiagent-triagering (2026-12-03) — `prototype-v1.2` er sikret urørt som git-tag på `main` (`655e950`).

### Problem
Den funksjonelle prototypen (`prototype-v1.2`) bekreftet domeneforståelse, databasekontrakt og kundebehov (`BR-1`–`BR-8`, `END-01`–`END-03`), men har typisk prototypegjeld etter rask sprintutvikling:
1. **UX/flyt:** Felttekniker eksponeres for to lange lister + filterfelt i stedet for koordinatordrevet fokus, og Driftskoordinator mangler en visuell flyttavle for å avdekke flaskehalser i oppdragskøen.
2. **Kodekvalitet (Okhravi / Wlaschin):** Monolittiske view-klasser (`AvvikOversiktView` ~850 linjer), én stor service (`AvvikService`), én «sekk» med 22 records (`RailTrackModels`), flate lag-pakker og runtime `if`-sjekker i stedet for sterke domenetypesjekker og smale porter.

### Alternativer
- **Alternativ A — Flikke videre på `prototype-v1.2`:** Lav kortsiktig innsats, men viderefører God-klasser, anemic domene og suboptimalt felt-/koordinator-UX.
- **Alternativ B — Ren nybygging på egen gren (`feat/clean-v2`) med `prototype-v1.2` som sikkerhetsnett:** Bygger rent fra bunnen av på samlet `V1`/`V2`-skjema, styrt av raffinerte brukerreiser, Lean/Kanban-praksis, package-by-feature, type-drevet Java 25-domenekjerne og komposisjonsbasert UI — og merges inn i `main` kun når alle tester og visuell kontroll er grønne.

### Valg
Vi velger **Alternativ B**:
1. **Lean-inspirert flytstyring & ISO 55000 i UX (designhypotese utledet fra `BR-2`, `BR-4` og `A1`/`A3`):**
   - **Felttekniker (`/felt/`):** Koordinatordrevet **Fokuskort** (`WIP = 1` som visningsregel, ikke hard lås) med deterministisk prioritering (**1) Utbedring** etter alvorlighet → **2) Inspeksjon** etter `Pågår`/planlagt dato), eksplisitt *Start utbedring* (`Tildelt → Under utbedring`) før *Til kontroll*, sammenleggbar *Neste i køen* (ved blokkering), og sekundær fane *Komponenter*.
   - **Driftskoordinator (`/web/` & `/web/inspeksjoner`):** Visuell **Flyttavle** (5 aktive kolonner med antall + eldste alder og merke `✓ Godkjent av kvalitet` i `Til kontroll`) med ett-klikk bytte til **Tabellvisning** (inkl. lukkede), sidestilt detaljpanel og eget menypunkt `/web/inspeksjoner`.
   - **Tydelig arbeidsdeling via konfigurerbar `Driftsmodell` (Strategy Pattern — håndterer kundeusikkerhet mellom to løp uten kodeendring):**
     - `railtrack.driftsmodell=KOORDINATOR_STYRT` *(anbefalt standard / Scenario A)*: Feltingeniør og Driftskoordinator kan skrive `Oppdragsbeskrivelse` og laste opp dokumenter; **kun Driftskoordinator** tildeler oppdrag, sender ut inspeksjonsoppdrag og lukker (`A3`).
     - `railtrack.driftsmodell=FELTINGENIOR_UTVIDET` *(alternativt løp / Scenario B)*: Både Driftskoordinator og Feltingeniør kan tildele oppdrag, sende ut inspeksjonsoppdrag og lukke etter kontroll.
     - Alle lag (REST API, domenekjerne og Vaadin UI) spør kun `TilgangsKontroll.harTilgang(rolle, handling)` — aldri hardkodede rollesjekker — slik at kunden kan bytte løp med én miljøvariabel (`RAILTRACK_DRIFTSMODELL`) uten omskriving. Begge løp dekkes av enhetstester.
   - **Øvrige roller (sikkert utledet, ingen gjetting):** Geolog (fagkø), Kvalitetsingeniør (kontrollkø), Ledelse (kundegodkjent `/web/ledelse`).
2. **Package-by-feature & presis type-drevet domenekjerne (Java 25 — justert etter designport-triagering):**
   - Feature-pakker: `komponent`, `inspeksjon`, `avvik`, `vedlegg`, `statistikk`, `bruker`, `web`.
   - *Parse, Don't Validate* der reglene faktisk bor: verditypene **`Tildeling`** (avviser `Felttekniker` uten gyldig `Oppdragsbeskrivelse` ved konstruksjon), **`Oppdragsbeskrivelse`**, **`KomponentKode`** og **`VedleggFil`** (MIME + magic bytes + ≤ 5 MB) — samt ren `Statusovergang.utfor(fra, til, rolle)` på `AvvikStatus` (unngår unødig mapping av 6 sykliske tilstands-records og `_Avoid_`-ordet «tilstand»).
   - Kun målrettede lagringsporter med ekte verdi (**`VedleggLagring`** for fremtidig S3 og **`AvvikLager`** for raske domene-enhetstester uten Spring).
3. **Komposisjonsbasert UI & ren database:**
   - Små, sammenhengende Vaadin-komponenter (< ~200 linjer per klasse) og modulære ES-moduler i `/felt/`.
   - Samlet ren `V1__init_schema.sql` (9 tabeller i 3NF + immutability-trigger, med seksjonskommentarer som bevarer sporbarhet til `END-01`–`END-03`) og `V2__seed_data.sql` for rent Docker-nybygg (`prototype-v1.2` bevarer `V1`–`V7`-historikken).

### Konsekvens og kuttgrense
- Null risiko for torsdagens demonstrasjon (`prototype-v1.2` er låst på `main`; `feat/clean-v2` merges kun når `TC-01`–`TC-19`, enhetstester og visuell kontroll er grønne).
- Raske domene-enhetstester (`TC-17`–`TC-19` uten Spring) + fulle Testcontainers-integrasjonstester (`TC-01`–`TC-16`).
- Sterk, etterprøvbar arkitekturhistorie for både salgspitch og fredagens fagsamtale.
