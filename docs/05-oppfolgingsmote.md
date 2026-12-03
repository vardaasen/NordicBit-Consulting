# Oppfølgingsmøte og endringshåndtering — RailTrack (Bane NOR)

*Strukturert etter Fagskolen i Vikens mal (`Oppfølgingsmøte MAL FSV PRG`, Del B side 5–7).*

---

## 1. Møteinformasjon

| Felt | Verdi |
| :--- | :--- |
| **Prosjektnavn / virksomhet** | RailTrack — Bane NOR *(fiktiv driftsavdeling, Område 1–3)* |
| **Konsulentselskap / deltaker** | NordicBit Consulting — Willads Storm-Ritter (Solo) |
| **Dato / tidspunkt** | Onsdag 2. desember 2026, kl. 12:30–13:15 |
| **Møteleder / referent** | Willads Storm-Ritter |
| **Kunderepresentanter** | Kunde (Bane NOR — simulert av faglærer) |
| **Status** | Gjennomført og dokumentert — endringsbestillinger `END-01`–`END-03` vedtatt for v1.2 |
| **Sporbarhetsgrunnlag** | [`docs/01-kundemote.md`](./01-kundemote.md), [`docs/02-kravspesifikasjon.md`](./02-kravspesifikasjon.md) (v1.2), [`docs/02b-brukerreiser.md`](./02b-brukerreiser.md) (v1.2), [`docs/decisions.md`](./decisions.md) (`ADR-007`), `AVV-005` (lukket) |

> **Viktig rammeavklaring ved siden av møtet:** Prosjektet skal **videreføres etter samlingsuke 49**. Leveransen torsdag 3. desember (v1.2) er derfor ikke et endelig sluttprodukt, men en helhetlig, sikker, testet og utvidbar grunnmur som tar inn alle vedtatte endringsbestillinger fra møtet (`END-01`–`END-03`) og legger til rette for videre iterasjoner etter uke 49.

---

## 2. Gjennomført kjøreplan

| Tid | Aktivitet | Resultat |
| :---: | :--- | :--- |
| **2 min** | Oppsummering av `BR-1`–`BR-8` og progresjon | Kunden bekreftet problemforståelsen |
| **6 min** | Live demonstrasjon av kjørende prototype v1.1 (`/felt/`, `/web/`, `/web/ledelse`) | Kunden bekreftet at løsningen *«har truffet blink»* på kjernebehov og oppsett |
| **5 min** | Avklaringsspørsmål (`A1`–`A5`) og dypere domeneutforsking | Avdekket 3 klare driftsregler og endringsbestillinger (`END-01`–`END-03`); lukket `AVV-005` |
| **3 min** | Beslutning om v1.2 før torsdagens salgspitch og videre løp etter uke 49 | Enighet om å levere `END-01`–`END-03` i v1.2 og videreutvikle øvrig v2 etter uke 49 |

---

## 3. Avklaringspunkter og kundens faktiske svar (`A1`–`A5`)

| # | Tema | Spørsmål stilt i møtet | Kundens faktiske svar / beslutning |
| :---: | :--- | :--- | :--- |
| **A1** | **Rolletilpasning og oversikt (`UJ-01`–`UJ-06`)** | Ønsker dere streng rolletilpasning (Modell A) eller fokusert startflate med valgfri full liste (Modell B)? | Bekreftet at **Driftskoordinator skal ha fullstendig oversikt** på tvers av alle områder og oppdrag, mens **Felttekniker** jobber strukturert ut fra beskrevne oppdrag og komponenter. Modell B for fagpersoner og dataminimert oppdragsflate for felttekniker beholdes. |
| **A2** | **Lokasjonsstruktur i felt (`AVV-005`)** | Bruker feltteknikerne km-merking, stasjonsnavn eller objekt-ID-er, og finnes det utfordringer med ad-hoc lokasjoner? | **Lokasjon er IKKE et problem:** Hele jernbanesystemet er allerede beskrevet, **ingen avvik skjer ad-hoc**, og **et avvik viser alltid til en konkret komponent som inspiseres**. `AVV-005` lukkes og erstattes av et strukturert komponentregister (`END-02`). |
| **A3** | **Tildeling, lukking og oppdragsstyring** | Hvem styrer tildeling og lukking, og hva må være på plass før felttekniker sendes ut? | **Driftskoordinator** har fullstendig oversikt og styrer tildeling og lukking. **Felttekniker sendes aldri ut på et oppdrag som ikke er beskrevet** (`END-03`). |
| **A4** | **Bilder og dokumenter i felt (`FR-11`)** | Hvilken dokumentasjon trenger felttekniker ute på anlegget? | **Felttekniker trenger bilder og dokumenter** knyttet til avviket (både for å forstå oppdraget og dokumentere funn/utbedring). `FR-11` løftes fra `Could` til **`Must`** (`END-01`). |
| **A5** | **Fagkategorier, ledelsesvisning og ressursflyt (`UJ-06`)** | Stemmer fagkategoriene (*Spor, Signal, Kontaktledning, Grunnforhold og ras, Sikkerhet og anlegg*), ledelsesvisningen med 12-måneders sesongprofil, og hvordan foregår ressursflyt mellom Område 1–3? | **Fagkategoriene bekreftet riktige.** **Ledelsesvisningen godkjent** uten endringsønsker. Om brannslukking vs. planlagt ressursdeling kunne kunden kun bekrefte at **de sender folk dit de trengs** på tvers av Område 1–3 (dagens modell med område på avvik/komponent — ikke låst på bruker — er dermed helt riktig). |

---

## 4. Status og kundetilbakemelding (Del B / 01)

| Tema | Status / kundens svar i møtet |
| :--- | :--- |
| **Status ved møtet** | Kravspesifikasjon v1.1 (`FR-1`–`FR-12`), brukerreiser (`UJ-01`–`UJ-06`), 3NF PostgreSQL 17-database, REST API med BCrypt/RBAC, Vaadin Web, Mobil-PWA (`/felt/`) og 12/12 automatiserte integrasjonstester ble demonstrert live. |
| **Demonstrerte funksjoner** | Mobil feltflyt (`/felt/`), driftskoordinering med triage-stripe og sorterbare kolonner (`/web/`), tverrfaglig samarbeid i samme avvik, uforanderlig historikk (PostgreSQL-trigger), og ledelsesoversikt med interaktiv 12-måneders sesong × fagkategori-graf (`/web/ledelse`). |
| **Kundens tilbakemelding** | Svært positiv: løsningen har **truffet blink** på problemstillingen, fagkategoriene stemmer og ledelsesvisningen dekker styringsbehovet godt. |
| **Avdekkede mangler / forbedringer** | 1) Felttekniker mangler opplasting/visning av **bilder og dokumenter** (`END-01`). 2) Dagens registrering i `/felt/` fremstår som et tomt ad-hoc-skjema med fritekst-sted, mens virkeligheten er et **fullstendig beskrevet anlegg med komponenter som inspiseres** (`END-02`). 3) Systemet håndhever ennå ikke at **felttekniker aldri sendes på et ubeskrevet oppdrag**, og mangler tydelig flyt for hvordan et avvik blir til under inspeksjon (`END-03`). |
| **Data, sikkerhet og personvern** | 100 % fiktive data (`@railtrack.example`), BCrypt, sesjonsrotasjon, parameterisert SQL, serverside RBAC og dataminimering. For nye vedlegg (`END-01`) innføres streng MIME-hviteliste, filsignatursjekk, 5 MB-grense og autentisert nedlasting. |
| **Videre løp etter uke 49** | Prosjektet fortsetter etter samlingsuke 49; ekstern anleggsregister-integrasjon, e-postvarsling, skylagring (S3/Blob) og full offline-synk planlegges videre i neste fase. |

---

## 5. Kravoppfølging (Del B / 02)

| ID | Krav (kort) | Prioritet | Status etter møte 2 | Oppfølging i v1.2 |
| :--- | :--- | :---: | :--- | :--- |
| **FR-1** | Strukturert registrering av avvik knyttet til inspisert komponent | **M** | Utvides (`END-02`, `END-03`) | Kobles til `komponenter` og valgfritt `inspeksjonsoppdrag`; område/kategori/sted arves fra komponenten |
| **FR-2** | Rolletilpasset oversikt med søk, filtrering og sortering | **M** | Bekreftet (`TC-04`) | Viser komponentkode/-navn og gir koordinator full oversikt inkl. inspeksjonsoppdrag |
| **FR-3** | Duplikat- og sammenhengsvarsel | **M** | Utvides (`END-02`) | Prioriterer eksakt treff på samme `komponent_id` i tillegg til område/sted |
| **FR-4** | Prioritering og tildeling på tvers av områder | **M** | Utvides (`END-03`) | Tildeling til felttekniker krever utfylt `oppdragsbeskrivelse` (serverside `400` ellers) |
| **FR-5** | Felles tverrfaglig arbeidsflate | **M** | Bekreftet (`TC-08`) | Uendret kjerne; styrkes med delte bilder/dokumenter (`END-01`) |
| **FR-6** | Lovlige statusoverganger og kontrollert lukking | **M** | Bekreftet (`TC-07`) | Driftskoordinator beholder lukkeansvar med full oversikt |
| **FR-7** | Uforanderlig endringshistorikk (PostgreSQL-trigger) | **M** | Utvides (`END-01`, `END-03`) | Logger også `oppdragsbeskrivelse` og opplasting av `vedlegg` |
| **FR-8** | Ledelsesoversikt med nøkkeltall og 12-mnd sesong × kategori | **M** | Godkjent i møtet (`TC-10`, `TC-13`) | Ingen endringer bestilt |
| **FR-9** | Selvstendig mobil PWA (`/felt/`) med dataminimering | **M** | Utvides (`END-01`–`END-03`) | Starter på *Mine oppdrag* (inspeksjon + utbedring) og komponent-først avviksregistrering med bilder/dokumenter |
| **FR-10** | Myk arkivering uten å slette historikk | **S** | Bekreftet (`TC-09`) | Ingen endringer |
| **FR-11** | Bilder og dokumenter på avvik (`avvik_vedlegg`) | **M** *(opp fra C)* | Vedtatt (`END-01`) | Implementeres i v1.2 med `TC-14` |
| **FR-12** | E-postvarsling, ekstern anleggs-synk, skylagring og offline-synk | **W** *(videreutvikling etter uke 49)* | Bekreftet videre fase | Arkitekturen (`VedleggRepository`, `komponenter`) klargjøres for utvidelse etter uke 49 |
| **FR-13** | Beskrevne inspeksjonsoppdrag og påkrevd oppdragsbeskrivelse | **M** *(ny)* | Vedtatt (`END-03`) | Implementeres i v1.2 med `TC-16` |

---

## 6. Endringsbestillinger (`END-01`–`END-03`), konsekvensanalyse og handlingsplan (Del B / 03)

| ID | Endringsbestilling | Kilde | Konsekvensanalyse (DB / API / Web / Mobil / Sikkerhet / Tid) | Beslutning | Sporing |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **END-01** | **Bilder og dokumenter på avvik:** Felttekniker og øvrige fagroller skal kunne laste opp, forhåndsvise og laste ned bilder (JPG, PNG, WebP) og PDF-dokumenter knyttet til et avvik. | Oppfølgingsmøte 2 (`A4`) | **DB:** Ny tabell `avvik_vedlegg` (`BYTEA`, maks 5 MB, `CHECK` på MIME) i `V7`. **API:** `POST /api/avvik/{id}/vedlegg` (multipart) og `GET /api/avvik/{id}/vedlegg/{vedleggId}`. **Web & Mobil:** Opplasting + miniatyrbilder/PDF-lenker i detaljvisning og ved registrering. **Sikkerhet:** MIME-hviteliste, magic-byte-sjekk, sanitert filnavn, RBAC-kontroll, `X-Content-Type-Options: nosniff`. **Tid:** ~2 t inkl. tester. | **Vedtatt i v1.2** | `FR-11`, `ADR-007`, `TC-14` |
| **END-02** | **Komponentregister (beskrevet system — ingen ad-hoc-lokasjon):** Alle avvik knyttes til en konkret komponent som inspiseres; område, kategori og sted følger komponenten. Lukker `AVV-005`. | Oppfølgingsmøte 2 (`A2`) | **DB:** Ny tabell `komponenter` (`kode UNIQUE`, `navn`, `omrade_id`, `kategori_id`, `sted`, `beskrivelse`) + `avvik.komponent_id FK` i `V7` (eksisterende demodata kobles til komponenter). **API:** `komponenter` i `GET /api/metadata`; `komponentId` i `POST /api/avvik` og `GET /api/avvik/duplikater` (eksakt treff på komponent). **Web & Mobil:** Komponentvelger erstatter fritekst-sted som primærinngang; område/kategori/sted vises automatisk. **Tid:** ~2 t inkl. tester. | **Vedtatt i v1.2** | `FR-1`, `FR-3`, `AVV-005` (lukket), `ADR-007`, `TC-15` |
| **END-03** | **Beskrevne inspeksjons- og utbedringsoppdrag:** Felttekniker sendes aldri ut på ubeskrevne oppdrag. Tydelig brukerflyt for hvordan et avvik blir til: fra et beskrevet inspeksjonsoppdrag på en komponent *eller* direkte fra komponenten i komponentregisteret — samt obligatorisk `oppdragsbeskrivelse` før tildeling av utbedringsoppdrag til felttekniker. | Oppfølgingsmøte 2 (`A3`) + brukerflytgjennomgang | **DB:** Ny tabell `inspeksjonsoppdrag` (`komponent_id`, `tildelt_til_id`, `tittel`, `beskrivelse NOT NULL`, `status`, `planlagt_dato`) + `avvik.inspeksjonsoppdrag_id FK` og `avvik.oppdragsbeskrivelse` i `V7`. **API:** `GET/POST/PATCH /api/inspeksjonsoppdrag` + serverside guard i `PATCH /api/avvik/{id}` som returnerer `400` dersom felttekniker tildeles uten beskrivelse. **Mobil (`/felt/`):** Starter i *Mine oppdrag* (inspeksjonsoppdrag + utbedringsoppdrag med uthevet beskrivelse) + *Komponenter & meld avvik*. **Web (`/web/`):** Koordinator oppretter inspeksjonsoppdrag og fyller ut påkrevd oppdragsbeskrivelse ved tildeling. **Tid:** ~2,5 t inkl. tester. | **Vedtatt i v1.2** | `FR-4`, `FR-9`, `FR-13`, `ADR-007`, `TC-16` |

### Handlingsplan etter oppfølgingsmøtet (onsdag ettermiddag → torsdag)

| Arbeidsoppgave | Ansvarlig | Frist / status |
| :--- | :--- | :--- |
| Oppdatere ledende dokumenter og diagrammer (`CONTEXT.md`, `05`, `02` v1.2, `02b` v1.2, `03` v1.2, `deviations.md`, `decisions.md`) — *før koding (Regel 10)* | Willads | Pågår (onsdag 2. des.) |
| Implementere `END-01`, `END-02`, `END-03` (Flyway `V7`, backend/API, Mobil-PWA `/felt/`, Vaadin Web `/web/`) + tester `TC-14`–`TC-16` | Willads | Onsdag 2. des. |
| Oppdatere API- og testdokumentasjon (`04`, `06`) + visuell verifisering i nettleser | Willads | Onsdag kveld / torsdag morgen |
| Gjennomføre Checkpoint 4 (uavhengig kryssmodell-revisjon med `claude` + `public-repo-security`) | Willads + `claude` | Torsdag 3. des. |
| Ferdigstille salgspitch (`docs/07-salgspitch.md`, 7-delt mal + skjermbilder som reserve) og 15 min live demo | Willads | Torsdag 3. des. |
