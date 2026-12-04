# Prosjektrapport — RailTrack (Bane NOR)

**Virksomhet:** Bane NOR *(fiktiv driftsavdeling — 45 ansatte på Område 1, 2 og 3)*  
**Prosjektnavn:** RailTrack — Digitalt system for teknisk avvikshåndtering  
**Konsulentselskap / deltaker:** NordicBit Consulting — Willads Storm-Ritter *(solo-leveranse, samlingsuke 49)*  
**Emner:** Programvareutvikling 2 — `01TD01C` Webutvikling · `01TD01D` Apputvikling · `01TD01E` Datastrukturer og databaser  
**Versjon og dato:** v2.0 — 4. desember 2026  
**Git-repositorium:** `https://github.com/vardaasen/NordicBit-Consulting` *(prototype låst på tag `prototype-v1.2`; v2.0 klargjort på `feat/clean-v2` for PR mot `main`)*

> **Om denne rapporten:** Denne samlede sluttrapporten følger strukturen i fagskolens prosjektmal (*Prosjekt fra A–Å*, kapittel 01–12) og binder sammen alle deldokumenter i `docs/` uten unødvendig duplisering. Alle data, brukere, komponenter og avvik er **100 % fiktive** (`@railtrack.example`, `AVV-002`).

---

## 01. Prosjektoversikt, mandat og sammendrag

| Område | Dokumentasjon |
| :--- | :--- |
| **Virksomhet og kontekst** | Fiktiv driftsavdeling i Bane NOR med 45 ansatte fordelt på tre geografiske driftsområder (**Område 1, 2 og 3**) og seks samarbeidende roller: *Felttekniker*, *Driftskoordinator*, *Feltingeniør*, *Geolog*, *Kvalitetsingeniør* og *Ledelse*. |
| **Problemstilling** | Teknisk avvikshåndtering skjer i dag fragmentert via e-post, regneark, telefon og papir, som gir dobbeltregistrering, manglende sporbarhet, tapt kontekst i felt og intet samlet styringsbilde. |
| **Mål og forventet kundeverdi** | Samle alle seks roller i én felles, sikker og sporbar arbeidsflate (mobil i felt + web på kontor/ledelse) mot én felles database, slik at avvik registreres på konkrete komponenter, beskrives før utsendelse og følges helt til lukking. |
| **Omfang og avgrensninger** | **Levert i v2.0:** Komplett backend/REST API, Vaadin Web (`/web/`, `/web/inspeksjoner`, `/web/ledelse`), Mobil-PWA (`/felt/`), 9-tabells 3NF PostgreSQL 17-database, RBAC, vedlegg med filsignaturkontroll, 20 automatiserte tester og CI/sikkerhetspipeline. **Avgrensning:** Frittstående applikasjon med syntetiske data — ingen eksterne systemintegrasjoner, varslingstjenester, ekstern fillagring eller offline-synk (`FR-12`). |
| **Forutsetninger** | Java 25+ (`./mvnw`) og Docker (PostgreSQL 17 / Testcontainers). Kartfliser krever nettilgang (OpenStreetMap + Kartverket NLOD). |

### Sammendrag
NordicBit Consulting har gjennom to kundemøter, to utviklingsfaser (`prototype-v1.2` → rent domenenybygg `v2.0`) og fire uavhengige kryssmodell-revisjoner levert **RailTrack** — en komplett, testet og sikker grunnmur for teknisk avvikshåndtering. Web- og mobilapplikasjonen deler samme Java 25 / Spring Boot 4.2 REST API og normaliserte PostgreSQL 17-database med fysisk uforanderlig endringshistorikk. Samtlige 20 automatiserte enhets- og integrasjonstester (`TC-01`–`TC-21`) er grønne, og statisk sikkerhetsskanning (Trivy, Semgrep, Gitleaks) viser 0 kritiske funn og 0 hemmeligheter. Kjente forbedringspunkter etter kodefrys (tre store Vaadin-klasser, fem sekundære kontrastavvik, tre klikkbare `Div`-elementer uten tastaturstøtte og manglende nettleser-E2E) er dokumentert åpent i del 10 og i [`docs/06-testdokumentasjon.md`](./06-testdokumentasjon.md).

---

## 02. Prosjektstyring, organisering og arbeidsmetode

Prosjektet er gjennomført individuelt (solo-konsulent, logget i [`AVV-003`](./deviations.md)) med tydelig ansvarsinndeling per fagområde (`01TD01C`, `01TD01D`, `01TD01E`), Kanban-tavle i GitHub Projects (`#6`, 5 kolonner inkl. `Review / Verifisering`) og fast ID-sporbarhet (`BR-* → FR-*/NFR-* → END-* → TC-*`, samt `ADR-*`, `AVV-*`, `KI-*`). Full organisering ligger i [`docs/00-prosjektorganisering.md`](./00-prosjektorganisering.md) og tidsstemplet arbeidslogg + fremdrifts-Hasse i [`docs/progress.md`](./progress.md).

| Milepæl | Plan / faktisk gjennomføring | Status / sporbarhet |
| :--- | :--- | :--- |
| Prosjektorganisering, repo, Kanban & prosjektskills | Man 30.11 | Ferdig (`ADR-001`–`003`, `Checkpoint 1`) |
| Kundemøte 1, kravspesifikasjon & 3NF-design | Tir 01.12 *(flyttet fra man, `AVV-004`)* | Ferdig (`BR-1`–`BR-8`, `ADR-004`/`005`, `Checkpoint 2`) |
| Vertikal MVP v1.0 (PostgreSQL, API, Web, PWA, 11/11 tester) | Tir 01.12 | Ferdig (`b39bb91`, `Checkpoint 3`) |
| Rolletilpassede brukerreiser, Oppfølgingsmøte 2 & `END-01`–`03` | Ons 02.12 | Ferdig (`ADR-006`/`007`, tag `prototype-v1.2`, 15/15 tester) |
| Rent domenenybygg v2.0, Banekart, CI/Security & salgspitch | Tor 03.12 | Ferdig (`ADR-008`, `AVV-006`, `Checkpoint 4`, 20/20 tester) |
| Fagsamtale, UX-post-mortem, kontrollflyt & sluttrapport | Fre 04.12 | Ferdig (`AVV-007`/`008`, `KI-014`, kodefrys) |

**Risiko- og avvikshåndtering:** Alle 8 prosess- og tekniske avvik (`AVV-001`–`AVV-008`) er dokumentert med tiltak i [`docs/deviations.md`](./deviations.md).

![Figur 1: Fremdrifts-Hasse for RailTrack — avhengighetsgraf fra prosjektorganisering til v2.0 og sluttinnlevering.](./figurer/figur-1-fremdrift-hasse.png)

---

## 03. Kundemøte 1 og behovskartlegging

Kundemøte 1 ble gjennomført tirsdag 1. desember før kravspesifikasjon, datamodell og teknologivalg ble låst. Møtet bekreftet åtte sentrale kundebehov (**`BR-1`–`BR-8`**): enkel innmelding i felt (`BR-1`), tverrområde-oversikt over Område 1–3 (`BR-2`), duplikatvarsel (`BR-3`), prioritering og ansvarsfordeling (`BR-4`), samarbeid mellom alle seks faggrupper på samme avvik (`BR-5`), kontrollert statusløp med uforanderlig historikk (`BR-6`), aggregert ledelsesoversikt uten individovervåking (`BR-7`), samt rollebasert sikkerhet og Bane NORs fargeprofil på både mobil og web (`BR-8`).

- **Vedlegg:** Komplett spørsmålsguide, referat, Hasse-beslutningskart og `BR-1`–`BR-8` i [`docs/01-kundemote.md`](./01-kundemote.md), og kanonisk domeneordliste i [`CONTEXT.md`](../CONTEXT.md).

---

## 04. Kravspesifikasjon og prioritering

Kravspesifikasjonen er utviklet kontrollert i tre versjoner (`v1.0` etter kundemøte 1 → `v1.1` etter brukerreiseanalyse `UJ-01`–`UJ-06` / `UC-L1`–`UC-L4` → `v1.2`/`v2.0` etter endringsbestillingene `END-01`–`END-03`) med streng MoSCoW-prioritering og testbare akseptansekriterier:

- **Funksjonelle krav (`FR-1`–`FR-13`):** Samtlige **Must**- og **Should**-krav er oppfylt (komponentbasert registrering, søk/filter/sortering, eksakt duplikatkontroll, tildeling med påkrevd oppdragsbeskrivelse, tverrfaglige vurderinger, lovlige statusoverganger, uforanderlig historikk, ledelsesstatistikk inkl. 12-mnd sesonggraf, mobil feltflyt, myk arkivering, sikker bilde-/PDF-opplasting og beskrevne inspeksjonsoppdrag).
- **Ikke-funksjonelle krav (`NFR-1`–`NFR-6`):** Sikkerhet/RBAC, inndatavalidering, 3NF-dataintegritet, 100 % fiktive data og dokumentasjon er verifisert; for `NFR-5` (UU/offline) er hovedprofilen oppfylt mens kjente UU-avvik og offline-kø er dokumentert åpent.
- **Brukerhistorier og brukerreiser:** `BH-01`–`BH-06`, styrings-use-cases `UC-L1`–`UC-L4` og brukerflytdiagrammer `UJ-01`–`UJ-06`.
- **Vedlegg:** [`docs/02-kravspesifikasjon.md`](./02-kravspesifikasjon.md) og [`docs/02b-brukerreiser.md`](./02b-brukerreiser.md).

---

## 05. Systemdesign og arkitektur

RailTrack v2.0 er bygget som en modulær klient-server-applikasjon med én kilde til sannhet (`ADR-004`, `ADR-008`):

- **Teknologistakk:** Java 25, Spring Boot 4.2.0, Vaadin 25.3.7 Flow (`/web/*`), frittstående Mobil-PWA (`/felt/`, ES-moduler over `/api/*`), PostgreSQL 17, Flyway og `JdbcClient` (parameterisert SQL).
- **Package-by-feature:** 8 pakker organisert etter forretningsområde (`avvik`, `inspeksjon`, `komponent`, `vedlegg`, `bruker`, `statistikk`, `felles`, `web`) med 65 Java-filer (`7 472` linjer).
- **Domene- og type-drevet kjerne:**
  - *Parse, Don't Validate*-verdityper (`KomponentKode`, `Oppdragsbeskrivelse`, `VedleggFil`, `Tildeling`) som håndhever invarianter i kompakt konstruktør.
  - 7 `enum`-er for lukkede regelsett (`AvvikStatus`, `Alvorlighetsgrad`, `Vurderingstype`, `Rolle`, `Handling`, `Driftsmodell`, `InspeksjonStatus`), mens `Omrade` og `Kategori` ligger i databasen som utvidbare grunndata.
  - Kun to målrettede lagringsporter (`VedleggLagring` for eventuell fremtidig ekstern fillagring og `AvvikLager`), for å unngå grunne 1:1-interfaces (`KI-011`).
  - Konfigurerbar driftsmodell (`RAILTRACK_DRIFTSMODELL`: `KOORDINATOR_STYRT` vs. `FELTINGENIOR_UTVIDET`) implementert som en `EnumMap`-matrise i `TilgangsKontroll` (`O(1)`-oppslag) uten kodeendring.
- **Vedlegg:** Full arkitektur, ER-diagram og sikkerhetsdesign i [`docs/03-systemdokumentasjon.md`](./03-systemdokumentasjon.md), REST-kontrakt i [`docs/04-api-dokumentasjon.md`](./04-api-dokumentasjon.md) og arkitekturbeslutninger i [`docs/decisions.md`](./decisions.md).

![Figur 2: Overordnet systemarkitektur i v2.0 — klientlag, 6 feature-pakker, målrettede lagringsporter og PostgreSQL 17.](./figurer/figur-2-systemarkitektur.png)

---

## 06. Web- og applikasjonsutvikling

Begge klientene bruker felles forretningsregler, sesjon og database, men er skreddersydd til hvert sitt arbeidsmiljø:

- **Webapplikasjon (`/web/`, Vaadin 25 — `01TD01C`):**
  - **Driftskoordinator (`UJ-02`):** Lander i interaktivt **Banekart** (lokalt vendoret Leaflet 1.9.4 over OpenStreetMap + Kartverket NLOD i lagvelger) over alle 15 komponenter i Område 1–3, med ett-klikks veksling til **5-kolonners Flyttavle** og **sorterbar tabell**, fokusert tildelingsguide (`! Må tildeles`) med faggruppe-anbefaling og 3-stegs instruksjonsveileder (vises kontekstuelt ved valg av `Felttekniker`), samt eget menypunkt for `/web/inspeksjoner`.
  - **Fagspesialister (`UJ-03`–`UJ-05`):** Rolletilpassede startkøer for *Feltingeniør*, *Geolog* (*Grunnforhold og ras*) og *Kvalitetsingeniør* (*Til kontroll*, med kompakt godkjennings-/returkjerne øverst i detaljpanelet).
  - **Ledelse (`UJ-06`, `/web/ledelse`):** Beslutningsguide øverst + 3 faner (*Arbeidsflyt & risikomatrise*, *Banekart & driftsområder*, *Sesong & planlegging* med 12-mnd sesong × fagkategori SVG-graf), aggregert uten individovervåking.
  - **Feilhåndtering (`AVV-007`):** Egen norsk `TilgangNektetView` ved rollekonflikt (`403`) med 1-klikks rollebytte.
- **Mobilapplikasjon (`/felt/`, Mobil-PWA — `01TD01D`):**
  - Modulære ES-moduler (`api.js`, `fokuskort.js`, `komponentView.js`, `felt.js`, `sw.js` v11) koblet direkte til `/api/*` over HTTP/JSON.
  - Koordinatorstyrt **Fokuskort (`WIP = 1` visningsregel)** med OpenStreetMap-minikart, km-posisjon, oppdragsbeskrivelse, bilder/PDF og én tydelig primærhandling per steg (*Start utbedring → Dokumenter utført og send til kontroll*).
  - **Låst feltflyt (`AVV-007`):** Toppfanen «Komponenter» er skjult for `Felttekniker` slik at avvik meldes direkte fra det tildelte inspeksjonsoppdraget med låst komponent og eksakt duplikatvarsel.

![Figur 3: Helhetsbrukerflyt mellom alle seks samarbeidende roller fra beskrevet inspeksjonsoppdrag til lukket avvik.](./figurer/figur-3-brukerflyt.png)

---

## 07. Datastrukturer og databaser

Databasen (`01TD01E`) kjører i **PostgreSQL 17** og er normalisert til **3. normalform (9 tabeller)** via konsoliderte Flyway-migreringer (`V1__init_schema.sql` og `V2__seed_data.sql`, speilet i `database/schema.sql` og `database/seed.sql`):

- **Tabeller:** `omrader`, `kategorier`, `brukere`, `komponenter`, `inspeksjonsoppdrag`, `avvik`, `faglige_vurderinger`, `avvik_historikk` og `avvik_vedlegg` (`BYTEA`).
- **Relasjonsintegritet:** Fremmednøkler med `ON DELETE RESTRICT`, `CHECK`-begrensninger på status/alvorlighetsgrad/rolle, myk arkivering (`arkivert = TRUE`), samt **PostgreSQL-trigger (`avvik_historikk_kun_tillegg`)** som blokkerer `UPDATE` og `DELETE` på historikktabellen direkte i databasen (`FR-7`, verifisert i `TC-12`).
- **Datastrukturer og algoritmer:** `EnumMap`/`EnumSet` gir `O(1)`-oppslag i statusgrafen og RBAC-matrisen; prioritetssortering skjer deterministisk i SQL med `CASE`-uttrykk uten transitivt avhengige rang-kolonner; statistikk aggregeres i PostgreSQL med `GROUP BY` og `COALESCE` uten kartesisk duplisering (`TC-13`).

![Figur 4: Normalisert ER-datamodell i 3. normalform (9 tabeller i PostgreSQL 17 med fremmednøkler og immutability-trigger).](./figurer/figur-4-er-modell-3nf.png)

---

## 08. Implementering, sikkerhet og personvern

- **Autentisering og tilgangsstyring:** Passord hashet med **BCrypt**, sesjons-ID-rotasjon ved innlogging (`changeSessionId()`), sentralisert server-side RBAC (`TilgangsKontroll`) og IDOR-vern (`AvvikTjeneste.krevInnsyn`) som hindrer at `Felttekniker` henter eller endrer andres avvik eller vedlegg (`403`).
- **Inndatavalidering og filkontroll:** Parameterisert SQL (`JdbcClient`), sentral `ApiExceptionHandler` uten stacktrace-lekkasje, streng MIME-hviteliste (`image/jpeg`, `image/png`, `image/webp`, `application/pdf`), filsignaturkontroll (*magic bytes*), 5 MB-grense, sanitert filnavn og `X-Content-Type-Options: nosniff`.
- **Personvern og fiktive data:** 100 % fiktive demodata (`@railtrack.example`, RFC 2606), dataminimering i felt og aggregert ledelsesstatistikk uten individmåling (AML/GDPR).
- **DevSecOps:** GitHub Actions (`.github/workflows/ci-security.yml`) er konfigurert for Maven-tester, **Trivy** (0 høye/kritiske CVE lokalt), **Semgrep** (0 funn lokalt) og **Gitleaks** (0 lekkasjer lokalt) ved push/PR, supplert med Dependabot.
- **Kjente tekniske begrensninger:** Løsningen er bygget som en frittstående leveranse med lokale demokontoer og HTTP lokalt (`localhost:8080`), vedlegg lagret i PostgreSQL (`BYTEA`) og Service Worker kun for app-skallet (uten offline-synk). I tillegg vokste tre Vaadin-klasser (`LedelseDashboardView` 879 l, `AvvikDetaljPanel` 756 l, `AvvikOversiktView` 708 l) over målgrensen i `ADR-008` og bør deles opp ved videreutvikling.

---

## 09. Oppfølgingsmøte og endringshåndtering

I oppfølgingsmøtet onsdag 2. desember ble prototypen demonstrert live og tre formelle endringsbestillinger ble vedtatt og implementert (lukket `AVV-005`):

| ID | Endringsbestilling | Implementert løsning | Status |
| :--- | :--- | :--- | :---: |
| **`END-01`** | Bilder og PDF-dokumenter på avvik | `avvik_vedlegg` (`BYTEA`), `VedleggLagring`-port, magic-bytes-sjekk, `nosniff`, opplasting/visning i `/felt/` og `/web/` | Ferdig (`TC-14`, `TC-17`) |
| **`END-02`** | 100 % beskrevet anlegg — ingen ad-hoc-lokasjoner | `komponenter`-tabell (15 komponenter med koordinater og km-posisjon), deterministisk arv og eksakt duplikatkontroll | Ferdig (`TC-15`) |
| **`END-03`** | Felttekniker sendes aldri på ubeskrevne oppdrag | `inspeksjonsoppdrag`-tabell + verditypen `Tildeling` som blokkerer tildeling til `Felttekniker` uten `Oppdragsbeskrivelse` (`400`) | Ferdig (`TC-16`, `TC-18`) |

- **Vedlegg:** Full konsekvensanalyse og møtereferat i [`docs/05-oppfolgingsmote.md`](./05-oppfolgingsmote.md) og [`ADR-007`](./decisions.md).

---

## 10. Testing, kravoppfyllelse og UU-revisjon

- **Automatisert testsuite (`./mvnw test`, kjørt 04.12):** **20 av 20 tester PASS** (0 feil, 0 kompilatoradvarsler) fordelt på 3 Spring-frie domene-enhetstester (`DomeneEnhetsTest`: `TC-17`–`TC-19`) og 17 dype integrasjonstester mot ekte PostgreSQL 17 via Testcontainers (`RailTrackIntegrationTest`: `TC-01`–`TC-16`, `TC-20` + `DriftsmodellUtvidetIntegrationTest`: `TC-21`, inkl. 6-rolle UI-instansiering).
- **Statisk sikkerhet & kvalitet:** Trivy `0` høye/kritiske CVE, Semgrep `0` funn (176 regler), Gitleaks `0` lekkasjer, `node --check` `0` feil på samtlige 5 PWA-moduler, og 4 uavhengige kryssmodell-revisjoner (`Checkpoint 1`–`4`).
- **Ærlig revisjon av begrensninger og UU (04.12):**
  - *Ikke automatisert:* Nettleser-E2E (Playwright) for Mobil-PWA JS og automatisert UU-skanner (Axe/Lighthouse); CLI-agenter har ikke tatt nettleser-skjermbilder.
  - *Målt WCAG 2.1-kontrast:* Hovedprofilen (`14,34:1`, `6,38:1`, `7,72:1`) og alle badges (`5,56:1`–`6,68:1`) består AA, men 5 sekundære graf-/veikart-elementer i `LedelseDashboardView`/`styles.css` ligger under `4,5:1` (`2,56:1`–`4,21:1`).
  - *Tastatur & typografi:* Tre klikkbare `Div`-elementer (`LedelseDashboardView` × 2, `FlyttavleKomponent` × 1) mangler `tabindex="0"`/`role="button"`, og antall inline `font-size`-verdier (12–17 størrelser) bør strammes til et fast 4–5-stegs typografisystem etter samlingsuken.
- **Vedlegg:** Full testprotokoll og revisjonsdetaljer i [`docs/06-testdokumentasjon.md`](./06-testdokumentasjon.md).

---

## 11. Salgspitch og overlevering

- **Installasjon og ren oppstart:** `docker compose down -v && docker compose up -d && ./mvnw spring-boot:run` (detaljert i [`README.md`](../README.md)).
- **Syntetiske demokontoer (passord `railtrack2026`):** `koordinator@`, `felttekniker@`, `feltingenior@`, `geolog@`, `kvalitet@`, `ledelse@railtrack.example`.
- **Presentasjon og talepunkter:** Ryddet salgspitch-manus med kravoppfyllelse og gjenstående risiko i [`docs/07-salgspitch.md`](./07-salgspitch.md) samt visuell 2-skjerms presentasjon i [`docs/RailTrack-Salgspitch.html`](./RailTrack-Salgspitch.html).
- **Mulig videreutvikling (dersom kunden tar løsningen videre):** Endelig valg av driftsmodell (`KOORDINATOR_STYRT` vs. `FELTINGENIOR_UTVIDET`), integrasjon mot eksisterende autentisering/anleggsregister, automatisk varsling, offline-støtte og UU-sluttjustering (`FR-12`).

---

## 12. Refleksjon, KI-bruk og konklusjon

Prosjektet utviklet seg fra tirsdag til fredag i praksis som én sammenhengende arbeidsøkt med løse overganger mellom dagene. Det ga svært høy teknisk fremdrift og komplett eierskap over kodebasen (gjennomgått i individuell fagsamtale), samtidig som det ga fem konkrete lærdommer for videre praksis:

1. **Kundemøte først, aldri utsett:** Å skyve kundemøte 1 fra mandag (`AVV-004`) ga unødig press tirsdag, men å vente med å låse skjema og stakk ga ren sporbarhet.
2. **To-fase-strategi (`prototype-v1.2` → `v2.0`):** Å låse en fungerende prototype som git-tag fjernet risiko da domenekjernen ble bygget rent fra bunnen av.
3. **Hard kodefrys og praktisk UX-testing før demo (`AVV-007`):** Automatiske backend-tester oppdager ikke delt nettlesersesjon, UX-støy eller kontrastbrudd i grafer.
4. **Streng grensevakt også i UI-laget:** Domenekjernen holdt høy kodekvalitet, men tre Vaadin-klasser vokste til 700–880 linjer under innspurten.
5. **Agentisk utvikling og kontrollflyt → initiativet til `fate-of-man` (`AVV-008`, `KI-001`–`KI-015`):** Multiagent-oppsettet og uavhengige checkpoints (`docs/agentisk-metode.md`) ga stor verdi og fanget reelle sikkerhetshull, men praksis avdekket også svakheter ved myke regler: kontraktsdrift i `CLAUDE.md`, overivrige agenter i subtraktive oppdrag, gjetting fremfor avklaring og udokumenterte UU-påstander. Dette ble direkte drivkraft for å starte eget kontrollflyt-verktøy (**`fate-of-man`**) for hardere, etterprøvbar styring i fremtidige prosjekter.

- **Vedlegg:** Komplett refleksjon i [`docs/refleksjonslogg.md`](./refleksjonslogg.md), KI-logg i [`docs/ki-logg.md`](./ki-logg.md) og 5-lags agentisk metode i [`docs/agentisk-metode.md`](./agentisk-metode.md).

### Konklusjon
**RailTrack v2.0** leverer en helhetlig, sikker, testet og godt dokumentert løsning som kombinerer webutvikling, apputvikling og relasjonsdatabaser i én felles plattform for Bane NORs driftsavdeling. Løsningen oppfyller samtlige funksjonelle `Must`- og `Should`-krav fra kundemøtene (mens kjente UU-avvik mot `NFR-5` er målt og dokumentert åpent), har 20/20 grønne automatiserte tester og 0 funn i lokal sikkerhetsskanning, og leveres med åpen og sporbar dokumentasjon over både oppnådde resultater og prioriterte forbedringspunkter.
