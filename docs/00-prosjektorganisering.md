# Prosjektorganisering — NordicBit Consulting

**Prosjekt:** RailTrack — Digitalt system for teknisk avvikshåndtering  
**Oppdragsgiver:** Bane NOR *(fiktiv driftsavdeling, 45 ansatte på 3 geografiske områder)*  
**Periode:** 30. november – 4. desember 2026 (Samlingsuke 49, Programvareutvikling 2)  
**Repository:** [github.com/vardaasen/NordicBit-Consulting](https://github.com/vardaasen/NordicBit-Consulting)

Dokumentet dekker samtlige etableringskrav før kundemøte 1.

---

## 1. Konsulentselskap

**Navn:** **NordicBit Consulting**  
**Profil:** Norsk teknologikonsulentselskap spesialisert på driftssikre, brukervennlige og sporbare digitale løsninger for samfunnskritisk infrastruktur.  
**Arbeidsprinsipp:** Kunden kjøper ikke antall kodelinjer — kunden kjøper en løsning på et konkret driftsproblem. Vi jobber behovskartleggende, dokumentert og inkrementelt fra første kundemøte til testet leveranse.

---

## 2. Prosjektgruppe og ansvarsfordeling

Prosjektet gjennomføres **individuelt (solo-konsulent)** i regi av **NordicBit Consulting** (logget i [`AVV-003`](./deviations.md#avv-003-individuell-gjennomforing-solo-konsulent)). For å sikre profesjonell struktur og tydelig dekning av alle tre emnene (`01TD01C`, `01TD01D`, `01TD01E`) er arbeidet likevel delt i faste funksjonsroller med egne leveranseansvar:

| Rolle / Fagområde | Ansvarsområde | Ansvarlig |
| :--- | :--- | :--- |
| **Prosjektleder & kundekontakt** | Kundemøter, møtereferat, kravspesifikasjon (MoSCoW), fremdrift, Kanban-tavle, endringshåndtering og salgspitch | Willads Storm-Ritter |
| **Database & datastrukturer (`01TD01E`)** | ER-modellering, normalisering, SQL-skjema, relasjoner, fiktive testdata, historikk/sporbarhet, aggregering | Willads Storm-Ritter |
| **Backend, API & sikkerhet (`01TD01C/D`)** | REST API (HTTP/JSON), forretningslogikk, validering, autentisering, rollebasert tilgangskontroll, feilhåndtering | Willads Storm-Ritter |
| **Webapplikasjon (`01TD01C`)** | Responsivt administrasjonsgrensesnitt for driftskoordinator og leder (oversikt, filtrering, prioritering, statistikk, UU) | Willads Storm-Ritter |
| **Mobilapplikasjon (`01TD01D`)** | Mobiltilpasset applikasjon med egen brukerflyt for feltteknikere ute i felt, koblet til samme REST API | Willads Storm-Ritter |
| **QA, testing & dokumentasjon** | Testplan, automatiserte og manuelle testtilfeller (`TC-*`), sikkerhetssjekk, ADR/avviks-/KI-logging og README | Willads Storm-Ritter |

---

## 3. Valg av oppdragsgiver

**Valgt oppdragsgiver:** **Bane NOR — RailTrack (Digital avvikshåndtering)** *(begrunnet i [`ADR-002`](./decisions.md#adr-002-valg-av-oppdragsgiver--bane-nor-railtrack))*.

**Kort oppsummert:**
- Tydelig driftsproblem: 45 ansatte på 3 geografiske områder jobber i dag med regneark, e-post og manuell kommunikasjon, som gir dobbeltregistrering, manglende oversikt/historikk og svak informasjonsflyt mellom felt og administrasjon.
- Naturlig skille mellom **mobilløsning** (felttekniker som registrerer og oppdaterer avvik i felt) og **webløsning** (driftskoordinator som prioriterer/fordeler og leder som henter ut statistikk/rapporter).
- Sterkt grunnlag for normalisert relasjonsdatabase (brukere, roller, områder/lokasjoner, avvik, historikk) og rollebasert tilgangskontroll.

---

## 4. Felles GitHub-repository og versjonskontroll

**Repository:** `https://github.com/vardaasen/NordicBit-Consulting`

### Planlagt mappestruktur (speiler leveranselisten)
```text
NordicBit-Consulting/
├── README.md                     # Prosjektoversikt, installasjon, oppstart og testing
├── AGENTS.md                     # Prosessregler og sporbarhetskonvensjoner
├── CONTEXT.md                    # Domeneordliste for RailTrack / Bane NOR
├── backlog/                      # Oppgavegrunnlag og rånotater fra kundedialog
├── docs/
│   ├── 00-prosjektorganisering.md# Organisering, roller, fremdrift og rutiner
│   ├── 01-kundemote.md           # Forberedelse, referat og behovsanalyse (BR-*)
│   ├── 02-kravspesifikasjon.md   # MoSCoW-krav (FR-*/NFR-*) og akseptansekriterier
│   ├── 03-systemdokumentasjon.md # Arkitektur, teknologivalg, sikkerhet og UU
│   ├── 04-api-dokumentasjon.md   # REST-endepunkter, JSON-format og feilkoder
│   ├── 05-oppfolgingsmote.md     # Demo onsdag, tilbakemeldinger og endringshåndtering (END-*)
│   ├── 06-testdokumentasjon.md   # Testplan, testtilfeller (TC-*) og resultater
│   ├── 07-salgspitch.*           # Salgspitch og demoplan (torsdag)
│   ├── progress.md               # Tidsstemplet arbeidslogg og vurderingsmatrise
│   ├── decisions.md              # Arkitektur- og prosessbeslutninger (ADR-*)
│   ├── deviations.md             # Avviks- og risikologg (AVV-*)
│   └── ki-logg.md                # Dokumentasjon av vesentlig KI-bruk (KI-*)
├── database/                     # ER-diagram, SQL-skjema og fiktive testdata
├── backend/                      # REST API, forretningslogikk, validering, auth
├── web/                          # Administrativ webapplikasjon (kontor/leder)
└── app/                          # Mobiltilpasset applikasjon (felttekniker)
```

### Git-rutiner
- `main` holdes alltid stabil og kjørbar.
- Arbeid skjer i kortlivede feature- eller dokumentasjonsgrener (`feat/<tema>`, `fix/<tema>`, `docs/<tema>`).
- Små, meningsfulle commits på norsk eller engelsk med tydelig prefiks (f.eks. `docs: etabler prosjektorganisering og kundemøteplan`, `feat(api): legg til filtrering på status`).
- Hemmeligheter (`.env`), lokale databasefiler og OS-filer holdes utenfor repo via `.gitignore`.

---

## 5. Prosjekttavle (Kanban)

Vi bruker en **lettvekts Kanban-tavle i GitHub Projects** direkte knyttet til repositoriet, slik at Issues, commits (`Closes #<nr>`) og fremdrift henger sammen automatisk uten administrativ støy.

### Kolonner (tilpasset solo-arbeidsflyt)
1. **`Backlog`** — Identifiserte arbeidspakker og krav som ikke er planlagt inn ennå.
2. **`Klar`** — Prioriterte, vertikale arbeidspakker (10–15 overordnede oppgaver for hele uken) med tydelige akseptansekriterier.
3. **`Pågår`** *(WIP-grense: maks 1–2)* — Aktiv oppgave under gjennomføring, for å unngå kontekstbytte og halvferdig kode.
4. **`Ferdig`** — Testet, dokumentert og committet til `main` (lukkes automatisk via `Closes #<nr>`).

### Etiketter (Labels)
- **MoSCoW:** `prio:must`, `prio:should`, `prio:could`, `prio:wont`
- **Fagområde:** `area:db`, `area:api`, `area:web`, `area:app`, `area:security`, `area:test`, `area:docs`
- **Type:** `type:feature`, `type:change-request` *(endringsbestilling fra oppfølgingsmøte)*, `type:bug`

---

## 6. Foreløpig fremdriftsplan

Planen er synkronisert med den ordinære arbeidstiden i samlingsuke 49 (mandag–torsdag kl. 10.00–14.30, samt fredag for individuelle fagsamtaler):

| Dag | Hovedmål | Planlagte leveranser og milepæler |
| :--- | :--- | :--- |
| **Mandag 30. nov** | Forstå, organisere og designe | - Prosjektorganisering, repo, Kanban og logging (`00-prosjektorganisering.md`)<br>- **Kundemøte 1** (behovskartlegging) + referat (`01-kundemote.md`)<br>- Prioritert kravspesifikasjon med MoSCoW (`02-kravspesifikasjon.md`)<br>- Systemarkitektur, teknologivalg og foreløpig ER-datamodell (`03-systemdokumentasjon.md`) |
| **Tirsdag 1. des** | Bygge fungerende MVP | - Relasjonsdatabase (min. 4 tabeller) + fiktive seed-data (`database/`)<br>- REST API med CRUD, validering, autentisering og rollebasert tilgang (`backend/`)<br>- Første fungerende versjon av Web (`web/`) og Mobil/App (`app/`) mot samme API<br>- **Milepæl:** Kjørende vertikal MVP klar for demo |
| **Onsdag 2. des** | Kundeoppfølging og endringshåndtering | - **Oppfølgingsmøte med kunden** (live demo av MVP + konkrete avklaringsspørsmål)<br>- Konsekvensanalyse og dokumentert håndtering av endringsbestilling (`05-oppfolgingsmote.md`)<br>- Videreutvikling: implementering av avtalt endring, historikk, søk/filtrering/sortering og sikkerhetsherding |
| **Torsdag 3. des** | Kvalitetssikring, salgspitch og leveranse | - Systematisk funksjons-, validerings-, sikkerhets-, API-, DB- og integrasjonstesting (`06-testdokumentasjon.md`)<br>- Sluttkontroll av dokumentasjon, `README.md` og kodekvalitet<br>- **Salgspitch og live demonstrasjon** (15 min) med faglige spørsmål |
| **Fredag 4. des** | Individuell fagsamtale | - Demonstrasjon og faglig refleksjon over kode, arkitektur, database, API, sikkerhet, testing og egne vurderinger |

---

## 7. Kommunikasjonsrutiner

### Intern kommunikasjon og arbeidsrytme
- **Daily Stand-up (kl. 10.00–10.15):** Tre faste punkter — *hva ble ferdig i går*, *hva er målet i dag*, *hvilke hindringer/risikoer finnes*.
- **Løpende samhandling:** Fast kanal (Microsoft Teams / GitHub Issues) for raske avklaringer, tekniske beslutninger og lenking til PR-er.
- **Daglig sjekkpunkt (kl. 14.15–14.30):** Oppdatering av Kanban-tavle og arbeidslogg (`docs/progress.md`), samt avklaring av neste dags prioritering.
- **Beslutnings- og avviksdisiplin:** Alle vesentlige valg dokumenteres fortløpende i [`docs/decisions.md`](./decisions.md) (`ADR-*`), risikoer/avvik i [`docs/deviations.md`](./deviations.md) (`AVV-*`) og KI-støtte i [`docs/ki-logg.md`](./ki-logg.md) (`KI-*`).

### Ekstern kommunikasjon (med oppdragsgiver / veileder)
- **Forberedte møter:** Alle kundemøter har en skriftlig agenda og forberedte spørsmål i forkant.
- **Profesjonell møteledelse:** Introduksjon av NordicBit Consulting, aktiv lytting, konkrete oppfølgingsspørsmål, muntlig oppsummering for bekreftelse før møteslutt, og avtale om neste steg.
- **Skriftlig referat:** Referat fra hvert kundemøte utarbeides umiddelbart etter møtet og brukes som sporbar kilde for krav (`BR-*`) og endringsbestillinger (`END-*`).
