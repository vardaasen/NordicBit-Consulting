# API-dokumentasjon — RailTrack

**Konsulentselskap:** NordicBit Consulting  
**Oppdragsgiver:** Bane NOR *(fiktiv driftsavdeling)*  
**Versjon:** v1.0 (MVP klar for oppfølgingsmøte onsdag 2. desember 2026)  
**Grunnlag:** [`docs/02-kravspesifikasjon.md`](./02-kravspesifikasjon.md), [`docs/03-systemdokumentasjon.md`](./03-systemdokumentasjon.md) og `ADR-004` / `ADR-005`

---

## 1. Arkitektur, autentisering og sikkerhet

Webapplikasjonen (`/web/*`, Vaadin 25) og den frittstående mobilapplikasjonen (`/felt/`, PWA) bruker samme backend og **felles Spring Security-sesjon** (`JSESSIONID`, `HttpOnly`, `SameSite=Lax`) mot PostgreSQL 17.

- **Base-URL (lokalt):** `http://localhost:8080/api`
- **Format:** `application/json; charset=UTF-8`
- **Autentisering (`NFR-1`):** Alle endepunkter under `/api/**` unntatt `POST /api/login` og `POST /api/logout` krever gyldig innlogget sesjon. Ved innlogging via `POST /api/login` roteres sesjons-ID (`changeSessionId()`) for å hindre session fixation. Uautentiserte kall får alltid `401 Unauthorized` med JSON-svar (aldri HTML-videresending).
- **Tilgangsstyring (RBAC, `NFR-1`):** Håndheves sentralt på tjeneren i [`TilgangsKontroll.java`](../src/main/java/no/nordicbit/railtrack/security/TilgangsKontroll.java) og [`AvvikService.java`](../src/main/java/no/nordicbit/railtrack/service/AvvikService.java). Uautoriserte kall får alltid `403 Forbidden`.
- **CSRF-vurdering:** Vaadin-kjeden (`/web/**`) beholder full innebygd CSRF-beskyttelse. For `/api/**` er Spring Security CSRF-filteret deaktivert i MVP v1.0 for å støtte direkte JSON-kall fra både Mobil-PWA og API-verktøy (`curl`), mens risikoen dempes av `SameSite=Lax` på sesjons-cookie og krav til JSON-body (`Content-Type: application/json`). For produksjonssetting over internett anbefales `CookieCsrfTokenRepository` med `X-XSRF-TOKEN` eller bearer-tokens.
- **Feilformat (`NFR-2`):** All validerings-, tilgangs- og ressursfeil returnerer rent JSON-objekt `{"feil": "<tydelig norsk forklaring>"}` uten stacktrace eller interne unntaksnavn.
- **Kodeverksformat i JSON:** Forespørsler (`POST`/`PATCH`/spørringsparametre) aksepterer både visningsverdier (`"Kritisk"`, `"Under utbedring"`) og enum-nøkler (`"KRITISK"`, `"UNDER_UTBEDRING"`). JSON-svar for avvik og vurderinger serialiserer stabile enum-nøkler (`"KRITISK"`, `"REGISTRERT"`, `"FELTTEKNIKER"`, `"GEOLOGISK_RISIKO"`), mens `/api/metadata` også leverer norske visningsetiketter.

---

## 2. Oversikt over endepunkter

| Metode | Endepunkt | Kravsporing | Roller med tilgang | Beskrivelse |
| :--- | :--- | :--- | :--- | :--- |
| `POST` | `/api/login` | `NFR-1` | Offentlig | Autentiserer bruker (BCrypt), roterer sesjons-ID og setter `HttpOnly`-cookie |
| `POST` | `/api/logout` | `NFR-1` | Alle | Invaliderer aktiv sesjon (`204 No Content`) |
| `GET` | `/api/me` | `NFR-1` | Alle innloggede | Returnerer innlogget brukerinfo (uten passord-hash) |
| `GET` | `/api/metadata` | `FR-1`, `FR-2` | Alle innloggede | Henter Område 1–3, kategorier, aktive brukere og gyldige kodeverk |
| `GET` | `/api/avvik` | `FR-2` | Alle innloggede | Henter aktive avvik med filtrering, søk og sortering (`alvorlighet`/`nyeste`/`eldste`) |
| `GET` | `/api/avvik/duplikater` | `FR-3` | Alle innloggede | Sjekker om det allerede finnes åpne avvik i samme område/kategori/sted |
| `GET` | `/api/avvik/{id}` | `FR-2`, `FR-5`, `FR-7` | Alle innloggede | Henter fullstendig avviksdetalj inkludert faglige vurderinger og historikk |
| `POST` | `/api/avvik` | `FR-1`, `FR-7`, `FR-9` | Alle unntatt `LEDELSE` | Oppretter nytt avvik med status `Registrert` og logger initial historikk |
| `PATCH` | `/api/avvik/{id}` | `FR-4`, `FR-6`, `FR-7` | Rolleavhengig (se seksjon 3) | Oppdaterer status, alvorlighetsgrad og/eller ansvarlig med historikklogging |
| `DELETE` | `/api/avvik/{id}` | `FR-10`, `FR-7` | `DRIFTSKOORDINATOR` | Myk arkivering (`arkivert = TRUE`); skjuler avviket men bevarer uforanderlig historikk (`204`) |
| `POST` | `/api/avvik/{id}/vurderinger` | `FR-5` | Alle unntatt `LEDELSE` | Legger til tverrfaglig vurdering eller utført tiltak på eksisterende avvik (`201`) |
| `GET` | `/api/avvik/{id}/historikk` | `FR-7` | Alle innloggede | Henter kronologisk, uforanderlig endringshistorikk for avviket |
| `GET` | `/api/statistikk` | `FR-8` | `LEDELSE`, `DRIFTSKOORDINATOR`, `KVALITETSINGENIOR` | Aggregerte nøkkeltall per område, status og kategori (SQL `GROUP BY`/`FILTER`) |

---

## 3. Detaljerte kontrakter og eksempler

### 3.1 Autentisering (`POST /api/login`, `GET /api/me`, `POST /api/logout`)

**Forespørsel (`POST /api/login`):**
```json
{
  "epost": "felttekniker@railtrack.example",
  "passord": "railtrack2026"
}
```

**Svar (`200 OK`):**
```json
{
  "id": 1,
  "navn": "Henrik Solberg",
  "epost": "felttekniker@railtrack.example",
  "rolle": "FELTTEKNIKER"
}
```

**Ved feil passord eller deaktivert konto (`401 Unauthorized`):**
```json
{
  "feil": "Ugyldig e-post eller passord."
}
```

---

### 3.2 List og filtrer avvik (`GET /api/avvik`)

**Valgfrie spørringsparametre:**
- `omradeId` (`Long`): `1`, `2` eller `3`
- `kategoriId` (`Long`): `1`–`5`
- `status` (`String`): `Registrert`, `Tildelt`, `Under vurdering`, `Under utbedring`, `Til kontroll`, `Lukket`
- `alvorlighetsgrad` (`String`): `Lav`, `Middels`, `Høy`, `Kritisk`
- `sok` (`String`): parameterisert fritekstsøk (`ILIKE`) mot tittel, sted og beskrivelse
- `sortering` (`String`): `alvorlighet` *(standard — `Kritisk` øverst via SQL `CASE`)*, `nyeste`, `eldste`
- `kunAapne` (`Boolean`): filtrerer bort lukkede avvik (`status <> 'Lukket'`)
- `kunUtildelte` (`Boolean`): returnerer kun åpne avvik uten tildelt ansvarlig
- **Serverside dataminimering (`UJ-01`):** For rollen `FELTTEKNIKER` begrenser tjeneren automatisk `GET /api/avvik` til avvik der innlogget bruker er innmelder eller tildelt ansvarlig.

---

### 3.3 Duplikatvarsel (`GET /api/avvik/duplikater`)

**Parametre:** `omradeId` *(påkrevd)*, `kategoriId` *(valgfri)*, `sted` *(valgfri)*.

Returnerer inntil 5 åpne, ikke-arkiverte avvik i samme område (med treff på sted og/eller kategori siste 14 dager), slik at både Web og Mobil-PWA kan vise varsel før ny registrering lagres (`FR-3`).

---

### 3.4 Registrer nytt avvik (`POST /api/avvik`)

**Forespørsel:**
```json
{
  "omradeId": 2,
  "kategoriId": 4,
  "tittel": "Vannsig i stikkrenne km 145",
  "sted": "Fjellskjæring km 145,2",
  "beskrivelse": "Observert kraftig vannsig og utvasking ved ballast.",
  "alvorlighetsgrad": "Høy",
  "vedleggRef": "foto-km145.jpg"
}
```

**Valideringsregler (`400 Bad Request` ved brudd):**
- `omradeId` og `kategoriId` må peke på eksisterende rader i databasen
- `tittel`: 3–140 tegn
- `sted`: 2–140 tegn
- `beskrivelse`: 5–4000 tegn
- `alvorlighetsgrad`: en av `Lav`, `Middels`, `Høy`, `Kritisk` (eller tilsvarende enum-nøkkel)
- `vedleggRef`: valgfri, maks 255 tegn

**Svar (`201 Created`):** Returnerer komplett `AvvikDetalj` med `avvik` (`status: "REGISTRERT"`, `alvorlighetsgrad: "HOY"`), `vurderinger` (`[]`) og `historikk` (initialt `opprettet`-innslag).

---

### 3.5 Oppdater status, prioritet eller tildeling (`PATCH /api/avvik/{id}`)

**Forespørsel (alle felt er valgfrie, minst ett må oppgis):**
```json
{
  "status": "Tildelt",
  "alvorlighetsgrad": "Kritisk",
  "ansvarligId": 2,
  "fjernAnsvarlig": false,
  "kommentar": "Prioritert opp etter geologisk befaring"
}
```

**Regler:**
- `alvorlighetsgrad`, `ansvarligId` og `fjernAnsvarlig` krever rollen `DRIFTSKOORDINATOR` (`403` for andre).
- `kommentar`: valgfri, maks 255 tegn (`400` ved brudd).
- Ved første tildeling på et avvik med status `Registrert` flyttes status automatisk til `Tildelt` hvis status ikke er angitt eksplisitt (`FR-4`).
- Statusoverganger håndheves mot tillatt overgangsmatrise i [`AvvikStatus.java`](../src/main/java/no/nordicbit/railtrack/domain/AvvikStatus.java); ulovlige snarveier (f.eks. `Registrert → Lukket`) avvises med `400 Bad Request` (`FR-6`).
- Overgang til `Lukket` krever `DRIFTSKOORDINATOR` eller `FELTINGENIOR` (justeres ved behov etter oppfølgingsmøtet onsdag).
- Hver faktisk feltendring logges transaksjonelt i `avvik_historikk` (`FR-7`), som beskyttes mot både `UPDATE` og `DELETE` via PostgreSQL-trigger.

---

### 3.6 Faglig vurdering (`POST /api/avvik/{id}/vurderinger`)

**Forespørsel:**
```json
{
  "vurderingstype": "Geologisk risiko",
  "innhold": "Befart skjæring: anbefaler rensing av stikkrenne og bolting."
}
```

Gyldige verdier for `vurderingstype`: `Teknisk tiltak`, `Geologisk risiko`, `Kvalitetskontroll`, `Utført arbeid`, `Koordinering`.  
**Svar (`201 Created`):** Returnerer lagret `FagligVurdering` med forfatternavn, rolle (`"GEOLOG"`) og tidsstempel (`FR-5`).

---

### 3.7 Myk arkivering (`DELETE /api/avvik/{id}`)

- Krever rollen `DRIFTSKOORDINATOR` (`403` for andre roller).
- Valgfri spørringsparameter: `kommentar` (maks 255 tegn).
- Setter `arkivert = TRUE` og legger til innslag i `avvik_historikk` (`felt = 'arkivert'`), slik at historikken forblir uforanderlig (`FR-10`, `FR-7`, `ON DELETE RESTRICT` + trigger).
- **Svar:** `204 No Content` (`404 Not Found` hvis avviket ikke finnes eller allerede er arkivert).

---

### 3.8 Ledelsesstatistikk (`GET /api/statistikk`)

Tilgjengelig for `LEDELSE`, `DRIFTSKOORDINATOR` og `KVALITETSINGENIOR` (`403` for øvrige, `FR-8`).

**Svar (`200 OK`):**
```json
{
  "totaltAapne": 5,
  "totaltKritiskeAapne": 1,
  "totaltLukkede": 1,
  "ikkeTildelteAapne": 1,
  "tilKontroll": 1,
  "perOmrade": [
    { "omradeId": 1, "omradeNavn": "Område 1", "totaltAktive": 2, "aapne": 2, "kritiskeAapne": 0, "lukkede": 0 }
  ],
  "perStatus": [
    { "navn": "Registrert", "antall": 1 }
  ],
  "perKategori": [
    { "navn": "Signal", "antall": 2 }
  ],
  "trendSiste7Dager": [
    { "dato": "02.12", "innmeldte": 1, "lukkede": 0 }
  ]
}
```

---

## 4. HTTP-statuskoder

| Kode | Betydning i RailTrack |
| :--- | :--- |
| `200 OK` | Vellykket lesing, innlogging eller oppdatering |
| `201 Created` | Nytt avvik eller ny faglig vurdering opprettet |
| `204 No Content` | Vellykket utlogging eller myk arkivering |
| `400 Bad Request` | Valideringsfeil, manglende felt, for lang tekst, ugyldig kodeverk eller ulovlig statusovergang |
| `401 Unauthorized` | Ikke innlogget, feil e-post/passord eller deaktivert brukerkonto |
| `403 Forbidden` | Innlogget rolle mangler rettighet til handlingen |
| `404 Not Found` | Avviket finnes ikke (eller er arkivert) |
