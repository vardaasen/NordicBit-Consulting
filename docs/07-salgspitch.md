# Salgspitch og demonstrasjonsmanus — RailTrack

**Konsulentselskap:** NordicBit Consulting  
**Kunde:** Bane NOR *(fiktiv driftsavdeling — 45 ansatte i Område 1, 2 og 3)*  
**Løsning:** **RailTrack** — Digitalt system for teknisk avvikshåndtering  
**Varighet:** 15 minutter *(ca. 6 min presentasjon + 7 min live demonstrasjon + 2 min avslutning/spørsmål)*  
**Språkstil:** Rent, kundenært forretningsspråk — **ingen interne prosjektkoder** på lysbildene *(for intern sporbarhet mellom kundebehov, krav og tester, se [`docs/00b-begreps-og-kodekart.md`](./00b-begreps-og-kodekart.md)).*

---

## Del 01 · Introduksjon *(1 min)*

**Hovedbudskap på lysbilde:**
- **NordicBit Consulting** leverer **RailTrack** — én samlet plattform for teknisk avvikshåndtering i Bane NORs driftsavdeling.
- Kobler sammen **alle 45 ansatte på tvers av Område 1, 2 og 3** og **6 samarbeidende roller** mot én felles database — fra feltteknikeren ute i sporet til driftskoordinator, fagspesialister og ledelse.
- Bygget stegvis gjennom to kundemøter, slik at løsningen speiler faktisk arbeidshverdag og er klar for videreutvikling etter uke 49.

**Talepunkt:**
> «God dag! Vi er NordicBit Consulting, og i dag viser vi hvordan RailTrack erstatter fragmenterte kanaler med én trygg, oversiktlig og sporbar arbeidsflyt for teknisk avvikshåndtering i Bane NOR.»

---

## Del 02 · Kundens utfordring *(1,5 min)*

**Hovedbudskap på lysbilde (innsikt fra kundemøtene):**
1. **Fragmentert flyt:** Avvik meldes og følges opp via e-post, telefon, papir og lokale skjemaer.
2. **Dobbeltarbeid og manglende kontekst:** Samme feil på en sporveksel eller et signalskap meldes flere ganger, og feltteknikeren må bruke tid på å lete etter informasjon.
3. **Siloer mellom fag og områder:** Feltingeniør, geolog og kvalitetsingeniør jobber på ulike flater — viktig fagkunnskap og bilder går tapt mellom overleveringer.
4. **Svak sporbarhet og manglende styringsbilde:** Vanskelig å se hvem som har ansvar akkurat nå, hvor lenge kritiske avvik har ligget åpne, og hvordan sesongtopper (vinter-is, vårsmelting/ras, sommervarme, høststorm) treffer de tre driftsområdene.

**Hvem som berøres:** Felttekniker i sporet, driftskoordinator i sentral styring, feltingeniør, geolog, kvalitetsingeniør og driftsledelsen.

---

## Del 03 · Løsningsforslag *(2 min)*

**Hovedbudskap på lysbilde — én plattform, tilpasset hver rolle:**

| Rolle | Primær arbeidsflate | Hva RailTrack gir i hverdagen |
| :--- | :--- | :--- |
| **Felttekniker** | **Mobil-PWA (`/felt/`)** | Starter rett på **ett aktivt oppdrag av gangen** (*Fokuskort*), tydelig oppdragsbeskrivelse, **kompakt kart (OpenStreetMap) med km-posisjon og 1-klikks navigasjon**, bilder/PDF rett på kortet og låst avviksinnmelding direkte fra tildelt inspeksjonsoppdrag med umiddelbart duplikatvarsel. |
| **Driftskoordinator** | **Web — Banekart (`/web/`)** | Interaktivt **Banekart** (OpenStreetMap som standard + Kartverket Topografisk/Gråtone NLOD i lagvelger) med tydelige **områdegrenser for Område 1–3** og alle 15 beskrevne anleggskomponenter, fargekodet etter verste åpne avvik og `!`-merke for utildelte, med **Hurtigtildeling + 3-stegs instruksjonsveileder**, 1-klikks inspeksjonsutsendelse, live driftsmodell-velger og veksling til **Flyttavle** og **Tabell**. |
| **Feltingeniør & Geolog** | **Web — Fagkø (`/web/`)** | Går rett til åpne fagavvik (f.eks. *Grunnforhold og ras* for geolog), skriver faglige vurderinger og teknisk oppdragsbeskrivelse på samme avvik — null duplikate skjemaer. |
| **Kvalitetsingeniør** | **Web — Kontrollkø (`/web/`)** | Ser avvik som venter på godkjenning, sjekker før-/etter-bilder og målinger, godkjenner med tydelig merke (*«✓ Godkjent av kvalitet»*) eller returnerer til felt. |
| **Ledelse** | **Web — Situasjonsbilde (`/web/ledelse`)** | **Koblet Banekart**, **horisontalt arbeidsflyt-veikart** (progresjon, flaskehals og gjennomsnittlig liggetid mot behandlingstid), **Områdefordeling (Område 1–3)**, **3×3 risikomatrise** (Konsekvens × Sannsynlighet) og interaktiv 12-måneders sesonggraf — aggregert uten individmåling. |

**Direkte svar på tilbakemeldingene fra onsdagens oppfølgingsmøte:**
- **Bilder og PDF-dokumenter:** Trygg opplasting og visning på både mobil og web.
- **Fullstendig beskrevet anleggsregister:** Alle avvik kobles til en konkret anleggskomponent (f.eks. `SPV-104`, `BRU-318`, `KL-309`) — ingen frihånds-stedsnavn, og presis duplikatkontroll på komponenten.
- **Beskrevne oppdrag:** Feltteknikeren sendes aldri ut uten en tydelig skriftlig oppdragsbeskrivelse — enten som planlagt inspeksjon eller utbedringsoppdrag.
- **Konfigurerbar ansvarsdeling:** Dersom Bane NOR senere ønsker å skifte mellom *Koordinatorstyrt drift* (anbefalt standard) og *Utvidet feltingeniør-fullmakt* (der feltingeniør også kan tildele og lukke direkte), kan hele ansvarsmodellen byttes med én enkelt innstilling — uten omskriving av kode.

---

## Del 04 · Live demonstrasjon *(6–7 min)*

**Fiktivt, sammenhengende scenario (Område 1 & 2 — 100 % syntetiske data):**  
*Fra inspeksjonsoppdrag i sporet → avvik med bilde → koordinator-triage og tverrfaglig vurdering → utført utbedring → kvalitetskontroll og lukking → ledelsesbilde.*

### Steg-for-steg kjøreplan (passord for alle demokontoer: `railtrack2026`)

1. **Felttekniker på mobil (`/felt/` — `felttekniker@railtrack.example`):** *(1,5 min)*
   - Vis at Henrik lander rett på **Aktivt oppdrag** (koordinatorstyrt Fokuskort — ett fokus av gangen, ingen støy) med **kompakt minikart (OpenStreetMap), km-posisjon og «Åpne i kart ↗»** rett på oppdragskortet.
   - Vis sammenleggbar **Neste i køen** og bytt evt. til et aktivt inspeksjonsoppdrag (f.eks. `SPV-104`).
   - Klikk **«+ Meld avvik på SPV-104»**: vis at område, fagkategori og sted arves automatisk fra komponenten, at **duplikatvarselet** slår ut umiddelbart på komponenten, åpne **3×3 Risikomatrise**, og legg ved et syntetisk bilde/PDF. Send inn og vis at appen tar teknikeren rett tilbake til inspeksjonskortet.
2. **Driftskoordinator på web (`/web/` — `koordinator@railtrack.example`):** *(2 min)*
   - Vis den nye **Bane NOR driftsportalen** på innlogging (splittet profil med skjult demokonto-velger) og logg inn rett på **Banekartet** over Norge (OpenStreetMap som standard + Kartverket NLOD i lagvelger, med tydelige områdegrenser for Område 1–3).
   - Vis at alle **15 beskrevne komponenter** ligger plottet langs Område 1 (Øst), Område 2 (Sør-Vest/Fjell) og Område 3 (Nord) med fargekodet status (grønne friske komponenter, pulserende røde kritiske avvik, gule `!`-merker for utildelte avvik i alle 3 områder, blå prikk for aktivt inspeksjonsoppdrag).
   - Klikk **«! Må tildeles»** eller en utildelt markør → vis **Hurtigtildeling** øverst i sidepanelet (null scrolling) med **3-stegs kvalitetsdiagram (`Handling → Komponent → Dokumentasjon`)** og 1-klikks malknapper — prøv å tildele uten instruksjon for å vise innebygd forretningsvern, fyll deretter ut og tildel.
   - Vis med ett klikk at **Flyttavle** (med *«✓ Godkjent av kvalitet»*-merket) og **Tabell** ligger rett ved siden av **Banekart**, 1-klikks **«+ Send på inspeksjon»**, og **Driftsmodell (live)**-velgeren i sidemenyen (bytt fra *Koordinatorstyrt* til *Feltingeniør utvidet* uten omstart!).
3. **Tverrfaglig samarbeid — Geolog & Kvalitetsingeniør (`/web/`):** *(1,5 min)*
   - Logg inn som **Geolog** (`geolog@railtrack.example`): vis at geologen lander rett i geologisk fagkø (*Grunnforhold og ras*), legger inn en geologisk risikovurdering på samme avvik, og har begrenset tilgang (kan ikke tildele eller sende til kontroll).
   - Logg inn som **Kvalitetsingeniør** (`kvalitet@railtrack.example`): vis kontrollkøen (*Til kontroll*), åpne før-/etter-bilde, og legg inn godkjenning (*Kvalitetskontroll*).
4. **Fullført utbedring & Ledelsens situasjonsbilde (`/web/ledelse` — `ledelse@railtrack.example`):** *(1,5 min)*
   - Vis at Felttekniker på mobil har **«Start utbedring» → «Dokumenter utført og send til kontroll»**, og at Driftskoordinator deretter ser *«✓ Godkjent av kvalitet»* og lukker avviket med komplett, uforanderlig endringshistorikk.
   - Logg inn som **Ledelse** (`ledelse@railtrack.example`): vis at ledelsen går rett til **Situasjonsbildet** med 4 kontekst-KPI-er, **koblet Banekart + Områdefordeling (Område 1–3)** (klikk på f.eks. *Område 2* i diagrammet eller kartet og se at kart, søyler og 5-stegs arbeidsflyt oppdateres synkront!), samt interaktiv **12-måneders sesonggraf fordelt på fagområde** (klikk på *Spor* eller *Grunnforhold og ras* for å isolere sesongtoppene).

> **Sikkerhetsdemonstrasjon (30 sek ved spørsmål):** Vis hvordan Ledelse kun har lesetilgang og ikke kan opprette/redigere avvik, og hvordan uautoriserte handlinger alltid stoppes på tjeneren.

---

## Del 05 · Teknisk løsning *(2 min)*

**Hovedbudskap på lysbilde — solid, vedlikeholdbar og skalerbar arkitektur:**
- **Felles backend og REST API:** Både webapplikasjonen (**Vaadin 25**) og mobilapplikasjonen (**Mobil-PWA**) snakker mot samme **Java 25 / Spring Boot 4**-tjener og samme **PostgreSQL 17**-database. Én kilde til sannhet.
- **Normalisert relasjonsdatabase (9 tabeller i 3. normalform):** Egen komponenttabell, inspeksjonsoppdrag, binære vedlegg bak utbyttbar lagringsport (klar for skylagring som S3/Azure Blob), samt **databasetrigger som gjør endringshistorikken fysisk uforanderlig** (verken endring eller sletting tillates — avvik arkiveres mykt).
- **Domenebasert kodebase og sikkerhet fra dag én:**
  - Kode organisert etter forretningsområder (*avvik, inspeksjon, komponent, vedlegg, bruker, statistikk*), med streng validering ved systemgrensen.
  - Passord hashet med BCrypt, sesjonsrotasjon ved innlogging, parameterisert SQL mot SQL-injeksjon, filsignaturkontroll (*magic bytes*) og MIME-hviteliste på opplastede bilder/PDF-er, samt automatisk sikkerhetsskanning (**Trivy, Semgrep og Gitleaks**) i GitHub Actions på hver endring.
  - **20 automatiserte tester** (raske domenetester + ende-til-ende tester mot ekte PostgreSQL 17 i container, inkludert begge ansvarsmodellene) som verifiserer forretningsregler, roller og sikkerhet.
- **Universell utforming:** Bane NORs fargeprofil som utgangspunkt (hovedprofil og badges ≥ 4,5:1), tydelige symboler (`■ ▲ ◆ ●`) i tillegg til farge på alvorlighetsgrad og semantiske skjemaer; kjente UU-forbedringspunkter i sekundære graf-/veikart-elementer er dokumentert i [`docs/06-testdokumentasjon.md`](./06-testdokumentasjon.md).

---

## Del 06 · Kundeverdi *(1,5 min)*

**Dokumenterbare gevinster (uten udokumenterte løfter):**
- **Mindre dobbeltarbeid:** Eksakt duplikatkontroll på hver komponent hindrer at samme feil meldes og behandles flere ganger.
- **Høyere presisjon i felt:** Feltteknikeren møter ett tydelig beskrevet oppdrag av gangen med bilder og historikk rett i hånden — færre bomturer og telefonavklaringer.
- **Sømløst tverrfaglig samarbeid:** Driftskoordinator, feltingeniør, geolog og kvalitetsingeniør deler én samlet avviks- og vurderingstråd på tvers av Område 1, 2 og 3.
- **Full revisjonssporbarhet:** Hver statusendring, tildeling, fagvurdering og bildeopplasting logges automatisk med tidspunkt og person i uforanderlig historikk.
- **Bedre beslutningsgrunnlag for ledelse:** 12-måneders sesongprofil per fagområde gjør det mulig å planlegge bemanning og forebyggende vedlikehold før vinter- og vårtoppene — uten overvåking av enkeltansatte.

---

## Del 07 · Avslutning og veien videre *(1 min)*

**Hva som er ferdig og fungerer i dag:**
- Komplett web- og mobilapplikasjon mot felles API og PostgreSQL 17-database.
- Alle 6 roller, 3 driftsområder, 15 anleggskomponenter, bilder/PDF, beskrevne inspeksjons- og utbedringsoppdrag, Flyttavle, Fokuskort, uforanderlig historikk, ledelsesoversikt og 20 automatiserte tester.

**Mulig videreutvikling etter samlingsuke 49 (`FR-12`):**
1. **Avklare endelig driftsmodell med Bane NORs linjeledelse:** Velge mellom *Koordinatorstyrt drift* (standard) eller *Utvidet feltingeniør-fullmakt* — allerede klargjort via konfigurasjon.
2. **Offline-støtte ved manglende mobildekning:** Lokal mellomlagring og synkronisering på mobil ved arbeid i tunnel og fjellstrøk.
3. **Ekstern autentisering, fillagring og anleggsregister:** Koble løsningen til virksomhetens eksisterende innlogging, eventuelt flytte vedlegg bak `VedleggLagring`-porten og synkronisere mot eksisterende anleggsregister.
4. **Automatiske varsler:** Varsling ved kritiske avvik som blir stående utildelt.

**Avslutningsreplikk:**
> «RailTrack er ikke bare en skisse — det er en testet, sikker og tilpasningsdyktig grunnmur som allerede støtter hele arbeidsflyten i Bane NORs driftsavdeling. Vi åpner gjerne for spørsmål!»

---

## Spørsmål og svar (talepunkter ved faglige spørsmål)

- *«Hva hvis feltingeniøren hos oss også skal kunne tildele oppdrag direkte?»* → Bygget inn som konfigurerbar driftsmodell (`RAILTRACK_DRIFTSMODELL=FELTINGENIOR_UTVIDET`, `EnumMap`-matrise i `TilgangsKontroll`) og verifisert med integrasjonstester i begge varianter (`TC-18`, `TC-21`).
- *«Hva skjer hvis en felttekniker står ved et sperret spor og må ta neste oppdrag?»* → *WIP = 1* er en visningsregel som fjerner støy, ikke en tvangstrøye — teknikeren åpner *Neste i køen* og bytter aktivt kort med ett trykk.
- *«Hvordan sikrer dere at bilder ikke blir en sikkerhetsrisiko?»* → Autentisert nedlasting, MIME-hviteliste, filsignaturkontroll (*magic bytes*), 5 MB-grense, sanitert filnavn og `X-Content-Type-Options: nosniff`.
- *«Hvordan skiller dere objektivt mellom Kritisk, Høy, Middels og Lav?»* → Alle alvorlighetsgrader er forankret i en felles **3×3 risikomatrise** (*Konsekvens for sikkerhet/togdrift × Sannsynlighet*) ved innmelding, prioritering og i ledelsesoversikten.
- *«Hvorfor bygget dere både prototype og ren v2?»* → Prototypen (`prototype-v1.2`) lot oss validere krav og endringer raskt med kunden; v2 løftet arkitekturen med ren domenemodell, konfigurerbar driftsmodell og enklere arbeidsflater — samtidig som prototypen lå trygt som sikkerhetsnett.

---

## Del B · Kravoppfyllelse, testbevis og gjenstående risiko *(etter Fagskolens Salgspitchmal s. 5–7)*

### Kravoppfyllelse og dokumentasjon (MoSCoW)

| Kravområde | Prioritet | Status | Testbevis / demonstrasjon | Begrensning før eventuell produksjon |
| :--- | :---: | :---: | :--- | :--- |
| Registrering av avvik på beskrevet anleggskomponent + duplikatkontroll (`FR-1`, `FR-3`, `END-02`) | **Must** | Oppfylt | `TC-03`, `TC-05`, `TC-15` (PASS) · vises i `/felt/` på `SPV-104` | 15 syntetiske komponenter; ekstern register-synk er avgrenset (`FR-12`) |
| Rolle- og tilgangsstyring for alle 6 roller, søk/filter + IDOR-vern (`FR-2`, `NFR-1`, `NFR-2`) | **Must** | Oppfylt | `TC-01`, `TC-02`, `TC-04`, `TC-06`, `TC-13`, `TC-20`, `TC-21` (PASS) | Syntetiske demokontoer lokalt (ingen ekstern SSO) |
| Beskrevne inspeksjons- og utbedringsoppdrag (`FR-4`, `FR-13`, `END-03`) | **Must** | Oppfylt | `TC-16`, `TC-18` (PASS) · sperre vises live i Hurtigtildeling | Automatisk varsling er avgrenset (`FR-12`) |
| Bilde- og PDF-vedlegg med sikker filkontroll (`FR-11`, `END-01`, `NFR-2`) | **Must** | Oppfylt | `TC-14`, `TC-17` (PASS) · MIME + magic bytes + `nosniff` | Lagret i PostgreSQL bak `VedleggLagring`-port |
| Tverrfaglig samarbeid, livssyklus, arkivering og uforanderlig historikk (`FR-5`, `FR-6`, `FR-7`, `FR-10`, `NFR-3`) | **Must / Should** | Oppfylt | `TC-07`, `TC-08`, `TC-09`, `TC-12`, `TC-19` (PASS) · PostgreSQL-trigger | Krever ekstern backup-/arkivpolicy i drift |
| Ledelsesoversikt (12-mnd sesonggraf, Banekart) og Mobil-PWA (`FR-8`, `FR-9`) | **Must** | Oppfylt | `TC-10`, `TC-11`, `TC-13`, `TC-15` (PASS) · OpenStreetMap + Kartverket | Krever nettilgang for eksterne kartfliser |
| Design og universell utforming (`NFR-5`) | **Must** | Delvis oppfylt | Bane NOR-hovedprofil og badges ≥ 4,5:1 + symboler (`■ ▲ ◆ ●`) | 5 sekundære kontrastavvik og 3 klikkbare `Div`-er dokumentert i `06-testdokumentasjon.md` |
| Ekstern integrasjon, varsling og offline-synk (`FR-12`) | **Won't** | Avgrenset | Service Worker (`sw.js` v11) kun for app-skall | Bevisst avgrenset til videreutvikling etter uke 49 |

### Gjenstående sikkerhetsrisiko og begrensninger før produksjonssetting

1. **Identitet og innlogging:** Syntetiske demokontoer med lokalt demopassord erstattes av virksomhetens egen autentisering ved eventuell produksjonssetting.
2. **Transport og lagring:** Lokal HTTP (`localhost:8080`) erstattes av HTTPS/TLS, og vedleggslagring kan ved behov flyttes fra PostgreSQL til ekstern objektlagring bak `VedleggLagring`-porten.
3. **API-herding:** CSRF-beskyttelse og rate-limiting herdes ytterligere dersom eksterne tredjeparts-klienter kobles til `/api/*` utover Vaadin og Mobil-PWA på samme opprinnelse.
4. **Offline-støtte:** Mobil-PWA mellomlagrer app-skallet via Service Worker, men mangler lokal køing og synkronisering ved frakobling.

### Skille mellom dokumenterte resultater og forventet kundeverdi

- **Dokumentert og verifisert i dag:** 20/20 beståtte automatiserte tester mot PostgreSQL 17, 0 høye/kritiske Trivy-CVE-er, 0 Semgrep-funn, 0 Gitleaks-lekkasjer, fysisk uforanderlig endringshistorikk i databasen, serverside sperre mot ubeskrevne feltoppdrag og eksakt duplikatkontroll på beskrevet komponent.
- **Forventet effekt i operativ drift:** Redusert dobbeltarbeid i innmelding, færre bomturer i felt og mer treffsikker sesong- og bemanningsplanlegging på tvers av Område 1, 2 og 3.
