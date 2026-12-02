# Brukerreiser og rolletilpasset arbeidsflate — RailTrack (Bane NOR)

**Konsulentselskap:** NordicBit Consulting  
**Oppdragsgiver:** Bane NOR *(fiktiv driftsavdeling, 45 ansatte på Område 1, 2 og 3)*  
**Versjon:** 1.0 (02.12.2026 — utarbeidet før oppfølgingsmøte og videre tilpasning av grensesnitt)  
**Sporbarhet:** [`docs/01-kundemote.md`](./01-kundemote.md) (`BR-1`–`BR-8`), [`docs/02-kravspesifikasjon.md`](./02-kravspesifikasjon.md) (`FR-1`–`FR-10`, `BH-01`–`BH-06`), [`CONTEXT.md`](../CONTEXT.md)

---

## 1. Domeneanalyse: Styrings-use-cases for orden (`UC-L1`–`UC-L4`)

Kundemøte 1 ble gjennomført med ledelsen, som uttrykte ett overordnet mål: **orden og oversikt** i en driftsavdeling på 45 ansatte fordelt på Område 1, 2 og 3 (erstatte en åpen Outlook-pool). Mens detaljene rundt feltarbeid har kjente domenehull inntil brukertest med felttekniker (`AVV-005`), er ledelsens og driftskoordinatorens beslutningsbehov godt dokumentert (`BR-2`, `BR-4`, `BR-7`).

Grensesnittet i `/web/ledelse` og `/web/` styres derfor av **fire domene-use-cases** (*Spørsmål → Visuell innsikt → Beslutning*) — ikke av en generell databasetabell:

| ID | Spørsmål i driftsledelsen | Visuell innsikt i RailTrack | Beslutning / handling |
| :--- | :--- | :--- | :--- |
| **UC-L1** | **Hva brenner akkurat nå?** | Handlingskort for kritiske åpne avvik med område, sted, ansvarlig og relativ alder (*«18 t siden»*) | Umiddelbar eskalering og oppfølging samme dag |
| **UC-L2** | **Ligger noe ufordelt eller står fast?** | Teller for *uten ansvarlig* + visuelt 6-stegs statusløp (*Registrert → … → Til kontroll → Lukket*) som avslører flaskehals | Driftskoordinator tildeler ansvarlig på tvers av områder eller purrer kontroll |
| **UC-L3** | **Hvilket område har størst trykk?** | Stablet horisontal stolpegraf per område (**Område 1, 2, 3**) segmentert etter *Kritisk / Høy / Middels / Lav* | Omfordele fagressurser (ingeniør/geolog) mellom områdene |
| **UC-L4** | **Tar vi igjen etterslepet, eller vokser køen?** | Inline SVG-trendgraf (*Innmeldte vs. Lukkede siste 7 dager*) med én-setnings konklusjon + kategorifordeling | Proaktiv kapasitetsstyring og forebyggende vedlikehold |

```mermaid
flowchart LR
    subgraph Sporsmal["Ledelsens & koordinatorens kjernespørsmål (Orden)"]
        Q1["UC-L1: Hva brenner<br/>akkurat nå?"]
        Q2["UC-L2: Ligger noe ufordelt<br/>eller står fast?"]
        Q3["UC-L3: Hvilket område<br/>har størst trykk?"]
        Q4["UC-L4: Vokser eller<br/>synker etterslepet?"]
    end

    subgraph Innsikt["Visuelt situasjonsbilde (/web/ledelse)"]
        I1["Kontekst-KPI + kort for<br/>kritiske avvik med alder"]
        I2["Ufordelt-signal + 6-stegs<br/>flaskehalsoversikt (statusløp)"]
        I3["Stablet stolpegraf per område<br/>(Område 1–3 × alvorlighet)"]
        I4["SVG-trendgraf (7 dager)<br/>Innmeldte vs. Lukkede + konklusjon"]
    end

    subgraph Beslutning["Operativ beslutning"]
        B1["Prioriter & følg opp<br/>samme dag"]
        B2["Tildel ansvarlig / purr<br/>Til kontroll (Driftskoordinator)"]
        B3["Omfordel fagressurser<br/>på tvers av Område 1–3"]
        B4["Styr kapasitet og<br/>forebyggende tiltak"]
    end

    Q1 --> I1 --> B1
    Q2 --> I2 --> B2
    Q3 --> I3 --> B3
    Q4 --> I4 --> B4
```

---

## 2. Designprinsipp: Fra felles databasevisning til målrettede brukerreiser

I første tekniske prototype (MVP v1.0) ble felles datagrunnlag, tilgangsstyring (RBAC) og arbeidsflyt etablert, men alle seks roller landet på den samme samlede tabellvisningen i webapplikasjonen. En slik felles visning løser *strukturert lagring*, men gjenspeiler ikke det ulike behovet hver rolle har i arbeidshverdagen.

Overgangen fra dagens åpne Outlook-pool — der alle ser alt og mange analyserer ustrukturert — til et profesjonelt avvikssystem krever en bevisst avveining mellom **åpenhet** og **arbeidsdeling**:

- **Kontor og styring (*Ledelse*, *Driftskoordinator*)** trenger overblikk umiddelbart: nøkkeltall, flaskehalser, sammenhenger på tvers av Område 1–3 og utvikling over tid (hva fortiden viser om kommende risikoområder og trender).
- **Faglig analyse og kontroll (*Feltingeniør*, *Geolog*, *Kvalitetsingeniør*)** trenger arbeidsro på **enkeltavviket** som skal vurderes eller kontrolleres. Overordnede driftstall og urelaterte avvik fra andre fagområder skaper støy i faganalysen.
- **Operativt feltarbeid (*Felttekniker*)** handler om rask, korrekt registrering og dokumentasjon av utførte tiltak — ikke om å analysere hele avdelingens avviksbase. Når feltteknikeren står på et bestemt **sted**, er **stedets historikk** nyttig for å unngå duplikater og gi kontekst til registreringen, men overordnet analyse bør skjermes bort fordi feltrollen mangler helhetlig datagrunnlag for sikker analyse.

### Oversikt: Signal vs. støy per rolle

| Reise-ID | Rolle | Primær kanal | Startflate | Signal (skal vises tydelig) | Støy / risiko (skjermes som standard) |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **UJ-01** | **Felttekniker** | Mobil-PWA (`/felt/`) *(sekundært forenklet web)* | Registrer avvik + egne oppdrag | Enkelt registreringsskjema, **stedshistorikk** og duplikatvarsel for valgt sted, egne tildelte utbedringer | Alle andres avvik, avdelingsstatistikk og trendanalyser |
| **UJ-02** | **Driftskoordinator** | Web (`/web/`) | Triage- og fordelingsflate | Kompakt nøkkeltallstripe + kø med **nye, utildelte og kritiske** avvik på tvers av Område 1–3 | Lukkede og arkiverte avvik (kun ved aktivt filter) |
| **UJ-03** | **Feltingeniør** | Web (`/web/`) | Fokusert teknisk arbeidsliste | Egne tildelte avvik og åpne avvik til teknisk vurdering, stedshistorikk og faglige vurderinger på samme avvik | Styringsgrafer, trender og urelaterte lukkede avvik |
| **UJ-04** | **Geolog** | Web (`/web/`) | Fokusert geologisk fagkø | Avvik i *Grunnforhold og ras* / egne tildelte avvik med geologisk historikk på stedet | Avvik i urelaterte tekniske fag (f.eks. signal/gjerde) og overordnede driftstall |
| **UJ-05** | **Kvalitetsingeniør** | Web (`/web/`) | Kontrollkø (*Til kontroll*) | Avvik klare for dokumentasjonskontroll, full sporbar historikk og alle faglige vurderinger; nøkkeltall i egen fane | Daglig støy fra ferske nyregistreringer før utbedring |
| **UJ-06** | **Ledelse** | Web (`/web/ledelse`) | Styringsoversikt (nøkkeltall & trender) | Aggregerte tall per område, kritiske åpne avvik, utvikling over tid (fortid → fremtid), frivillig nedboring i lesemodus | Registreringsskjemaer, tildelingskontroller og detaljert avviksbehandling |

---

## 2. Visuelle brukerflytdiagrammer

### 2.1 Helhetsflyt mellom alle seks roller (ett felles avvik, ulike utsnitt)

```mermaid
flowchart LR
    FT["UJ-01 Felttekniker<br/>(Mobil /felt/)<br/>Registrerer + stedsforslag"]
    DK["UJ-02 Driftskoordinator<br/>(Web triage-stripe)<br/>Prioriterer & tildeler oppdrag"]
    FI["UJ-03 Feltingeniør<br/>(Web teknisk fagkø)<br/>Teknisk tiltak"]
    GEO["UJ-04 Geolog<br/>(Web geologisk fagkø)<br/>Risikovurdering"]
    KI["UJ-05 Kvalitetsingeniør<br/>(Web kontrollkø)<br/>Verifiserer dokumentasjon"]
    LED["UJ-06 Ledelse<br/>(Web /web/ledelse)<br/>Nøkkeltall & 7-dagers trend"]

    FT -->|"Nytt avvik (Registrert)"| DK
    DK -->|"Tildeler oppdrag + prioritet"| FI
    DK -->|"Tildeler utførelse"| FT
    DK -->|"Kobler på ved ras/grunn"| GEO
    FI -->|"Teknisk tiltak"| FT
    GEO -->|"Risikovurdering i samme avvik"| FI
    FT -->|"Utført arbeid (Til kontroll)"| KI
    KI -->|"Godkjent dokumentasjon"| DK
    KI -.->|"Mangler → Under utbedring"| FT
    DK -->|"Lukker avvik"| LED
    DK -.->|"Sanntidsaggregert (SQL)"| LED
```

### 2.2 Detaljert brukerflyt — Felttekniker (`UJ-01`, Mobil-PWA `/felt/`)

```mermaid
flowchart TD
    Start(["Felttekniker logger inn i /felt/"]) --> Valg{"Hva skal gjøres?"}

    Valg -->|"Rapportere nytt funn"| Skjema["Velg Område 1–3, Kategori,<br/>Alvorlighetsgrad og Sted<br/>(forslag fra kjente steder i området)"]
    Skjema --> Sjekk{"Åpne avvik på<br/>samme sted/kategori?"}

    Sjekk -->|"Ja — Mulig duplikat<br/>eller relatert sted"| Varsel["Viser varselkort med<br/>tittel, status og beskrivelse"]
    Varsel --> Besl{"Samme feil?"}
    Besl -->|"Ja"| Eks["Åpne eksisterende avvik<br/>og legg til observasjon"]
    Besl -->|"Nei (ny feil / sammenheng)"| Lagre["Send inn nytt avvik<br/>(POST /api/avvik)"]
    Sjekk -->|"Nei"| Lagre
    Lagre --> Bekreft["Lagret med status Registrert<br/>og initial historikk"]

    Valg -->|"Utføre tildelt oppdrag"| Mine["Fane: Mine oppdrag<br/>(kun egne tildelte & innmeldte —<br/>dataminimering på tjener)"]
    Mine --> Utfor["Åpne tildelt avvik,<br/>registrer 'Utført arbeid'"]
    Utfor --> Kontroll["Sett status 'Til kontroll'<br/>→ sendes til Kvalitetsingeniør"]
```

### 2.3 Detaljert brukerflyt — Kontor, Fag og Ledelse (`UJ-02`–`UJ-06`, Web `/web/`)

```mermaid
flowchart TD
    Login(["Innlogging i /web/login"]) --> Rolle{"Brukerens rolle?"}

    Rolle -->|"Ledelse (UJ-06)"| Dash["Rutes direkte til /web/ledelse<br/>4 KPI-kort · Område 1–3 · 7-dagers trend"]
    Dash -.->|"Valgfri nedboring"| Lese["Skrivebeskyttet liste<br/>(?vis=alle)"]

    Rolle -->|"Driftskoordinator (UJ-02)"| Triage["Triage-stripe øverst:<br/>Ikke tildelt · Kritiske · Til kontroll · Åpne"]
    Triage --> Tildel["Prioriter alvorlighet,<br/>tildel oppdrag til fag/felt,<br/>lukk eller arkiver feilregistrering"]

    Rolle -->|"Geolog / Feltingeniør (UJ-03/04)"| Fag["Fokusert fagkø<br/>(f.eks. Grunnforhold og ras)"]
    Fag --> Vurd["Legg inn faglig vurdering<br/>på samme avvik (uten duplikat)"]

    Rolle -->|"Kvalitetsingeniør (UJ-05)"| Kval["Kontrollkø (status: Til kontroll)"]
    Kval --> LesHist["Gjennomgår faglige vurderinger<br/>og uforanderlig endringshistorikk"]
    LesHist --> Kont{"Dokumentasjon og<br/>sporbarhet ok?"}
    Kont -->|"Ja"| Godk["Registrer 'Kvalitetskontroll'<br/>→ klar for lukking"]
    Kont -->|"Nei"| Retur["Send tilbake til 'Under utbedring'<br/>med begrunnelse i historikk"]
```

---

## 3. Detaljerte brukerreiser (`UJ-01`–`UJ-06`)

### `UJ-01` — Felttekniker: Registrere avvik og dokumentere utført tiltak
- **Kravsporing:** `BR-1`, `BR-3`, `BR-5`, `BR-8`, `FR-1`, `FR-3`, `FR-5`, `FR-9`, `BH-01`
- **Situasjon:** Henrik (felttekniker) oppdager vannsig og løs pukk ved en skjæring i Område 2 under befaring. Han bruker mobiltelefon i felt og skal melde fra raskt uten å skrive e-post eller opprette duplikat fra forrige skift.
- **Brukerreise:**
  1. **Startflate:** Åpner `/felt/` og logger inn. Lander direkte i **«Registrer avvik»** med store berøringsvennlige valg — ikke i en stor tabell over hele avdelingen.
  2. **Strukturert registrering:** Velger `Område 2`, `Grunnforhold og ras`, foreløpig alvorlighetsgrad (`Høy`) og skriver inn `Sted` (`Skjæring km 142,8`).
  3. **Stedshistorikk og duplikatvarsel:** Systemet sjekker umiddelbart åpne og nylige avvik for **dette stedet i dette området**.
     - *Hvis et åpent avvik allerede finnes:* Viser tydelig duplikatvarsel med knapp for å åpne det eksisterende avviket og legge til oppdatert observasjon i stedet for ny registrering.
     - *Hvis stedet har tidligere historikk:* Felttekniker får lokal kontekst for å skrive en bedre beskrivelse, uten å distraheres av andre steder eller driftstrender.
  4. **Innsending og feiltoleranse:** Sender inn avviket (`POST /api/avvik`). Ved midlertidig nettverksfeil beholdes teksten i skjemaet slik at intet feltarbeid går tapt.
  5. **Utførelse av egne oppdrag:** Under fanen **«Mine oppdrag»** ser Henrik kun avvik som er tildelt ham. Han dokumenterer utført arbeid (`Utført arbeid`) og flytter status til `Til kontroll`.
- **Bevisst avgrensning:** Felttekniker eksponeres ikke for overordnede nøkkeltall, trendgrafer eller andre områders uprioriterte køer.

---

### `UJ-02` — Driftskoordinator: Triage, prioritering og tildeling på tvers av områder
- **Kravsporing:** `BR-2`, `BR-4`, `BR-6`, `FR-2`, `FR-4`, `FR-6`, `FR-7`, `FR-10`, `BH-02`, `BH-06`
- **Situasjon:** Kari (driftskoordinator) starter arbeidsdagen på kontoret og skal fordele innkomne avvik på tvers av Område 1, 2 og 3 slik at kritiske feil håndteres først.
- **Brukerreise:**
  1. **Startflate:** Logger inn på `/web/` og lander på **Triage- og fordelingsflaten** med en kompakt statusstripe øverst (*Nye / ikke tildelt*, *Kritiske åpne*, *Til kontroll*) og standardfilter på **aktive, åpne avvik sortert etter alvorlighetsgrad**.
  2. **Prioritering:** Ser umiddelbart nye innmeldinger (`Registrert`) og kritiske avvik øverst, uten støy fra lukkede avvik.
  3. **Tildeling på tvers av områder:** Åpner et avvik i Område 2, oppjusterer alvorlighetsgrad til `Kritisk` og tildeler ansvarlig feltingeniør (selv om vedkommende vanligvis arbeider i Område 1). Status flyttes automatisk fra `Registrert` til `Tildelt`, og endringen logges i uforanderlig historikk.
  4. **Feilregistrering og lukking:** Ved opplagt feilregistrering kan Kari arkivere avviket (`myk arkivering`) slik at det fjernes fra aktiv kø mens historikken bevares. Etter godkjent kvalitetskontroll lukker hun avviket (`Til kontroll → Lukket`).
  5. **Overblikk ved behov:** Kan veksle til **Ledelsesoversikt** for kapasitets- og områdeoversikt på tvers av Område 1–3.

---

### `UJ-03` — Feltingeniør: Teknisk analyse og tiltaksstyring på enkeltavvik
- **Kravsporing:** `BR-4`, `BR-5`, `BR-6`, `FR-5`, `FR-6`, `FR-7`, `BH-03`
- **Situasjon:** Ingrid (feltingeniør) har fått tildelt et kritisk avvik om løse masser og et signalavvik. Hun trenger full teknisk detalj på disse avvikene uten forstyrrelser fra ledelsesrapportering.
- **Brukerreise:**
  1. **Startflate:** Lander i **«Mine og tekniske avvik»** — en fokusert arbeidsliste forhåndsfiltrert på avvik tildelt henne eller i status `Tildelt` / `Under vurdering`.
  2. **Faglig vurdering i samme avvik:** Åpner avviket, leser feltteknikerens opprinnelige observasjon og eventuelle tidligere registreringer på samme sted, og legger inn en strukturert vurdering (`Teknisk tiltak`: midlertidig hastighetsnedsettelse til 40 km/t).
  3. **Samarbeid uten duplikater:** Setter status til `Under vurdering` slik at geolog kan legge inn sin risikovurdering på det samme avviket.
  4. **Oppfølging:** Når tiltak er beskrevet og avklart, flyttes avviket videre til `Under utbedring`.
- **Bevisst avgrensning:** Ingen nøkkeltallpaneler eller trender i startflaten; fokus ligger utelukkende på presis behandling av enkeltavvik.

---

### `UJ-04` — Geolog: Geologisk risikovurdering på tvers av områder
- **Kravsporing:** `BR-2`, `BR-5`, `FR-5`, `FR-6`, `FR-7`, `BH-03`
- **Situasjon:** Mads (geolog) bistår alle tre områdene ved rasfare, vannsig og stabilitetsavvik. Han har verken behov for å se signalfeil eller å forholde seg til gjerdeskader.
- **Brukerreise:**
  1. **Startflate:** Lander i **«Geologiske avvik»** — forhåndsfiltrert på kategori `Grunnforhold og ras` (samt eventuelle avvik direkte tildelt ham) med åpne avvik sortert etter alvorlighetsgrad.
  2. **Fokusert vurdering:** Åpner avviket ved `Skjæring km 142,8`, ser feltteknikerens observasjon og feltingeniørens tiltak samlet, og legger inn vurdering av typen `Geologisk risiko`.
  3. **Sporbar dokumentasjon:** Vurderingen lagres med tidsstempel og rolle (`Geolog`) direkte på avviket, synlig for ingeniør, felttekniker og kvalitetsingeniør uten e-posttråder.
- **Bevisst avgrensning:** Skjermet fra urelaterte tekniske kategorier og overordnede styringsgrafer i standardvisningen.

---

### `UJ-05` — Kvalitetsingeniør: Dokumentasjonskontroll før lukking
- **Kravsporing:** `BR-5`, `BR-6`, `FR-5`, `FR-6`, `FR-7`, `FR-8`, `BH-04`
- **Situasjon:** Nora (kvalitetsingeniør) skal verifisere at utbedrede avvik er forsvarlig dokumentert før de lukkes, uten å måtte lete gjennom åpne eller nymeldte avvik.
- **Brukerreise:**
  1. **Startflate:** Lander direkte i **«Kontrollkø (Til kontroll)»** — kun avvik der felttekniker har meldt arbeidet ferdig.
  2. **Verifisering av kjeden:** Åpner avviket og kontrollerer komplett sporbar historikk + faglige vurderinger (`Teknisk tiltak`, `Geologisk risiko`, `Utført arbeid`).
  3. **Beslutning:**
     - *Godkjent:* Registrerer vurdering av typen `Kvalitetskontroll` («Dokumentasjon og måleverdier godkjent for lukking»), slik at driftskoordinator kan lukke avviket.
     - *Mangelfull dokumentasjon:* Registrerer mangelen og sender avviket tilbake (`Til kontroll → Under utbedring`) med begrunnelse i historikken.
  4. **Kvalitetstrender ved behov:** Har tilgang til nøkkeltallsfanen for å oppdage gjentakende feilkategorier på tvers av Område 1–3.

---

### `UJ-06` — Ledelse: Styringsoversikt, trender og risikobilde
- **Kravsporing:** `BR-7`, `FR-8`, `BH-05`
- **Situasjon:** Olav (ledelse) har ansvar for driftsavdelingen på tvers av Område 1, 2 og 3. Han ønsker umiddelbart svar på: *Hvor brenner det nå? Hvor hoper avvikene seg opp? Og hva forteller utviklingen over tid om fremtidig risiko og ressursbehov?*
- **Brukerreise:**
  1. **Startflate:** Logger inn på `/web/` og rutes **direkte til Ledelsesoversikten (`/web/ledelse`)** — aldri til en rå tabell med opprettelsesknapper.
  2. **Nåbilde:** Ser nøkkeltallskort (*Åpne avvik*, *Kritiske åpne*, *Lukkede*) og sammenligning mellom **Område 1, 2 og 3**.
  3. **Fortid og trender (fremtidsbilde):** Ser fordeling per kategori og status samt tidsutvikling (innmeldte vs. lukkede over tid / hvor restansen vokser), slik at vedlikehold og bemanning kan styres proaktivt.
  4. **Frivillig nedboring (kun lesing):** Kan klikke seg inn i en skrivebeskyttet oversikt over kritiske avvik dersom et nøkkeltall krever nærmere forklaring, uten mulighet til å forstyrre den operative behandlingen.

---

## 4. Organisatorisk overgang og beslutningspunkt i oppfølgingsmøtet (onsdag 2. desember)

En strengere arbeidsdeling enn i dagens åpne Outlook-pool er ofte nødvendig for å redusere støy, hindre feilanalyse på ufullstendig grunnlag og skape tydelig ansvarsfordeling — men endring av innarbeidet kultur bør avklares eksplisitt med kunden.

I oppfølgingsmøtet onsdag presenterer NordicBit Consulting derfor to konkrete driftsmodeller basert på brukerreisene over:

- **Modell A — Streng rolletilpasning (anbefalt for operativ ro):**
  - *Felttekniker* ser kun registrering (med stedshistorikk/duplikatvarsel) og egne tildelte oppdrag.
  - *Fagspesialister* ser kun avvik som er relevante for deres fag/kø (uten styringsstatistikk).
  - *Ledelse* lander rett på nøkkeltall og trender med skrivebeskyttet nedboring.
- **Modell B — Myk overgang (rolletilpasset startflate + valgfri full liste):**
  - Hver rolle lander på sin skreddersydde startflate som standard (reduserer støy i hverdagen), men fagpersoner kan velge «Vis alle åpne avvik» dersom de trenger ekstra kontekst i en overgangsperiode.

Kundens valg logges som formell beslutning / endringsbestilling (`END-*`) i [`docs/05-oppfolgingsmote.md`](./05-oppfolgingsmote.md).
