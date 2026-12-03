# Brukerreiser og rolletilpasset arbeidsflate — RailTrack (Bane NOR)

**Konsulentselskap:** NordicBit Consulting  
**Oppdragsgiver:** Bane NOR *(fiktiv driftsavdeling, 45 ansatte på Område 1, 2 og 3)*  
**Versjon:** 1.2 (02.12.2026 — ledende brukerflyt oppdatert etter oppfølgingsmøte 2 med `END-01`, `END-02` og `END-03`, *før* implementasjon av v1.2)  
**Sporbarhet:** [`docs/01-kundemote.md`](./01-kundemote.md) (`BR-1`–`BR-8`), [`docs/05-oppfolgingsmote.md`](./05-oppfolgingsmote.md) (`END-01`–`END-03`), [`docs/02-kravspesifikasjon.md`](./02-kravspesifikasjon.md) (`FR-1`–`FR-13`, `BH-01`–`BH-06`), [`CONTEXT.md`](../CONTEXT.md)

---

## 1. Domeneanalyse: Styrings-use-cases for orden (`UC-L1`–`UC-L4`)

Kundemøte 1 og oppfølgingsmøte 2 bekreftet at ledelsen og driftskoordinatoren trenger **orden og oversikt** på tvers av Område 1, 2 og 3 uten manuell sammenstilling. Grensesnittet i `/web/ledelse` og `/web/` styres av **fire domene-use-cases** (*Spørsmål → Visuell innsikt → Beslutning*):

| ID | Spørsmål i driftsledelsen | Visuell innsikt i RailTrack | Beslutning / handling |
| :--- | :--- | :--- | :--- |
| **UC-L1** | **Hva brenner akkurat nå?** | KPI-kort for *Kritiske åpne* + handlingskort for kritiske avvik med komponent, område, ansvarlig og relativ alder (*«18 t siden»*) | Umiddelbar eskalering og oppfølging samme dag |
| **UC-L2** | **Ligger noe ufordelt eller står fast?** | Triage-stripe (*Ikke tildelt*, *Kritiske*, *Til kontroll*) + rolig 5-stegs åpent statusløp som avslører flaskehals | Driftskoordinator beskriver oppdrag, tildeler ansvarlig eller purrer kontroll |
| **UC-L3** | **Hvilket område har størst trykk?** | Klikkbar stablet horisontal stolpegraf per område (**Område 1, 2, 3**) segmentert etter *Kritisk / Høy / Middels / Lav* (`%` av åpne) | Sende fagpersonell dit de trengs på tvers av Område 1–3 |
| **UC-L4** | **Hvilken fagkategori driver sesongtrykket?** | Interaktiv **12-måneders stablet sesong × fagkategori SVG-graf** med klikkbare kategorifiltre og årsnormal-linje + innmeldingstakt siste 30 d | Proaktiv kapasitetsstyring og planlegging av inspeksjonsoppdrag |

```mermaid
flowchart LR
    subgraph Sporsmal["Ledelsens & koordinatorens kjernespørsmål (Orden)"]
        Q1["UC-L1: Hva brenner<br/>akkurat nå?"]
        Q2["UC-L2: Ligger noe ufordelt<br/>eller står fast?"]
        Q3["UC-L3: Hvilket område<br/>har størst trykk?"]
        Q4["UC-L4: Hva driver sesongtrykket<br/>over 12 måneder?"]
    end

    subgraph Innsikt["Visuelt situasjonsbilde (/web/ledelse)"]
        I1["4 sammenlignbare KPI-kort +<br/>kritiske avvik med alder"]
        I2["Triage-stripe + 5-stegs<br/>åpent statusløp (flaskehals)"]
        I3["Klikkbar områdebelastning<br/>(Område 1–3 × alvorlighet)"]
        I4["Interaktiv 12-mnd sesong ×<br/>fagkategori SVG-graf + normal"]
    end

    subgraph Beslutning["Operativ beslutning"]
        B1["Prioriter & følg opp<br/>samme dag"]
        B2["Beskriv oppdrag & tildel /<br/>purr Til kontroll (Koordinator)"]
        B3["Send fagpersonell dit de<br/>trengs på tvers av Område 1–3"]
        B4["Planlegg inspeksjonsoppdrag og<br/>forebyggende vedlikehold"]
    end

    Q1 --> I1 --> B1
    Q2 --> I2 --> B2
    Q3 --> I3 --> B3
    Q4 --> I4 --> B4
```

---

## 2. Designprinsipp (v1.2): Beskrevet system — ingen ad-hoc, ingen ubeskrevne oppdrag

Oppfølgingsmøte 2 avklarte en avgjørende sannhet om feltarbeidet (`END-01`, `END-02`, `END-03`, lukker `AVV-005`):
1. **Hele systemet er beskrevet:** Det finnes ingen ad-hoc-lokasjoner i fritekst. Hvert avvik peker alltid til en konkret **komponent** (`komponenter`) som inspiseres, og arver område, fagkategori og sted derfra.
2. **Felttekniker sendes aldri ut på et ubeskrevet oppdrag:** Derfor starter mobilapplikasjonen (`/felt/`) ikke i et tomt skjema, men i **«Mine oppdrag»** — som tydelig skiller mellom:
   - **Inspeksjonsoppdrag** (beskrevne inspeksjoner av en komponent — *hvordan et avvik blir til*: felttekniker åpner oppdraget, inspiserer komponenten og melder avvik direkte fra oppdraget ved funn, eller fullfører uten funn).
   - **Utbedringsoppdrag** (tildelte avvik som alltid har obligatorisk **oppdragsbeskrivelse** + vedlagte **bilder og dokumenter** før utsendelse).
3. **Komponentregister i felt:** Felttekniker kan også slå opp en beskrevet komponent i fanen **«Komponenter & meld avvik»** og melde avvik direkte på den komponenten (med umiddelbar eksakt duplikatsjekk på samme komponent og opplasting av bilder/PDF).

### Oversikt: Signal vs. støy per rolle (v1.2)

| Reise-ID | Rolle | Primær kanal | Startflate | Signal (skal vises tydelig) | Støy / risiko (skjermes som standard) |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **UJ-01** | **Felttekniker** | Mobil-PWA (`/felt/`) | **Mine oppdrag** (inspeksjon + utbedring) & komponentregister | Beskrevne inspeksjonsoppdrag, tildelte utbedringsoppdrag med **oppdragsbeskrivelse** og **bilder/dokumenter**, eksakt duplikatvarsel per komponent | Tomme ad-hoc fritekstskjemaer, lukket historikk fra andre skift og avdelingsstatistikk |
| **UJ-02** | **Driftskoordinator** | Web (`/web/`) | Fullstendig triage- og oppdragsflate | Triage-stripe (*Ikke tildelt*, *Kritiske*, *Til kontroll*), opprettelse av **beskrevne inspeksjonsoppdrag**, påkrevd **oppdragsbeskrivelse** ved tildeling til felttekniker, bilder/dokumenter | Lukkede/arkiverte avvik (kun ved aktivt filter) |
| **UJ-03** | **Feltingeniør** | Web (`/web/`) | Fokusert teknisk arbeidsliste | Egne og tekniske avvik med komponentinfo, bilder/dokumenter, tekniske tiltak og mulighet til å bestille inspeksjonsoppdrag | Styringsgrafer og urelaterte lukkede avvik |
| **UJ-04** | **Geolog** | Web (`/web/`) | Fokusert geologisk fagkø | Avvik i *Grunnforhold og ras* / egne tildelte avvik med komponent, bilder/PDF og geologisk vurdering | Urelaterte fagkategorier og overordnede driftstall |
| **UJ-05** | **Kvalitetsingeniør** | Web (`/web/`) | Kontrollkø (*Til kontroll*) | Avvik klare for kontroll inkl. vedlagte bilder/dokumenter, faglige vurderinger og uforanderlig historikk | Ferske nyregistreringer før utførelse |
| **UJ-06** | **Ledelse** | Web (`/web/ledelse`) | Styringsoversikt (nøkkeltall & sesong) | 4 sammenlignbare KPI-kort, 12-mnd sesong × fagkategori, områdebelastning (1–3), 5-stegs statusløp og valgfri lesenedboring | Registreringsskjemaer og tildelingskontroller |

---

## 3. Visuelle brukerflytdiagrammer (v1.2 — ledende før implementasjon)

### 3.1 Helhetsflyt mellom alle seks roller (fra beskrevet komponent/inspeksjon til lukket avvik)

```mermaid
flowchart LR
    DK["UJ-02 Driftskoordinator<br/>(Web /web/)<br/>Full oversikt · Beskriver oppdrag"]
    FT["UJ-01 Felttekniker<br/>(Mobil /felt/)<br/>Inspeksjon · Utbedring · Bilder/PDF"]
    FI["UJ-03 Feltingeniør<br/>(Web teknisk fagkø)<br/>Teknisk tiltak & dokumentasjon"]
    GEO["UJ-04 Geolog<br/>(Web geologisk fagkø)<br/>Risikovurdering"]
    KI["UJ-05 Kvalitetsingeniør<br/>(Web kontrollkø)<br/>Verifiserer dokumentasjon & vedlegg"]
    LED["UJ-06 Ledelse<br/>(Web /web/ledelse)<br/>12-mnd sesong × fag & nøkkeltall"]

    DK -->|"1. Beskrevet inspeksjonsoppdrag<br/>på konkret komponent"| FT
    FT -->|"2. Melder avvik på komponent<br/>(fra oppdrag / komponentregister) + bilder/PDF"| DK
    DK -->|"3. Prioriterer + tildeler fag"| FI
    DK -->|"Kobler på ved ras/grunn"| GEO
    FI -->|"Teknisk tiltak + dokumenter"| DK
    GEO -->|"Risikovurdering i samme avvik"| FI
    DK -->|"4. Tildeler utbedring med<br/>PÅKREVD oppdragsbeskrivelse"| FT
    FT -->|"5. Dokumenterer utførelse + foto<br/>(Til kontroll)"| KI
    KI -->|"Godkjent dokumentasjon"| DK
    KI -.->|"Mangler → Under utbedring"| FT
    DK -->|"6. Lukker avvik"| LED
    DK -.->|"Sanntidsaggregert (SQL)"| LED
```

### 3.2 Detaljert brukerflyt — Felttekniker (`UJ-01`, Mobil-PWA `/felt/`, v1.2)

```mermaid
flowchart TD
    Start(["Felttekniker logger inn i /felt/<br/>Lander direkte på: Mine oppdrag"]) --> Valg{"Hvilken oppgave i felt?"}

    Valg -->|"1. Utføre inspeksjonsoppdrag<br/>(hvordan et avvik blir til)"| Insp["Åpner beskrevet inspeksjonsoppdrag<br/>(Komponentkode, sted, beskrivelse)"]
    Insp --> Funn{"Oppdaget teknisk avvik<br/>på komponenten?"}
    Funn -->|"Nei"| Fullfor["Marker inspeksjon 'Fullført'"]
    Funn -->|"Ja — Meld avvik fra oppdraget"| KompKlar["Komponent forhåndsvalgt<br/>(Område, kategori og sted arves automatisk)"]

    Valg -->|"2. Slå opp komponent direkte<br/>(Komponenter & meld avvik)"| VelgKomp["Velg beskrevet komponent fra registeret<br/>(filter på Område 1–3 / kode)"]
    VelgKomp --> KompKlar

    KompKlar --> Dup{"Åpne avvik på<br/>samme komponent?"}
    Dup -->|"Ja — Eksakt komponenttreff"| Varsel["Viser duplikatvarsel for komponenten<br/>+ snarvei til eksisterende avvik"]
    Varsel --> Samme{"Samme feil?"}
    Samme -->|"Ja"| Eks["Åpne eksisterende avvik,<br/>legg til bilde/observasjon"]
    Samme -->|"Nei (ny feil på komponenten)"| Lagre["Fyll inn alvorlighet, funn +<br/>last opp bilde/PDF → POST /api/avvik"]
    Dup -->|"Nei"| Lagre
    Lagre --> Bekreft["Lagret med komponent_id,<br/>evt. inspeksjonsoppdrag_id og vedlegg"]

    Valg -->|"3. Utføre tildelt utbedringsoppdrag"| Utb["Åpne tildelt avvik i Mine oppdrag:<br/>Les påkrevd oppdragsbeskrivelse +<br/>åpne vedlagte bilder og PDF-dokumenter"]
    Utb --> Dok["Last opp dokumentasjonsbilde/PDF +<br/>registrer 'Utført arbeid'"]
    Dok --> Kontroll["Sett status 'Til kontroll'<br/>→ sendes til Kvalitetsingeniør"]
```

### 3.3 Detaljert brukerflyt — Kontor, Fag og Ledelse (`UJ-02`–`UJ-06`, Web `/web/`, v1.2)

```mermaid
flowchart TD
    Login(["Innlogging i /web/login"]) --> Rolle{"Brukerens rolle?"}

    Rolle -->|"Ledelse (UJ-06)"| Dash["Rutes direkte til /web/ledelse<br/>4 KPI-kort · 12-mnd sesong × fag · Område 1–3"]
    Dash -.->|"Valgfri nedboring"| Lese["Skrivebeskyttet liste<br/>(?vis=alle / ?omrade=id)"]

    Rolle -->|"Driftskoordinator (UJ-02)"| Triage["Full oversikt + triage-stripe:<br/>Ikke tildelt · Kritiske · Til kontroll · Inspeksjonsoppdrag"]
    Triage --> OppInsp["Opprett beskrevet inspeksjonsoppdrag<br/>(Komponent + mottaker + beskrivelse)"]
    Triage --> Tildel["Behandle avvik: prioriter, last opp dokumenter,<br/>skriv PÅKREVD oppdragsbeskrivelse før tildeling til Felttekniker"]
    Tildel --> ValBesk{"Oppdragsbeskrivelse<br/>utfylt?"}
    ValBesk -->|"Nei (til Felttekniker)"| Avvis["Serverside 400 + tydelig melding<br/>(aldri ubeskrevet oppdrag)"]
    ValBesk -->|"Ja"| LagreTildel["Tildelt + logget i uforanderlig historikk"]

    Rolle -->|"Geolog / Feltingeniør (UJ-03/04)"| Fag["Fokusert fagkø med komponentinfo"]
    Fag --> Vurd["Legg inn faglig vurdering +<br/>last opp tegning/PDF/bilde på samme avvik"]

    Rolle -->|"Kvalitetsingeniør (UJ-05)"| Kval["Kontrollkø (status: Til kontroll)"]
    Kval --> LesHist["Gjennomgår vurderinger, bilder/PDF<br/>og uforanderlig endringshistorikk"]
    LesHist --> Kont{"Dokumentasjon og<br/>sporbarhet ok?"}
    Kont -->|"Ja"| Godk["Registrer 'Kvalitetskontroll'<br/>→ klar for lukking av koordinator"]
    Kont -->|"Nei"| Retur["Send tilbake til 'Under utbedring'<br/>med begrunnelse i historikk"]
```

---

## 4. Detaljerte brukerreiser (`UJ-01`–`UJ-06`)

### `UJ-01` — Felttekniker: Inspeksjonsoppdrag, komponentbasert avvik og utbedring med vedlegg
- **Kravsporing:** `BR-1`, `BR-3`, `BR-5`, `BR-8`, `END-01`, `END-02`, `END-03`, `FR-1`, `FR-3`, `FR-5`, `FR-9`, `FR-11`, `FR-13`, `BH-01`
- **Situasjon:** Henrik (felttekniker) starter skiftet ute langs sporet. Han sendes aldri ut på et ubeskrevet oppdrag — alle oppdrag har en konkret komponent og tydelig beskrivelse.
- **Brukerreise:**
  1. **Startflate (`Mine oppdrag`):** Logger inn i `/felt/` og lander direkte på sine aktive **Inspeksjonsoppdrag** og **Utbedringsoppdrag** (dataminimert på serversiden — ingen lukket støy eller andres køer).
  2. **Hvordan et avvik blir til (vei 1 — fra inspeksjonsoppdrag):** Åpner inspeksjonsoppdraget *«Kontroll av sporveksel SPV-104 (Stasjon Nord)»*, leser oppdragsbeskrivelsen og trykker **«Meld avvik på komponenten»**. Komponent, område, kategori og sted fylles inn automatisk — uten fritekst-gjetting.
  3. **Hvordan et avvik blir til (vei 2 — fra komponentregisteret):** Under fanen **«Komponenter & meld avvik»** kan Henrik velge enhver beskrevet komponent i Område 1–3, se eksakt duplikatvarsel for komponenten, og melde avvik direkte med opplastet bilde/PDF.
  4. **Utbedring med bilder og dokumenter:** På tildelte utbedringsoppdrag leser Henrik den obligatoriske **oppdragsbeskrivelsen**, åpner vedlagte bilder/PDF-dokumenter fra ingeniør/koordinator, laster opp dokumentasjonsbilde etter utført arbeid og setter status til `Til kontroll`.

### `UJ-02` — Driftskoordinator: Full oversikt, inspeksjonsoppdrag og beskrevne utbedringer
- **Kravsporing:** `BR-2`, `BR-4`, `BR-6`, `END-01`, `END-02`, `END-03`, `FR-2`, `FR-4`, `FR-6`, `FR-7`, `FR-10`, `FR-11`, `FR-13`, `BH-02`, `BH-06`
- **Brukerreise:**
  1. **Full oversikt:** Kari (driftskoordinator) lander på `/web/` med triage-stripe (*Ikke tildelt*, *Kritiske åpne*, *Til kontroll*, *Alle åpne*, *Alle inkl. lukkede*), sorterbare kolonner inkl. komponentkode, og tilgang til oversikt/opprettelse av **Inspeksjonsoppdrag**.
  2. **Utsendelse av inspeksjonsoppdrag:** Oppretter nytt inspeksjonsoppdrag knyttet til en konkret komponent med tydelig tittel, planlagt dato, mottaker og påkrevd beskrivelse.
  3. **Tildeling av utbedringsoppdrag:** Før Kari kan tildele et avvik til en felttekniker, skriver hun en tydelig **oppdragsbeskrivelse** (og laster eventuelt opp teknisk tegning/PDF eller bilde). Forsøk på tildeling uten beskrivelse blokkeres på serversiden (`400 Bad Request`).
  4. **Lukking og arkivering:** Lukker avvik etter kvalitetskontroll eller myk-arkiverer feilregistreringer med bevart historikk.

### `UJ-03` — Feltingeniør: Teknisk analyse, tiltak og vedlegg på enkeltavvik
- **Kravsporing:** `BR-4`, `BR-5`, `BR-6`, `END-01`, `END-03`, `FR-5`, `FR-6`, `FR-7`, `FR-11`, `FR-13`, `BH-03`
- **Brukerreise:** Lander i fokusert teknisk arbeidsliste, vurderer avviket på komponenten, laster opp tekniske dokumenter/tegninger (PDF/bilde) og dokumenterer `Teknisk tiltak` i samme avvik. Kan også opprette beskrevne inspeksjonsoppdrag for oppfølgende feltkontroll.

### `UJ-04` — Geolog: Geologisk risikovurdering på tvers av områder
- **Kravsporing:** `BR-2`, `BR-5`, `END-01`, `FR-5`, `FR-6`, `FR-7`, `FR-11`, `BH-03`
- **Brukerreise:** Lander i geologisk fagkø (*Grunnforhold og ras*), åpner avvik på konkret komponent (f.eks. skjæring/skråning), inspiserer opplastede feltbilder og legger inn `Geologisk risiko` (evt. med geologisk rapport-PDF).

### `UJ-05` — Kvalitetsingeniør: Dokumentasjonskontroll inkl. vedlegg før lukking
- **Kravsporing:** `BR-5`, `BR-6`, `END-01`, `FR-5`, `FR-6`, `FR-7`, `FR-8`, `FR-11`, `BH-04`
- **Brukerreise:** Lander direkte i kontrollkøen (*Til kontroll*), verifiserer hele kjeden (oppdragsbeskrivelse, faglige vurderinger, opplastede bilder/PDF-dokumenter og uforanderlig historikk), og godkjenner eller sender tilbake til `Under utbedring`.

### `UJ-06` — Ledelse: Styringsoversikt, sesong × fagkategori og områdebelastning
- **Kravsporing:** `BR-7`, `FR-8`, `BH-05` *(godkjent uten endringer i oppfølgingsmøte 2)*
- **Brukerreise:** Lander direkte på `/web/ledelse` med 4 sammenlignbare KPI-kort, interaktiv 12-måneders sesong × fagkategori-graf, klikkbar områdebelastning (Område 1–3), 5-stegs åpent statusløp og skrivebeskyttet nedboring.
