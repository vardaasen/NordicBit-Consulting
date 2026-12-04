# Systemdokumentasjon — RailTrack (Bane NOR)

**Konsulentselskap:** NordicBit Consulting  
**Versjon:** 2.0 (04.12.2026 — synkronisert med rent domenenybygg `v2.0` på `feat/clean-v2`, 9-tabells 3NF-modell, `END-01`–`END-03` og `ADR-008`)  
**Sporbarhet:** [`docs/02-kravspesifikasjon.md`](./02-kravspesifikasjon.md) (v2.0), [`docs/05-oppfolgingsmote.md`](./05-oppfolgingsmote.md), [`docs/02b-brukerreiser.md`](./02b-brukerreiser.md) (`UJ-01`–`UJ-06`), [`docs/decisions.md`](./decisions.md) (`ADR-004`–`ADR-008`)

---

## 1. Overordnet systemarkitektur (målarkitektur v2 på `feat/clean-v2` — Package-by-feature & type-drevet domenekjerne, `ADR-008`)

RailTrack struktureres som en **domene- og type-drevet modulær monolitt i Java 25 (Spring Boot 4.2.0)** med **package-by-feature** og målrettede **lagringsporter** (`VedleggLagring` og `AvvikLager` — uten grunne 1:1-porter der én konkret klasse holder). Både **webapplikasjonen (Vaadin 25.3.7 Flow)** og **mobilapplikasjonen (selvstendig PWA under `/felt/` med koordinatordrevet Fokuskort)** bruker samme domenekjerne, samme serverside RBAC og samme **PostgreSQL 17**-database (9 tabeller i 3NF).

```mermaid
flowchart TD
    subgraph Klienter["Klientlag (tynne skall)"]
        WEB["Vaadin 25 Web (/web/*)<br/>Flyttavle ↔ Tabell + Sidestilt panel<br/>/web/inspeksjoner · /web/ledelse"]
        APP["Mobil-PWA (/felt/)<br/>Fokuskort (WIP = 1) · Neste i køen<br/>Komponentregister · Foto/PDF"]
    end

    subgraph Features["Feature-moduler (no.nordicbit.railtrack.*)"]
        BRUK["bruker<br/>Autentisering · BCrypt · TilgangsKontroll (RBAC)"]
        KOMP["komponent<br/>KomponentKode · KomponentLager"]
        INSP["inspeksjon<br/>Inspeksjonsoppdrag · Oppdragsbeskrivelse"]
        AVV["avvik (Type-drevet kjerne)<br/>AvvikStatus · Statusovergang · Tildeling · AvvikLager (port)"]
        VED["vedlegg<br/>VedleggFil (MIME + magic bytes) · VedleggLagring (port)"]
        STAT["statistikk<br/>12-mnd sesong × fag (COUNT DISTINCT)"]
    end

    subgraph Adaptere["Infrastruktur & persistering"]
        API["REST API (/api/* · JSON & Multipart)<br/>Tynne kontrollere per feature · ApiExceptionHandler"]
        JDBC["PostgreSQL JdbcClient-adaptere<br/>100 % parameterisert SQL"]
        DB[("PostgreSQL 17 (ren V1 + V2)<br/>9 tabeller (3NF) · CHECK · Immutability-trigger")]
    end

    APP -->|"HTTP / JSON & Multipart"| API
    API --> BRUK
    WEB --> BRUK
    BRUK --> AVV
    BRUK --> INSP
    BRUK --> VED
    BRUK --> STAT
    AVV --> KOMP
    INSP --> KOMP
    AVV --> JDBC
    INSP --> JDBC
    VED --> JDBC
    KOMP --> JDBC
    STAT --> JDBC
    JDBC -->|"Parameterisert SQL"| DB
```

### Type-drevet statusflyt og tildelingsvern (`AvvikStatus` + `Statusovergang` + `Tildeling`)

```mermaid
stateDiagram-v2
    [*] --> Registrert : Meld avvik på beskrevet Komponent\n(fra Inspeksjonsoppdrag eller Komponentregister)
    Registrert --> Tildelt : Driftskoordinator oppretter Tildeling\n[Tildeling krever gyldig Oppdragsbeskrivelse ved Felttekniker]
    Registrert --> UnderVurdering : Tverrfaglig vurdering startet
    Tildelt --> UnderVurdering : Feltingeniør / Geolog vurderer
    Tildelt --> UnderUtbedring : Felttekniker trykker 'Start utbedring'
    UnderVurdering --> UnderUtbedring : Tiltak & Oppdragsbeskrivelse klar
    UnderVurdering --> TilKontroll : Direkte dokumentasjon klar
    UnderUtbedring --> UnderVurdering : Behov for ny fagavklaring
    UnderUtbedring --> TilKontroll : Utført arbeid + foto/PDF dokumentert
    TilKontroll --> UnderUtbedring : Kvalitetsingeniør returnerer med begrunnelse
    TilKontroll --> Lukket : Driftskoordinator lukker (etter Kvalitetskontroll)
    Lukket --> [*]
```

### Dataflyt ved eksempel («Felttekniker melder avvik fra inspeksjonsoppdrag med bilde»)
1. Driftskoordinator oppretter et beskrevet **inspeksjonsoppdrag** (`POST /api/inspeksjonsoppdrag`) på en konkret **komponent** (f.eks. `SPV-104`) tildelt felttekniker.
2. Felttekniker åpner `/felt/`, ser oppdraget under **Mine oppdrag**, velger **«Meld avvik på komponenten»**, og PWA kaller `GET /api/avvik/duplikater?komponentId=...` for eksakt duplikatkontroll på den komponenten.
3. Ved innsending sender PWA `POST /api/avvik` med `komponentId` og `inspeksjonsoppdragId` (område, kategori og sted utledes deterministisk fra komponenten i `AvvikTjeneste`), og laster deretter opp bilde/PDF via `POST /api/avvik/{id}/vedlegg` (multipart).
4. `AvvikTjeneste` lagrer avvik, initial historikk og eventuelt validert vedlegg innenfor SQL-transaksjoner i PostgreSQL. Avviket er umiddelbart synlig for driftskoordinator, fagpersoner og ledelse i `/web/`.

---

## 2. Teknologivalg og begrunnelse (`ADR-004`, `ADR-007`)

| Lag | Valgt teknologi | Faglig begrunnelse |
| :--- | :--- | :--- |
| **Språk & kjøretid** | **Java 25** *(kompilert til release 25; kjørt lokalt på Temurin OpenJDK 27 / CI Java 25)* | Sterk statisk typing, høy lesbarhet og god egnethet for tydelige domenetypesjekker og langsiktig forvaltning. |
| **Backend & REST API** | **Spring Boot 4.2.0** (Spring Web, Security, Validation, JDBC) | Strukturert lagdeling, innebygd BCrypt-hashing, sesjonsrotasjon og ren REST-/sikkerhetskonfigurasjon. |
| **Webapplikasjon** | **Vaadin 25.3.7 (Flow)** | Komponentrikt og responsivt webgrensesnitt med Bane NORs fargeprofil, direkte filopplasting og inline SVG-grafer. |
| **Mobilapplikasjon** | **Egen selvstendig PWA (`/felt/`)** (HTML5, CSS3, ES-moduler, `manifest.webmanifest`, Service Worker) | Skreddersydd oppdrags- og komponentflyt for felttekniker som kaller `/api/*` direkte over HTTP/JSON og multipart. |
| **Database** | **PostgreSQL 17** (Docker Compose + konsoliderte **Flyway `V1`+`V2`**) | Ekte, strenge datatyper (`BIGINT`, `VARCHAR`, `BYTEA`, `DATE`, `TIMESTAMPTZ`, `CHECK`, `FOREIGN KEY`), uforanderlighetstrigger og portabel lagring. |
| **Testing** | **JUnit 5 + Spring MockMvc + Testcontainers (PostgreSQL 17)** | Kjører automatiske integrasjons-, RBAC-, sikkerhets- og regresjonstester mot en ekte, isolert PostgreSQL-instans. |

---

## 3. Normalisert ER-datamodell (3NF — 9 tabeller, `ADR-005`, `ADR-007` & `ADR-008`)

Datamodellen er konsolidert i v2.0 til **9 normaliserte tabeller i 3NF** (Flyway `V1__init_schema.sql` + `V2__seed_data.sql`; historisk utviklet via `V1`–`V7` i `prototype-v1.2`):
- **`omrader`** lagrer de tre faste geografiske områdene (`Område 1`, `Område 2`, `Område 3`).
- **`kategorier`** lagrer de fem kundebekreftede fagkategoriene (*Spor*, *Signal*, *Kontaktledning*, *Grunnforhold og ras*, *Sikkerhet og anlegg*).
- **`brukere`** lagrer autentiseringsdata (`epost` unik, `passord_hash` med BCrypt) og `rolle` (`CHECK`-begrenset til de 6 rollene).
- **`komponenter`** *(ny i v1.2, `END-02`)* beskriver jernbanesystemets komponenter (`kode` unik, `navn`, `omrade_id`, `kategori_id`, fast `sted`, `beskrivelse`). Hvert avvik peker til komponenten som inspiseres; lokasjon er dermed en egenskap på komponenten.
- **`inspeksjonsoppdrag`** *(ny i v1.2, `END-03`)* lagrer beskrevne inspeksjonsoppdrag på en komponent tildelt en felttekniker (`beskrivelse` `NOT NULL`, `CHECK (length(trim(beskrivelse)) >= 5)`).
- **`avvik`** lagrer selve avviket med fremmednøkler til `omrader`, `kategorier`, `komponenter` (`komponent_id`), valgfritt `inspeksjonsoppdrag` (`inspeksjonsoppdrag_id`), `innmelder_id`, `ansvarlig_id` samt `oppdragsbeskrivelse` *(påkrevd ved utbedringstildeling til felttekniker, `END-03`)*.
- **`faglige_vurderinger`** (1:N mot `avvik`) for tverrfaglig samarbeid i samme avvik.
- **`avvik_vedlegg`** *(ny i v1.2, `END-01`)* lagrer validerte bilder (JPG/PNG/WebP) og PDF-dokumenter (`BYTEA`, maks 5 MB) knyttet til avvik med opplaster og tidsstempel.
- **`avvik_historikk`** (1:N mot `avvik`) lagrer alle endringer uforanderlig (beskyttet av PostgreSQL `BEFORE UPDATE OR DELETE`-trigger i `V3`).

```mermaid
erDiagram
    OMRADER {
        bigint omrade_id PK
        varchar navn UK
        varchar beskrivelse
    }

    KATEGORIER {
        bigint kategori_id PK
        varchar navn UK
    }

    BRUKERE {
        bigint bruker_id PK
        varchar navn
        varchar epost UK
        varchar passord_hash
        varchar rolle
        boolean aktiv
        timestamptz opprettet_tid
    }

    KOMPONENTER {
        bigint komponent_id PK
        varchar kode UK
        varchar navn
        bigint omrade_id FK
        bigint kategori_id FK
        varchar sted
        text beskrivelse
        boolean aktiv
    }

    INSPEKSJONSOPPDRAG {
        bigint oppdrag_id PK
        bigint komponent_id FK
        bigint tildelt_til_id FK
        bigint opprettet_av_id FK
        varchar tittel
        text beskrivelse
        varchar status
        date planlagt_dato
        timestamptz opprettet_tid
    }

    AVVIK {
        bigint avvik_id PK
        bigint omrade_id FK
        bigint kategori_id FK
        bigint komponent_id FK
        bigint inspeksjonsoppdrag_id FK
        bigint innmelder_id FK
        bigint ansvarlig_id FK
        varchar tittel
        varchar sted
        text beskrivelse
        text oppdragsbeskrivelse
        varchar alvorlighetsgrad
        varchar status
        boolean arkivert
        timestamptz opprettet_tid
        timestamptz oppdatert_tid
        timestamptz lukket_tid
    }

    FAGLIGE_VURDERINGER {
        bigint vurdering_id PK
        bigint avvik_id FK
        bigint forfatter_id FK
        varchar vurderingstype
        text innhold
        timestamptz opprettet_tid
    }

    AVVIK_VEDLEGG {
        bigint vedlegg_id PK
        bigint avvik_id FK
        bigint opplastet_av_id FK
        varchar filnavn
        varchar innholdstype
        int storrelse_bytes
        bytea data
        timestamptz opprettet_tid
    }

    AVVIK_HISTORIKK {
        bigint historikk_id PK
        bigint avvik_id FK
        bigint endret_av_id FK
        varchar felt
        varchar gammel_verdi
        varchar ny_verdi
        varchar kommentar
        timestamptz endret_tid
    }

    OMRADER ||--o{ KOMPONENTER : "inneholder"
    KATEGORIER ||--o{ KOMPONENTER : "klassifiserer"
    KOMPONENTER ||--o{ INSPEKSJONSOPPDRAG : "inspiseres via"
    BRUKERE ||--o{ INSPEKSJONSOPPDRAG : "tildeles / oppretter"
    KOMPONENTER |o--o{ AVVIK : "har avvik"
    INSPEKSJONSOPPDRAG |o--o{ AVVIK : "avdekker"
    OMRADER ||--o{ AVVIK : "inneholder"
    KATEGORIER ||--o{ AVVIK : "klassifiserer"
    BRUKERE ||--o{ AVVIK : "melder / er ansvarlig for"
    AVVIK ||--o{ FAGLIGE_VURDERINGER : "har"
    BRUKERE ||--o{ FAGLIGE_VURDERINGER : "skriver"
    AVVIK ||--o{ AVVIK_VEDLEGG : "har vedlegg"
    BRUKERE ||--o{ AVVIK_VEDLEGG : "laster opp"
    AVVIK ||--o{ AVVIK_HISTORIKK : "sporer"
    BRUKERE ||--o{ AVVIK_HISTORIKK : "registrerer"
```

*Merk om 3NF, integritet og videreutvikling:*
- Prioritetssortering skjer deterministisk med `CASE` i SQL (ingen transitivt avhengig rang-kolonne).
- Alle sesong- og periodeaggregeringer benytter `COUNT(DISTINCT ...)` for å utelukke kartesisk duplisering ved `JOIN` mot dataserier (verifisert ved regresjonstest i `TC-13`).
- `ON DELETE RESTRICT` + PostgreSQL-trigger på `avvik_historikk` garanterer uforanderlig sporbarhet.
- `avvik_vedlegg` ligger bak porten `VedleggLagring` (`PostgresVedleggLagring`), slik at binærdata sømløst kan flyttes til objektlagring (S3/Azure Blob) i videreutviklingen etter uke 49 uten å endre API eller klienter.

---

## 4. Datastrukturer, algoritmer og effektivitet

- **Filtrering, sortering og aggregering i SQL:** Filtrering (`WHERE`), prioritets-sortering (`ORDER BY CASE ...`) og nøkkeltall (`GROUP BY`) utføres i PostgreSQL støttet av B-tree-indekser på `(omrade_id, status, arkivert)`, `(komponent_id)`, `(tildelt_til_id, status)` og `(avvik_id)` ($O(\log n)$).
- **Komponentbasert duplikatdeteksjon (`END-02`):** Prioriterer eksakt treff på åpne avvik med samme `komponent_id` først, etterfulgt av relaterte åpne avvik på samme sted/kategori i samme område.
- **Tjenestelagets datastrukturer:** `Map<Rolle, Set<Handling>>` for $O(1)$ RBAC-oppslag, `Map<AvvikStatus, Set<AvvikStatus>>` for lovlige statusoverganger, og uforanderlige Java `record`-DTO-er.

---

## 5. Informasjonssikkerhet, filopplasting og RBAC

Sikkerhet håndheves på serversiden (aldri kun skjult i UI):
- **Passordlagring & sesjoner:** `BCryptPasswordEncoder` + sesjons-ID-rotasjon (`HttpServletRequest.changeSessionId()`) ved innlogging.
- **SQL-injection:** 100 % parameteriserte spørringer via Spring `JdbcClient`.
- **Sikker filopplasting (`END-01`):**
  - Kun hvitelistede MIME-typer (`image/jpeg`, `image/png`, `image/webp`, `application/pdf`).
  - Filsignaturkontroll (*magic bytes*) verifiserer at filinnholdet faktisk matcher oppgitt MIME-type (avviser f.eks. skript forkledd som `.png` eller `.pdf`).
  - Maksimal filstørrelse 5 MB (håndhevet både i Spring Multipart, applikasjonslag og PostgreSQL `CHECK`).
  - Filnavn saniteres (fjerner sti-separatorer og kontrolltegn).
  - Nedlasting krever autentisert sesjon + RBAC-kontroll, og returnerer `X-Content-Type-Options: nosniff` og trygg `Content-Disposition`.
- **Serverside dataminimering:** `FELTTEKNIKER` mottar kun egne aktive oppdrag og egne åpne avvik fra `GET /api/avvik` og `GET /api/inspeksjonsoppdrag`.
- **Kontinuerlig sikkerhetsskanning (GitHub Actions CI/Security + Dependabot):** Repoet kjører automatisert sikkerhets- og kvalitetspipeline i [`.github/workflows/ci-security.yml`](../.github/workflows/ci-security.yml) ved hver push og Pull Request: **Maven-tester** (PostgreSQL 17 Testcontainers), **Trivy** (CVE- og konfigurasjonsskanning av `pom.xml` og oppsett), **Semgrep** (SAST for Java og JavaScript) og **Gitleaks** (skanning av hele git-historikken for hemmeligheter), supplert med **Dependabot** ([`.github/dependabot.yml`](../.github/dependabot.yml)) og uavhengige kryssmodell-revisjoner (`Checkpoint 1`–`4`).
- **Trygg feilhåndtering:** Sentral `@RestControllerAdvice` returnerer konsistente JSON-feil (`400`, `401`, `403`, `404`, `413`, `500`) uten stack traces.

### RBAC-matrise (v2 — samstemt etter oppfølgingsmøte 2 og designport-triagering)

| Handling | Felttekniker | Feltingeniør | Geolog | Kvalitetsingeniør | Driftskoordinator | Ledelse |
| :--- | :---: | :---: | :---: | :---: | :---: | :---: |
| Se avviksliste, detaljer & historikk | Egne åpne/tildelte | ✓ | ✓ | ✓ | ✓ (full oversikt) | ✓ (lesemodus) |
| Se inspeksjonsoppdrag | Egne | ✓ | ✓ | ✓ | ✓ | ✓ |
| Opprette og sende ut inspeksjonsoppdrag (`END-03`) | – | – | – | – | ✓ | – |
| Registrere avvik på komponent + duplikatsjekk | ✓ | ✓ | ✓ | ✓ | ✓ | – |
| Laste opp bilder og dokumenter (`END-01`) | ✓ | ✓ | ✓ | ✓ | ✓ | – |
| Åpne/laste ned vedlegg på tilgjengelig avvik | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ |
| Legge inn faglig vurdering / utført arbeid | ✓ *(utført)* | ✓ *(teknisk)* | ✓ *(geologisk)* | ✓ *(kontroll)* | ✓ | – |
| Skrive/spisse teknisk oppdragsbeskrivelse | – | ✓ | – | – | ✓ | – |
| Endre status til *Under vurdering* | – | ✓ | ✓ | – | ✓ | – |
| Endre status til *Under utbedring / Til kontroll* | ✓ | ✓ | – | ✓ *(retur til utbedring)* | ✓ | – |
| Endre alvorlighet & tildele ansvarlig (`Tildeling`) | – | – | – | – | ✓ | – |
| Lukke avvik (`A3` — konfigurerbar i `TilgangsKontroll`) | – | – | – | – | ✓ | – |
| Myk-arkivere feilregistrering (`DELETE`) | – | – | – | – | ✓ | – |
| Se ledelsesoversikt & 12-mnd sesongstatistikk | – | – | – | ✓ | ✓ | ✓ |

---

## 6. Designsystem, Bane NOR fargeprofil og universell utforming

Begge grensesnitt (Vaadin-web og mobil-PWA) deler eksakte CSS-tokens fra `BaneNOR fargeprofil.pdf`:

| Token | Farge | HEX | Bruksområde | Kontrast mot hvit/tekst |
| :--- | :--- | :---: | :--- | :--- |
| `--bn-navy` | Marineblå | `#142B49` | Navigasjon, toppfelt, overskrifter | 14,3 : 1 mot `#FFFFFF` (AAA) |
| `--bn-blue` | Klar blå | `#005EB8` | Primærknapper, aktive faner, lenker | 6,4 : 1 mot `#FFFFFF` (AA+) |
| `--bn-blue-light` | Lys blå | `#E8F2FC` | Informasjonsfelt, oppdragsbeskrivelse, duplikatvarsel | 12,8 : 1 mot `#142B49` (AAA) |
| `--bn-white` | Hvit | `#FFFFFF` | Kort og hovedbakgrunn | — |
| `--bn-gray-bg` | Lys grå | `#F3F5F7` | Sekundær bakgrunn | 13,1 : 1 mot `#202B38` (AAA) |
| `--bn-text` | Mørk tekst | `#202B38` | Brødtekst og etiketter | 14,5 : 1 mot `#FFFFFF` (AAA) |

- **WCAG AA-kontrast (målt 04.12):** Hovedprofilen over (`14,3:1`, `6,4:1`, `12,8:1`, `13,1:1`, `14,3:1`) samt alle alvorlighets- og status-badges (`5,6:1`–`6,7:1`) oppfyller WCAG AA (`≥ 4,5:1`). En ærlig sluttrevisjon avdekket likevel 5 sekundære graf-/veikart-kombinasjoner i `LedelseDashboardView`/`styles.css` under `4,5:1`, 3 klikkbare `Div`-elementer uten tastaturhåndtering og ujevn typografisk skala — dokumentert som kjente UU-forbedringspunkter i [`docs/06-testdokumentasjon.md`](./06-testdokumentasjon.md#4-uu--kontrast--og-testbegrensninger-ærlig-revisjon-0412).
- **Fargeuavhengig formidling:** Alvorlighetsgrad og status vises alltid med **eksplisitt tekst og ikon/symbol**, ikke bare farge.
- **Tilstandshåndtering:** Alle visninger håndterer `Initial`, `Loading`, `Success`, `Empty` og `Error` tydelig.
