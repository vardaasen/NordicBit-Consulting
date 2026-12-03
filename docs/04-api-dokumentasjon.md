# API-dokumentasjon — RailTrack

**Konsulentselskap:** NordicBit Consulting  
**Oppdragsgiver:** Bane NOR *(fiktiv driftsavdeling)*  
**Versjon:** v2.0 (ren domenemodell og package-by-feature etter `ADR-008`, inkl. `END-01`–`END-03` og konfigurerbar `Driftsmodell`)  
**Grunnlag:** [`docs/02-kravspesifikasjon.md`](./02-kravspesifikasjon.md) (v1.2), [`docs/03-systemdokumentasjon.md`](./03-systemdokumentasjon.md) (v2.0), [`docs/05-oppfolgingsmote.md`](./05-oppfolgingsmote.md), `ADR-004`–`ADR-008`

---

## 1. Arkitektur, autentisering og sikkerhet

Webapplikasjonen (`/web/*`, Vaadin 25) og den frittstående mobilapplikasjonen (`/felt/`, PWA) bruker samme backend og **felles Spring Security-sesjon** (`JSESSIONID`, `HttpOnly`, `SameSite=Lax`) mot PostgreSQL 17.

- **Base-URL (lokalt):** `http://localhost:8080/api`
- **Format:** `application/json; charset=UTF-8` *(samt `multipart/form-data` for filopplasting og binær strøm for vedleggsnedlasting)*
- **Autentisering (`NFR-1`):** Alle endepunkter under `/api/**` unntatt `POST /api/login` og `POST /api/logout` krever gyldig innlogget sesjon. Ved innlogging roteres sesjons-ID (`changeSessionId()`). Uautentiserte kall gir alltid `401 Unauthorized` med JSON-svar.
- **Tilgangsstyring (RBAC + konfigurerbar `Driftsmodell`, `NFR-1`, `ADR-008`):** Håndheves sentralt på tjeneren i [`TilgangsKontroll.java`](../src/main/java/no/nordicbit/railtrack/bruker/TilgangsKontroll.java), [`Statusovergang.java`](../src/main/java/no/nordicbit/railtrack/avvik/Statusovergang.java) og feature-tjenestene ([`AvvikTjeneste`](../src/main/java/no/nordicbit/railtrack/avvik/AvvikTjeneste.java), [`InspeksjonTjeneste`](../src/main/java/no/nordicbit/railtrack/inspeksjon/InspeksjonTjeneste.java), [`VedleggTjeneste`](../src/main/java/no/nordicbit/railtrack/vedlegg/VedleggTjeneste.java), [`StatistikkTjeneste`](../src/main/java/no/nordicbit/railtrack/statistikk/StatistikkTjeneste.java)). Uautoriserte kall får alltid `403 Forbidden`. Aktiv driftsmodell styres via miljøvariabelen `RAILTRACK_DRIFTSMODELL` (`KOORDINATOR_STYRT` [standard] eller `FELTINGENIOR_UTVIDET`).
- **CSRF-vurdering:** Vaadin-kjeden (`/web/**`) beholder full innebygd CSRF-beskyttelse. For `/api/**` dempes risikoen av `SameSite=Lax`-cookie i v2.0; for internettproduksjon anbefales `CookieCsrfTokenRepository` eller bearer-tokens (videreutvikling etter uke 49).
- **Feilformat (`NFR-2`):** Alle validerings-, tilgangs- og ressursfeil returnerer rent JSON-objekt `{"feil": "<tydelig norsk forklaring>"}` uten stacktrace.

---

## 2. Oversikt over endepunkter (v2.0)

| Metode | Endepunkt | Kravsporing | Roller med tilgang | Beskrivelse |
| :--- | :--- | :--- | :--- | :--- |
| `POST` | `/api/login` | `NFR-1` | Offentlig | Autentiserer bruker (BCrypt), roterer sesjons-ID og setter `HttpOnly`-cookie |
| `POST` | `/api/logout` | `NFR-1` | Alle | Invaliderer aktiv sesjon (`204 No Content`) |
| `GET` | `/api/me` | `NFR-1`, `ADR-008` | Alle innloggede | Returnerer innlogget brukerinfo (uten passord-hash) samt aktiv `driftsmodell` |
| `GET` | `/api/metadata` | `FR-1`, `END-02`, `ADR-008` | Alle innloggede | Henter Område 1–3, kategorier, **15 beskrevne komponenter**, brukere, kodeverk og aktiv `driftsmodell` |
| `GET` | `/api/avvik` | `FR-2`, `FR-9` | Alle innloggede | Henter aktive avvik med søk (inkl. komponentkode), filter, sortering og `godkjentAvKvalitet`; dataminimert for `FELTTEKNIKER` |
| `GET` | `/api/avvik/duplikater` | `FR-3`, `END-02` | Alle innloggede | Eksakt duplikatkontroll på `komponentId` samt relaterte åpne avvik i samme område/sted |
| `GET` | `/api/avvik/{id}` | `FR-2`, `FR-5`, `FR-7`, `FR-11` | Alle innloggede | Henter komplett avviksdetalj inkl. komponentinfo, oppdragsbeskrivelse, `godkjentAvKvalitet`, **vedlegg**, vurderinger og historikk |
| `POST` | `/api/avvik` | `FR-1`, `END-02`, `END-03` | Alle unntatt `LEDELSE` | Oppretter avvik på en komponent (og valgfritt `inspeksjonsoppdragId`); arver område/kategori/sted fra komponenten |
| `PATCH` | `/api/avvik/{id}` | `FR-4`, `FR-6`, `END-03` | Rolle- og driftsmodellavhengig | Oppdaterer status (`Statusovergang`), alvorlighet, ansvarlig (`Tildeling`) og `oppdragsbeskrivelse` (påkrevd ved tildeling til `FELTTEKNIKER`) |
| `DELETE` | `/api/avvik/{id}` | `FR-10`, `FR-7` | `DRIFTSKOORDINATOR` | Myk arkivering (`arkivert = TRUE`); bevarer uforanderlig historikk (`204`) |
| `POST` | `/api/avvik/{id}/vurderinger` | `FR-5` | Alle unntatt `LEDELSE` | Legger til tverrfaglig vurdering eller utført arbeid på samme avvik (`201`) |
| `POST` | `/api/avvik/{id}/vedlegg` | `FR-11`, `END-01` | Alle unntatt `LEDELSE` | Laster opp bilde (`image/jpeg`, `image/png`, `image/webp`) eller PDF (`application/pdf`, maks 5 MB) som `multipart/form-data` (`201`) |
| `GET` | `/api/avvik/{id}/vedlegg/{vedleggId}` | `FR-11`, `END-01`, `NFR-1` | Alle innloggede | Autentisert visning/nedlasting av vedlegg med `X-Content-Type-Options: nosniff` |
| `GET` | `/api/avvik/{id}/historikk` | `FR-7` | Alle innloggede | Henter kronologisk, uforanderlig endringshistorikk |
| `GET` | `/api/inspeksjonsoppdrag` | `FR-13`, `END-03` | Alle innloggede | Henter beskrevne inspeksjonsoppdrag (kun egne for `FELTTEKNIKER`; alle for øvrige) |
| `POST` | `/api/inspeksjonsoppdrag` | `FR-13`, `END-03`, `ADR-008` | `DRIFTSKOORDINATOR` *(+ `FELTINGENIOR` i `FELTINGENIOR_UTVIDET`)* | Oppretter nytt beskrevet inspeksjonsoppdrag på en komponent (`201`) |
| `PATCH` | `/api/inspeksjonsoppdrag/{id}` | `FR-13`, `END-03` | `DRIFTSKOORDINATOR`, `FELTINGENIOR`, `FELTTEKNIKER` *(kun egne)* | Oppdaterer status (`Planlagt` / `Pågår` / `Fullført`) på inspeksjonsoppdrag |
| `GET` | `/api/statistikk` | `FR-8` | `LEDELSE`, `DRIFTSKOORDINATOR`, `KVALITETSINGENIOR` | Aggregerte nøkkeltall, 12-mnd sesong × kategori (`60` rader) og periode-sammenligning |

---

## 3. Nye og utvidede kontrakter i v1.2 (`END-01`–`END-03`)

### 3.1 Komponentbasert registrering (`POST /api/avvik`, `END-02` & `END-03`)

**Forespørsel fra inspeksjonsoppdrag eller komponentregister:**
```json
{
  "komponentId": 1,
  "inspeksjonsoppdragId": 1,
  "tittel": "Slark i tungespiss på SPV-104",
  "beskrivelse": "Avdekket 2 mm slark ved kvartalskontroll av sporveksel 14.",
  "alvorlighetsgrad": "Høy"
}
```
- Når `komponentId` eller `inspeksjonsoppdragId` oppgis, utleder `AvvikTjeneste` automatisk `omradeId`, `kategoriId` og `sted` fra `komponenter`-tabellen.
- Dersom avviket meldes fra et inspeksjonsoppdrag med status `Planlagt`, flyttes oppdraget automatisk til `Pågår`.

### 3.2 Påkrevd oppdragsbeskrivelse ved felt-tildeling (`PATCH /api/avvik/{id}`, `END-03`)

**Forespørsel:**
```json
{
  "alvorlighetsgrad": "Høy",
  "ansvarligId": 1,
  "oppdragsbeskrivelse": "Bytt relékort i signalskap 14B, mål isolasjonsmotstand og dokumenter med foto.",
  "kommentar": "Tildelt felttekniker"
}
```
- Dersom `ansvarligId` peker til en `FELTTEKNIKER` uten at `oppdragsbeskrivelse` er utfylt (eller et `Teknisk tiltak` allerede er registrert), returnerer API-et **`400 Bad Request`** med tydelig forklaring.

### 3.3 Bilder og dokumenter (`POST /api/avvik/{id}/vedlegg` & `GET /api/avvik/{id}/vedlegg/{vedleggId}`, `END-01`)

- **Opplasting:** `multipart/form-data` med feltnavn `fil`.
- **Sikkerhetskontroller (`NFR-2`):**
  1. Hviteliste av MIME-typer: `image/jpeg`, `image/png`, `image/webp`, `application/pdf`.
  2. Filsignaturkontroll (*magic bytes*) mot faktisk innhold — forfalskede filer avvises med `400`.
  3. Maksimal filstørrelse: `5 MB` (`5 242 880` bytes); større filer gir `400`/`413`.
  4. Filnavn saniteres (sti-separatorer fjernes), og opplasting logges i `avvik_historikk` (`felt = 'vedlegg'`).
- **Nedlasting:** Krever autentisert sesjon (`401` ellers) og returnerer `Content-Type`, `Content-Disposition: inline; filename="..."` og `X-Content-Type-Options: nosniff`.

### 3.4 Beskrevne inspeksjonsoppdrag (`GET/POST/PATCH /api/inspeksjonsoppdrag`, `END-03`)

**Forespørsel (`POST /api/inspeksjonsoppdrag`):**
```json
{
  "komponentId": 13,
  "tildeltTilId": 1,
  "tittel": "Kontroll av isolatorer på KL-309",
  "beskrivelse": "Inspiser samtlige isolatorer og strammefester på KL-309 før frostperiode.",
  "planlagtDato": "2026-12-03"
}
```
- Tom eller for kort `beskrivelse` (< 5 tegn) avvises med `400 Bad Request`.
- `FELTTEKNIKER` mottar kun egne oppdrag fra `GET /api/inspeksjonsoppdrag` og får `403 Forbidden` ved forsøk på `POST`.

---

## 4. HTTP-statuskoder

| Kode | Betydning i RailTrack |
| :--- | :--- |
| `200 OK` | Vellykket lesing, innlogging, nedlasting eller oppdatering |
| `201 Created` | Nytt avvik, inspeksjonsoppdrag, vurdering eller vedlegg opprettet |
| `204 No Content` | Vellykket utlogging eller myk arkivering |
| `400 Bad Request` | Valideringsfeil, manglende oppdragsbeskrivelse (`END-03`), ugyldig filtype/filsignatur (`END-01`) eller ulovlig statusovergang |
| `401 Unauthorized` | Ikke innlogget, feil e-post/passord eller uautentisert vedleggsnedlasting |
| `403 Forbidden` | Innlogget rolle mangler rettighet til handlingen |
| `404 Not Found` | Avviket, vedlegget eller oppdraget finnes ikke |
| `413 Content Too Large` | Opplastet fil overstiger Spring multipart-grensen |
