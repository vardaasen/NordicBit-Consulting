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

## 2. Designprinsipp (v2): Lean-inspirert flytstyring (WIP = 1 i felt), beskrevet system og ingen ubeskrevne oppdrag

Oppfølgingsmøte 2 og faglig designgjennomgang forankrer RailTrack i kjente drifts- og flytprinsipper — utledet fra `BR-2`, `BR-4` og `A1`/`A3` (erstatte åpen Outlook-pool uten prioritering; designhypotese som demonstreres for kunden):
- **Lean & Kanban (Toyota Production System / David J. Anderson):** I dag jobber avdelingen med hele oppdragsmengden samtidig i en åpen Outlook-pool (*alt på én gang*, usynlige køer). RailTrack innfører **Flyttavle** for driftskoordinator (5 aktive kolonner med antall og eldste alder per kolonne som køsignal) og **Fokuskort (`WIP = 1` som visningsregel, ikke hard lås)** i felt (reduserer kontekstbytte, gjennomløpstid, feillogging og duplikater etter Little's Law, samtidig som tekniker kan bytte via *Neste i køen* hvis et spor er stengt/blokkert).
- **ISO 55000 / ITIL (Anleggsforvaltning & kontrollert livssyklus):** Hele jernbanesystemet er beskrevet (`komponenter`), **ingen avvik skjer ad-hoc**, og hvert avvik peker alltid til en konkret komponent med sporbar tverrfaglig vurdering, vedlegg og uforanderlig historikk før lukking.
- **Verktøy + arbeidskultur (rådgivning til ledelse):** Teknologi alene endrer ikke arbeidskultur. RailTrack leveres derfor sammen med to konkrete innføringsscenarier for ledelsen (morgen-triage på flyttavle + gradvis overgang fra brannslukking).

### Konsekvens for felt- og kontorflyt (`END-01`–`END-03`, lukker `AVV-005`):
1. **Hele systemet er beskrevet:** Det finnes ingen ad-hoc-lokasjoner i fritekst. Hvert avvik peker alltid til en konkret **komponent** (`komponenter`) som inspiseres, og arver område, fagkategori og sted derfra.
2. **Felttekniker styres av driftskoordinator (deterministisk fokuskø):** Mobilapplikasjonen (`/felt/`) viser **ett aktivt oppdrag i fokus** prioritert deterministisk: **1) Utbedringsoppdrag** (alvorlighetsgrad → eldst først), **2) Inspeksjonsoppdrag** (`Pågår` før `Planlagt`, deretter `planlagt_dato`). Kommende oppdrag ligger sammenlagt i *Neste i køen* slik at tekniker kan bytte dersom aktivt oppdrag er blokkert.
3. **Komponentregister i felt (sekundær vei):** Felttekniker kan ved behov slå opp en beskrevet komponent i fanen **«Komponenter»** og melde avvik direkte med umiddelbar eksakt duplikatkontroll på komponenten.

### Oversikt: Signal vs. støy per rolle (v1.2)

| Reise-ID | Rolle | Primær kanal | Startflate | Signal (skal vises tydelig) | Støy / risiko (skjermes som standard) |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **UJ-01** | **Felttekniker** | Mobil-PWA (`/felt/`) | **Aktivt oppdrag nå** *(koordinatordrevet — kun ett oppdrag i fokus)* | Det ene gjeldende oppdraget (Inspeksjon eller Utbedring) med komponentkode, **oppdragsbeskrivelse**, **bilder/dokumenter** og én-hånds primærhandlinger; kommende oppdrag skjult bak «Neste i køen»; sekundær fane for komponentregister med eksakt duplikatkontroll | Lange lister, frie søke-/områdefiltre, tomme ad-hoc-skjemaer, lukket historikk og avdelingsstatistikk |
| **UJ-02** | **Driftskoordinator** | Web (`/web/` & `/web/inspeksjoner`) | **Banekart (Område 1–3)** + *Krever beslutning* + sidepanel *(sekundært: Flyttavle / Tabell)* | Interaktivt **Banekart** (Kartverket gråtone + OpenRailwayMap sporlag) som viser alle 15 beskrevne komponenter med sanntids statusfarge, område-zoom (Område 1–3) og fysisk nærhet på sporet; fokusert beslutningsstripe (*Må tildeles* + *Klar for lukking*), ett-klikks bytte til **Flyttavle** eller **Tabell**, sidestilt detaljvisning med påkrevd **oppdragsbeskrivelse** og bilder/PDF, samt `/web/inspeksjoner` | Lukkede/arkiverte avvik (kun ved aktivt filter), blokkerende modale popups og generisk saksbehandler-tabell som hovedbilde |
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
    DK -.->|"Synlig i fagkø (kategori)"| GEO
    FI -->|"Teknisk tiltak + oppdragsbeskrivelse"| DK
    GEO -->|"Risikovurdering i samme avvik"| FI
    DK -->|"4. Tildeler utbedring med<br/>PÅKREVD oppdragsbeskrivelse"| FT
    FT -->|"5. Dokumenterer utførelse + foto<br/>(Til kontroll)"| KI
    KI -->|"Godkjent dokumentasjon"| DK
    KI -.->|"Mangler → Under utbedring"| FT
    DK -->|"6. Lukker avvik"| LED
    DK -.->|"Sanntidsaggregert (SQL)"| LED
```

### 3.2 Detaljert brukerflyt — Felttekniker (`UJ-01`, Mobil-PWA `/felt/`, v2 — koordinatordrevet fokuskort)

```mermaid
flowchart TD
    Start(["Felttekniker logger inn i /felt/<br/>Fokuskort (WIP = 1 visningsregel):<br/>1) Utbedring (alvorlighet) → 2) Inspeksjon (Pågår/dato)"]) --> Type{"Type aktivt oppdrag?"}

    Type -->|"INSPEKSJONSOPPDRAG"| Insp["Fokuskort: Komponentkode, sted,<br/>oppdragsbeskrivelse + evt. dokumenter"]
    Insp --> Funn{"Avvik oppdaget på<br/>komponenten?"}
    Funn -->|"Nei"| Fullfor["Fullfør inspeksjon →<br/>neste oppdrag i køen overtar fokus"]
    Funn -->|"Ja — Meld avvik"| Skjema["Komponent låst til oppdraget<br/>+ eksakt duplikatvarsel + foto/PDF<br/>→ POST /api/avvik → tilbake til inspeksjon"]
    Skjema --> Fullfor

    Type -->|"UTBEDRINGSOPPDRAG"| StatusSjekk{"Status = Tildelt?"}
    StatusSjekk -->|"Ja"| StartUtb["Trykk 'Start utbedring'<br/>(Tildelt → Under utbedring)"]
    StartUtb --> Utb
    StatusSjekk -->|"Allerede Under utbedring"| Utb["Fokuskort: Komponentkode,<br/>påkrevd oppdragsbeskrivelse +<br/>vedlagte bilder/PDF rett på kortet"]
    Utb --> Dok["Last opp dokumentasjonsbilde/PDF +<br/>registrer 'Utført arbeid' → 'Til kontroll'"]
    Dok --> Neste["Neste oppdrag i køen overtar fokus"]

    Start -.->|"Sammenleggbar (ved blokkering)"| Ko["Neste i køen (N)<br/>(bytt fokus hvis aktivt oppdrag er blokkert)"]
    Start -.->|"Sekundær fane"| Komp["Komponentregister<br/>(kun beskrevet komponent →<br/>eksakt duplikatsjekk → meld avvik)"]
```

### 3.3 Detaljert brukerflyt — Kontor, Fag og Ledelse (`UJ-02`–`UJ-06`, Web `/web/`, v2 — Flyttavle & fokuserte køer)

```mermaid
flowchart TD
    Login(["Innlogging i /web/login"]) --> Rolle{"Brukerens rolle?"}

    Rolle -->|"Ledelse (UJ-06)<br/>[Bekreftet møte 2]"| Dash["Rutes direkte til /web/ledelse<br/>4 KPI-kort · 12-mnd sesong × fag · Område 1–3 · 5-stegs flyt"]
    Dash -.->|"Valgfri lesenedboring"| Lese["Skrivebeskyttet tabell<br/>(?vis=alle / ?omrade=id)"]

    Rolle -->|"Driftskoordinator (UJ-02)<br/>[Full oversikt · Ansvarlig for køen]"| Board["Flyttavle (5 aktive kolonner: antall + eldste alder)<br/>↔ Sorterbar tabell (inkl. lukkede) + Sidestilt detaljpanel"]
    Board --> InspView["/web/inspeksjoner<br/>Opprett & følg opp beskrevne inspeksjonsoppdrag"]
    Board --> Tildel["Prioriter · last opp PDF/foto ·<br/>skriv/godkjenn påkrevd oppdragsbeskrivelse<br/>→ tildel ansvarlig"]
    Tildel --> ValBesk{"Gyldig Tildeling<br/>(Felttekniker krever Oppdragsbeskrivelse)?"}
    ValBesk -->|"Nei"| Avvis["Avvises av domenetype Tildeling (400)<br/>Aldri ubeskrevet oppdrag"]
    ValBesk -->|"Ja"| LagreTildel["Tildelt → vises på Fokuskort i felt<br/>+ logget i uforanderlig historikk"]
    Board --> Lukk["Kort i Til kontroll med merke<br/>'✓ Godkjent av kvalitet' → Lukk avvik"]

    Rolle -->|"Feltingeniør (UJ-03)<br/>[Teknisk løsning]"| Tech["Teknisk fagkø + sidestilt detaljpanel<br/>Skriver Teknisk tiltak, Oppdragsbeskrivelse & laster opp PDF/tegning"]
    Rolle -->|"Geolog (UJ-04)<br/>[Grunnforhold & ras]"| Geo["Geologisk fagkø (kategori: Grunnforhold og ras)<br/>Ser feltbilder, skriver Geologisk risiko i samme avvik"]
    Geo -.->|"Innspill i samme avvik"| Tech
    Tech -.->|"Klar for utsendelse (kun Koordinator tildeler)"| Board

    Rolle -->|"Kvalitetsingeniør (UJ-05)<br/>[Sikkert utledet]"| Kval["Kontrollkø (status: Til kontroll)<br/>Verifiserer oppdragsbeskrivelse, bilder/PDF, vurderinger & historikk"]
    Kval --> Kont{"Dokumentasjon ok?"}
    Kont -->|"Ja"| Godk["Registrer 'Kvalitetskontroll'<br/>→ viser merket '✓ Godkjent av kvalitet' på Flyttavla"]
    Kont -->|"Nei"| Retur["Returner til 'Under utbedring'<br/>med begrunnelse i historikk"]
```

### 3.4 Rollesikkerhet: Hva vi vet sikkert vs. hva vi bevisst ikke gjetter

| Rolle | Bekreftet grunnlag | Bevisst enkelhet (ingen spekulasjon) |
| :--- | :--- | :--- |
| **Felttekniker (`UJ-01`)** | Møte 1 + 2: beskrevet system, komponenter, bilder/PDF, aldri ubeskrevet oppdrag | Koordinatordrevet `WIP = 1` fokuskort; ingen tunge sjekklister eller frie dashboards |
| **Driftskoordinator (`UJ-02`)** | Møte 1 + 2: full oversikt, sender folk dit de trengs, beskriver oppdrag, lukker | Lean flyttavle ↔ tabell + sidestilt panel + `/web/inspeksjoner`; konfigurerbar RBAC |
| **Feltingeniør (`UJ-03`)** | Vedlegg + Møte 1: tekniske tiltak i felt og vurdering i samme avvik | Kan skrive teknisk `Oppdragsbeskrivelse`, laste opp PDF/bilder og bestille inspeksjoner; koordinator eier WIP-utsendelsen |
| **Geolog (`UJ-04`)** | Vedlegg + Møte 1: vurderer grunnforhold, rasfare og stabilitet i samme avvik | Fokusert fagkø (*Grunnforhold og ras*) + feltbilder/PDF + `Geologisk risiko`; ingen spekulative spesialskjemaer |
| **Kvalitetsingeniør (`UJ-05`)** | Vedlegg + Møte 1: kontrollerer dokumentasjon og tiltak før lukking | Fokusert kontrollkø (*Til kontroll*) med komplett kjede (vedlegg + vurderinger + historikk) + godkjenn/retur |
| **Ledelse (`UJ-06`)** | Møte 1 + **godkjent i Møte 2** | Beholder godkjent `/web/ledelse` med 12-mnd sesong × fagkategori og skrivebeskyttet nedboring |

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
  2. **Utsendelse av inspeksjonsoppdrag:** Oppretter nytt inspeksjonsoppdrag knyttet til en konkret komponent med tydelig tittel, planlagt dato, ansvarlig og påkrevd beskrivelse.
  3. **Tildeling av utbedringsoppdrag:** Før Kari kan tildele et avvik til en felttekniker, skriver hun en tydelig **oppdragsbeskrivelse** (og laster eventuelt opp teknisk tegning/PDF eller bilde). Forsøk på tildeling uten beskrivelse blokkeres på serversiden (`400 Bad Request`).
  4. **Lukking og arkivering:** Lukker avvik etter kvalitetskontroll eller myk-arkiverer feilregistreringer med bevart historikk.

### `UJ-03` — Feltingeniør: Teknisk analyse, oppdragsbeskrivelse og vedlegg på enkeltavvik
- **Kravsporing:** `BR-4`, `BR-5`, `BR-6`, `END-01`, `END-03`, `FR-5`, `FR-6`, `FR-7`, `FR-11`, `FR-13`, `BH-03`
- **Brukerreise:** Lander i fokusert teknisk arbeidsliste, vurderer avviket på komponenten, laster opp tekniske dokumenter/tegninger (PDF/bilde), dokumenterer `Teknisk tiltak` og kan skrive/spisse selve **oppdragsbeskrivelsen** som felttekniker skal utføre. **Driftskoordinator** har alene ansvaret for utsendelse av både inspeksjons- og utbedringsoppdrag (slik at kapasitet og **WIP = 1 i felt** ikke brytes av konkurrerende bestillinger — konfigurerbart via sentral RBAC).

### `UJ-04` — Geolog: Geologisk risikovurdering på tvers av områder
- **Kravsporing:** `BR-2`, `BR-5`, `END-01`, `FR-5`, `FR-6`, `FR-7`, `FR-11`, `BH-03`
- **Brukerreise:** Lander i geologisk fagkø (*Grunnforhold og ras*), åpner avvik på konkret komponent (f.eks. skjæring/skråning), inspiserer opplastede feltbilder og legger inn `Geologisk risiko` (evt. med geologisk rapport-PDF).

### `UJ-05` — Kvalitetsingeniør: Dokumentasjonskontroll inkl. vedlegg før lukking
- **Kravsporing:** `BR-5`, `BR-6`, `END-01`, `FR-5`, `FR-6`, `FR-7`, `FR-8`, `FR-11`, `BH-04`
- **Brukerreise:** Lander direkte i kontrollkøen (*Til kontroll*), verifiserer hele kjeden (oppdragsbeskrivelse, faglige vurderinger, opplastede bilder/PDF-dokumenter og uforanderlig historikk), og godkjenner eller sender tilbake til `Under utbedring`.

### `UJ-06` — Ledelse: Styringsoversikt, sesong × fagkategori og områdebelastning
- **Kravsporing:** `BR-7`, `FR-8`, `BH-05` *(godkjent uten endringer i oppfølgingsmøte 2)*
- **Brukerreise:** Lander direkte på `/web/ledelse` med 4 sammenlignbare KPI-kort, interaktiv 12-måneders sesong × fagkategori-graf, klikkbar områdebelastning (Område 1–3), 5-stegs åpent statusløp og skrivebeskyttet nedboring.
