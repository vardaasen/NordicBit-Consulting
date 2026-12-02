# Systemdokumentasjon — RailTrack (Bane NOR)

**Konsulentselskap:** NordicBit Consulting  
**Versjon:** 1.0 (01.12.2026)  
**Sporbarhet:** [`docs/02-kravspesifikasjon.md`](./02-kravspesifikasjon.md), [`docs/02b-brukerreiser.md`](./02b-brukerreiser.md) (`UJ-01`–`UJ-06`), [`docs/decisions.md`](./decisions.md) (`ADR-004`, `ADR-005`)

---

## 1. Overordnet systemarkitektur

RailTrack er bygget som en **modulær monolitt i Java (Spring Boot 4.1.1)** med tydelig *Separation of Concerns*. Både **webapplikasjonen (Vaadin 25 Flow)** og **mobilapplikasjonen (selvstendig PWA under `/felt/`)** benytter samme backend-tjenestelag, samme sikkerhetsregler (RBAC) og samme **PostgreSQL**-relasjonsdatabase. Mobil-PWA-en og eksterne klienter/tester kommuniserer via det dokumenterte **REST API-et (`/api/*`, HTTP/JSON)**.

```mermaid
flowchart TD
    subgraph Klienter
        WEB["Webapplikasjon (Vaadin 25 Flow)<br/>Driftskoordinator · Fagpersoner · Ledelse"]
        APP["Mobilapplikasjon (PWA /felt/)<br/>Felttekniker ute i felt"]
    end

    subgraph SpringBoot["Backend — Spring Boot 4.1.1 (Java 25)"]
        API["REST API (/api/* · HTTP / JSON)<br/>Validering · Statuskoder · Session-cookie"]
        SEC["Sikkerhet (Spring Security + BCrypt)<br/>Autentisering · Serverside RBAC (6 roller)"]
        DOM["Domenetjeneste (AvvikService)<br/>Triagering · Duplikatsjekk · Historikk · Statistikk"]
        REPO["Datalag (JdbcClient · parameterisert SQL)<br/>JOIN · GROUP BY · Transaksjoner"]
    end

    DB[("PostgreSQL 17<br/>6 tabeller (3NF) · Strenge typer · Flyway")]

    APP -->|"HTTP / JSON (fetch)"| API
    API --> SEC
    WEB --> SEC
    SEC --> DOM
    DOM --> REPO
    REPO -->|"Parameterisert SQL"| DB
```

### Dataflyt ved eksempel («Felttekniker lagrer nytt avvik»)
1. Felttekniker fyller ut skjema i mobil-PWA (`/felt/`). Før lagring kaller PWA `GET /api/avvik/duplikater?omradeId=2&sted=...` og varsler dersom det allerede finnes åpne avvik i samme område/sted.
2. Ved innsending sender PWA `POST /api/avvik` (JSON) over samme autentiserte sesjon (`HttpOnly`-cookie).
3. Spring Security verifiserer identitet og rolle; serverside-validering kontrollerer obligatoriske felt og gyldige verdier (returnerer `400` ved feil).
4. `AvvikService` lagrer nytt avvik og oppretter første rad i `avvik_historikk` innenfor én **SQL-transaksjon** (`@Transactional`) via parameterisert SQL i PostgreSQL.
5. API-et returnerer `201 Created` med det lagrede avviket; det er umiddelbart synlig for driftskoordinator, feltingeniør, geolog, kvalitetsingeniør og ledelse i Vaadin-webapplikasjonen.

---

## 2. Teknologivalg og begrunnelse (`ADR-004`)

| Lag | Valgt teknologi | Faglig begrunnelse |
| :--- | :--- | :--- |
| **Språk & kjøretid** | **Java 25** (kjører på Temurin OpenJDK 27) | Sterk statisk typing, høy lesbarhet og standard i norsk samfunnskritisk infrastruktur (inkludert Bane NOR). |
| **Backend & REST API** | **Spring Boot 4.1.1** (Spring Web, Security, Validation, JDBC) | Produksjonsmoden arkitektur, innebygd BCrypt-hashing, tydelig lagdeling og varm lokal Maven-cache (`./mvnw`). |
| **Webapplikasjon** | **Vaadin 25.2.8 (Flow)** | Komponentrikt, responsivt og universelt utformet webgrensesnitt med direkte støtte for tabeller, filtrering og Bane NORs fargeprofil; utvikler har solid forkunnskap. |
| **Mobilapplikasjon** | **Egen selvstendig PWA (`/felt/`)** (HTML5, CSS3, ES-moduler, `manifest.webmanifest`, Service Worker) | Egen, berøringsvennlig brukerflyt skreddersydd for feltteknikere som kaller `/api/*` direkte over HTTP/JSON — demonstrerer reell flerlags REST-arkitektur uten emulator-friksjon. |
| **Database** | **PostgreSQL 17** (Docker Compose + **Flyway**-migreringer) | Valgt bevisst fremfor SQLite på grunn av **ekte, strenge datatyper** (`BIGINT`, `VARCHAR`, `TIMESTAMPTZ`, `CHECK`, `FOREIGN KEY`), robust transaksjonshåndtering og realistisk produksjonslikhet. |
| **Testing** | **JUnit 5 + Spring MockMvc + Testcontainers (PostgreSQL)** | Kjører automatiske enhets-, integrasjons-, RBAC- og databasetester mot en ekte, isolert PostgreSQL-instans. |

---

## 3. Normalisert ER-datamodell (3NF — 6 tabeller, `ADR-005`)

Datamodellen er normalisert til **3. normalform (3NF)** for å unngå dataduplisering og oppdateringsanomalier:
- **`omrader`** lagrer de tre faste geografiske områdene (`Område 1`, `Område 2`, `Område 3`). Fremmednøkkelen `omrade_id` ligger på **`avvik`** (ikke låst på `brukere`), slik at fagpersonell arbeider fritt på tvers av områder.
- **`kategorier`** lagrer faste fagkategorier (*Spor*, *Signal*, *Kontaktledning*, *Grunnforhold og ras*, *Sikkerhet og anlegg*).
- **`brukere`** lagrer autentiseringsdata (`epost` unik, `passord_hash` med BCrypt) og `rolle` (`CHECK`-begrenset til de 6 rollene).
- **`avvik`** lagrer selve avviket med fremmednøkler til `omrader`, `kategorier`, `innmelder_id` (NOT NULL) og `ansvarlig_id` (NULL til tildelt), samt `vedlegg_ref` klargjort for fremtidig bildeopplasting (v2).
- **`faglige_vurderinger`** (1:N mot `avvik`) muliggjør at feltingeniør, geolog, kvalitetsingeniør og felttekniker dokumenterer tiltak, risikovurdering, kvalitetskontroll og utført arbeid på *samme* avvik.
- **`avvik_historikk`** (1:N mot `avvik`) lagrer alle status-, alvorlighetsgrads- og tildelingsendringer uforanderlig uten at tidligere informasjon overskrives.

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

    AVVIK {
        bigint avvik_id PK
        bigint omrade_id FK
        bigint kategori_id FK
        bigint innmelder_id FK
        bigint ansvarlig_id FK
        varchar tittel
        varchar sted
        text beskrivelse
        varchar alvorlighetsgrad
        varchar status
        boolean arkivert
        varchar vedlegg_ref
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

    OMRADER ||--o{ AVVIK : "inneholder"
    KATEGORIER ||--o{ AVVIK : "klassifiserer"
    BRUKERE ||--o{ AVVIK : "melder inn"
    BRUKERE |o--o{ AVVIK : "er ansvarlig for"
    AVVIK ||--o{ FAGLIGE_VURDERINGER : "har"
    BRUKERE ||--o{ FAGLIGE_VURDERINGER : "skriver"
    AVVIK ||--o{ AVVIK_HISTORIKK : "sporer"
    BRUKERE ||--o{ AVVIK_HISTORIKK : "registrerer"
```

*Merk om 3NF og prioritets-sortering:* Vi lagrer **ikke** en separat redigerbar `alvorlighet_rang`-kolonne (som ville gitt transitiv avhengighet fra `alvorlighetsgrad` og brutt 3NF). Sortering etter alvorlighetsgrad gjøres deterministisk med `CASE alvorlighetsgrad WHEN 'Kritisk' THEN 4 WHEN 'Høy' THEN 3 WHEN 'Middels' THEN 2 ELSE 1 END` (eller en generert kolonne) i PostgreSQL. `ON DELETE RESTRICT` på `avvik_historikk` og `faglige_vurderinger` sikrer at historikk aldri slettes; `DELETE /api/avvik/{id}` myk-arkiverer (`arkivert = TRUE`) og logger hendelsen i historikken.

---

## 4. Datastrukturer, algoritmer og effektivitet

- **Filtrering, sortering og aggregering i SQL fremfor i minnet:** Ved store datamengder (f.eks. 1 million avvik) ville henting av alle rader til en liste i Java og lineær filtrering gitt $O(n)$ minne- og nettverksbruk. Vi skyver filtrering (`WHERE`), prioritets-sortering (`ORDER BY CASE ... DESC, opprettet_tid DESC`) og nøkkeltall (`GROUP BY`) ned til PostgreSQL støttet av B-tree-indekser på `(omrade_id, status, arkivert)` og `(opprettet_tid DESC)` ($O(\log n)$ indeksoppslag).
- **Duplikatdeteksjon:** Enkel, deterministisk SQL-spørring blant aktive, åpne avvik (`status <> 'Lukket' AND arkivert = FALSE`) i samme `omrade_id` der `sted` har delvis treff (`ILIKE`) eller samme `kategori_id` er registrert siste 14 dager. Terskel og regel justeres eventuelt etter oppfølgingsmøtet onsdag.
- **Tjenestelagets datastrukturer:** `Map<Rolle, Set<Handling>>` for $O(1)$ oppslag i rollebasert tilgangsmatrise, `Map<Status, Set<Status>>` for validering av lovlige statusoverganger, og uforanderlige Java `record`-DTO-er mellom lagene.

---

## 5. Informasjonssikkerhet og rollebasert tilgangsstyring (RBAC)

Sikkerhet er bygget inn på serversiden (aldri kun skjult i brukergrensesnittet):
- **Passordlagring:** `BCryptPasswordEncoder` (salted hash, ingen klartekstpassord i DB eller logger).
- **SQL-injection:** 100 % parameteriserte spørringer via Spring `JdbcClient`.
- **Inputvalidering:** Jakarta Bean Validation (`@NotBlank`, `@Size`, eksplisitte enum-verdier) på alle API-payloads + `CHECK`-regler i PostgreSQL.
- **Trygg feilhåndtering:** Sentral `@RestControllerAdvice` returnerer konsistente JSON-feil (`400`, `401`, `403`, `404`, `500`) uten stack traces.
- **Dataminimering:** Kun nødvendige felt returneres (aldri `passord_hash`), og 100 % syntetiske testdata (`@railtrack.example`).

### Foreløpig RBAC-matrise (justeres eventuelt etter oppfølgingsmøtet onsdag)

| Handling | Felttekniker | Feltingeniør | Geolog | Kvalitetsingeniør | Driftskoordinator | Ledelse |
| :--- | :---: | :---: | :---: | :---: | :---: | :---: |
| Se samlet avviksliste, detaljer & historikk | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ |
| Registrere nytt avvik + duplikatsjekk | ✓ | ✓ | ✓ | ✓ | ✓ | – |
| Legge inn faglig vurdering / utført arbeid | ✓ *(utført)* | ✓ *(teknisk)* | ✓ *(geologisk)* | ✓ *(kontroll)* | ✓ | – |
| Endre status til *Under utbedring / Til kontroll* | ✓ | ✓ | ✓ | ✓ | ✓ | – |
| Endre alvorlighetsgrad & tildele ansvarlig | – | – | – | – | ✓ | – |
| Lukke avvik *(bekreftes onsdag)* | – | ✓ *(konfig.)* | – | – | ✓ | – |
| Slette feilregistrering (`DELETE`) | – | – | – | – | ✓ | – |
| Se ledelses-dashboard & nøkkeltall | – | – | – | ✓ | ✓ | ✓ |

---

## 6. Designsystem, Bane NOR fargeprofil og universell utforming

Begge grensesnitt (Vaadin-web og mobil-PWA) deler eksakte CSS-tokens fra `BaneNOR fargeprofil.pdf`:

| Token | Farge | HEX | Bruksområde | Kontrast mot hvit/tekst |
| :--- | :--- | :---: | :--- | :--- |
| `--bn-navy` | Marineblå | `#142B49` | Navigasjon, toppfelt, overskrifter | 14,3 : 1 mot `#FFFFFF` (AAA) |
| `--bn-blue` | Klar blå | `#005EB8` | Primærknapper, aktive faner, lenker | 6,4 : 1 mot `#FFFFFF` (AA+) |
| `--bn-blue-light` | Lys blå | `#E8F2FC` | Informasjonsfelt, duplikatvarsel, aktiv rad | 12,8 : 1 mot `#142B49` (AAA) |
| `--bn-white` | Hvit | `#FFFFFF` | Kort og hovedbakgrunn | — |
| `--bn-gray-bg` | Lys grå | `#F3F5F7` | Sekundær bakgrunn | 13,1 : 1 mot `#202B38` (AAA) |
| `--bn-text` | Mørk tekst | `#202B38` | Brødtekst og etiketter | 14,5 : 1 mot `#FFFFFF` (AAA) |

- **WCAG AA (≥ 4,5:1):** Alle tekstkombinasjoner oppfyller minst AA (de fleste AAA).
- **Fargeuavhengig formidling:** Alvorlighetsgrad og status vises alltid med **eksplisitt tekst og ikon/symbol**, ikke bare farge.
- **Tilstandshåndtering:** Alle visninger håndterer `Initial`, `Loading`, `Success`, `Empty` og `Error` tydelig.
