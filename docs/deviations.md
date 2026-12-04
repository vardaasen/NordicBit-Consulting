# Avviks- og risikologg (AVV)

Logger prosessavvik, begrensninger og tekniske eller fremdriftsmessige risikopunkter fortløpende, slik at vurderinger og avbøtende tiltak er transparente gjennom hele prosjektet.

| ID | Dato | Kategori | Status | Kort beskrivelse |
| :--- | :--- | :--- | :--- | :--- |
| AVV-001 | 2026-11-30 | Risiko / Omfang | Aktiv / overvåkes | Stram tidsramme i samlingsuke 49 (3,5 utviklingsdager inkl. endringsbestilling onsdag); prosjektet videreføres etter uke 49, så uke 49 leverer en ren, utvidbar v1.2-grunnmur. |
| AVV-002 | 2026-11-30 | Sikkerhet / Data | Aktiv / håndtert | Bane NOR er samfunnskritisk infrastruktur; alle data i løsning, database og skjermbilder må være 100 % fiktive. |
| AVV-003 | 2026-11-30 | Organisering | Aktiv / håndtert | Prosjektet gjennomføres individuelt (solo) i stedet for gruppe på 2–4 personer; krever stram MoSCoW-prioritering og enkel, fokusert arkitektur. |
| AVV-004 | 2026-11-30 | Fremdrift | Aktiv / håndtert | Kundemøte 1 flyttet fra mandag 30.11 til tirsdag 01.12; utviklingsvinduet mot oppfølgingsmøte onsdag blir kortere. |
| AVV-005 | 2026-12-02 | Domene / Innsikt | Lukket (02.12) | Avklart i oppfølgingsmøtet 02.12: hele jernbanesystemet er beskrevet, ingen avvik skjer ad-hoc, og hvert avvik viser alltid til en komponent som inspiseres (`END-02`). Lokasjonsusikkerhet er dermed eliminert. |
| AVV-006 | 2026-12-03 | Arkitektur / Prosess | Aktiv / kontrollert | Kontrollert overgang fra sprint-prototype (`git tag prototype-v1.2` på `main`) til rent v2.0-nybygg på `feat/clean-v2` via Pull Request med GitHub Actions CI/Security (Trivy, Semgrep, Gitleaks). Konsoliderte Flyway-migreringer (`V1`+`V2`) krever ferskt lokalt Docker-volum (`docker compose down -v`). |
| AVV-007 | 2026-12-04 | UX / Demo | Lukket (04.12) | Live-demo UX-funn (engelsk tilgangsfeil, åpen Komponenter-fane for Felttekniker, informasjonsvegg ved tildeling og ustrukturert Ledelsesoversikt) utbedret med `TilgangNektetView` og subtraktiv opprydding. |
| AVV-008 | 2026-12-04 | Kontrollflyt / Agentatferd | Aktiv / oppfølging i `fate-of-man` | To observasjoner for innstramming av `fate`: (1) overivrig agent foreslo nye UI-elementer utover strengt subtraktivt oppdrag, og (2) agenten gjettet hva brukerens kortnotat gjaldt fremfor å spørre. (I tillegg observert: L4-hooks/`fate scan` er ennå Claude-spesifikke på `agy`.) |

---

## AVV-001: Stram tidsramme og forventet endringsbestilling underveis
- **Kontekst:** Prosjektet går fra mandag kl. 10.00 til salgspitch og live demo torsdag ettermiddag, og oppgavebeskrivelsen (side 30) varsler at kunden kan introdusere nye krav eller endrede prioriteringer i oppfølgingsmøtet onsdag 2. desember.
- **Tiltak:**
  1. Bruke MoSCoW-prioritering i kravspesifikasjonen slik at `Must have`-krav leveres som en fungerende vertikal MVP allerede tirsdag.
  2. Holde systemarkitekturen ren og modulær slik at endringer (f.eks. eskalering av kritiske avvik) kan vurderes og innføres kontrollert onsdag.
  3. Prioritere kvalitet, sikkerhet og testing over bredde i funksjonslisten.
- **Konsekvens:** Vi har handlingsrom til å demonstrere profesjonell endringshåndtering uten å kompromittere stabiliteten til torsdagens live-demo.

## AVV-002: Bruk av utelukkende fiktive drifts- og persondata
- **Kontekst:** Virksomheten opererer innen samfunnskritisk sektor. Oppgaven presiserer (side 31) at faktiske driftsdata, interne systemopplysninger eller ekte personopplysninger fra Bane NOR ikke skal benyttes.
- **Tiltak:** Alle brukere, e-postadresser, lokasjoner, strekninger og avvik i seed-data og testtilfeller konstrueres som tydelig fiktive demodata med reserverte RFC 2606-domener (f.eks. `Område Øst/Vest/Nord`, fiktive navn og `@railtrack.example`).
- **Konsekvens:** Null eksponering av reelle virksomhets- eller personopplysninger, samtidig som demonstrasjonen oppleves realistisk.

## AVV-003: Individuell gjennomføring (solo-konsulent)
- **Kontekst:** Oppgavebeskrivelsen (side 2) tar utgangspunkt i grupper på 2–4 personer, men prosjektet gjennomføres individuelt.
- **Tiltak:**
  1. Holde streng MoSCoW-disiplin (`Must have` først) og velge teknologier med lav friksjon og høy forståelse.
  2. Bruke en lettvekts 5-kolonners Kanban-tavle (WIP maks 1–2, inkl. `Review / Verifisering`) med få, vertikale arbeidspakker for å unngå administrativ støy.
  3. Utnytte fordelen ved solo-arbeid: 100 % helhetsforståelse av hele kodebasen, datamodellen og dokumentasjonen til fagsamtalen fredag.
- **Konsekvens:** Scope må holdes stramt og fokusert på høy kvalitet fremfor mange tilleggsfunksjoner, men integrasjon på tvers av lagene går raskere uten koordineringsflaskehalser.

## AVV-004: Kundemøte 1 flyttet fra mandag 30.11 til tirsdag 01.12
- **Kontekst:** Opprinnelig ukeplan la kundemøte 1 til mandag ettermiddag, men møtet er flyttet til tirsdag 1. desember.
- **Tiltak:**
  1. Respektere kundestyrt utvikling (ikke låse kravspesifikasjon eller datamodell før møtet).
  2. Bruke gjenstående tid mandag til kundeuavhengig klargjøring: verifisere lokalt utviklingsmiljø, vurdere teknologialternativer i forkant, og fullføre klargjøring av GitHub-repo og Kanban-tavle.
  3. Gå rett fra kundemøte tirsdag til spiss MoSCoW-kravspesifikasjon, ER-modell og vertikal MVP for demo onsdag.
- **Konsekvens:** Kravspesifikasjon, design og MVP-bygging må gjennomføres tett sammen tirsdag; god forberedelse mandag reduserer oppsettstid til nær null.

## AVV-005: Manglende feltinnsikt — avklart og lukket i oppfølgingsmøte 2 (02.12.2026)
- **Opprinnelig kontekst:** I kundemøte 1 deltok representanter fra ledelsen, og det var uklart hvordan lokasjoner og anleggsobjekter ble navngitt under rapportering i felt (mulig ad-hoc-rapportering i fritekst).
- **Midlertidig tiltak i v1.1:** «Myk struktur» med faste områder/kategorier + forslag på kjente steder (`stederPerOmrade`) i stedet for å gjette et stivt lokasjonsregister.
- **Avklaring i oppfølgingsmøte 2 (02.12.2026):** Kunden bekreftet at **hele systemet er beskrevet**, at **ingen avvik skjer ad-hoc**, at **hvert avvik alltid viser til en konkret komponent som inspiseres**, og at **felttekniker aldri sendes på ubeskrevne oppdrag**. Lokasjon er dermed ikke en usikker fritekstutfordring, men en fast egenskap på komponenten.
- **Konsekvens / lukking:** Lukket gjennom endringsbestillingene `END-02` (normalisert `komponenter`-tabell) og `END-03` (beskrevne inspeksjons- og utbedringsoppdrag) i [`docs/05-oppfolgingsmote.md`](./05-oppfolgingsmote.md) og `ADR-007`.

## AVV-006: Kontrollert skifte fra sprint-prototype (`prototype-v1.2`) til rent nybygg (`feat/clean-v2`)
- **Kontekst:** Sprint-prototypen (`v1.0`–`v1.2`) validerte domenet, SQL-modellen og samtlige kundekrav (`BR-1`–`BR-8`, `END-01`–`END-03`), men samlet typisk prototypegjeld (monolittiske view-/service-klasser og lite stram felt-/koordinatorflyt). Etter at hele domenet og UX-designet ble spisset gjennom `grill-with-docs` og uavhengig designport-triagering (`KI-011`), besluttes det å bygge målarkitekturen rent fra bunnen av i stedet for å lappe på prototypen (`ADR-008`).
- **Avbøtende tiltak:**
  1. `prototype-v1.2` er låst urørt som git-tag på `main` (`655e950`, 15/15 grønne tester) — full demoklar fallback til enhver tid.
  2. Alt v2-arbeid skjer på isolert gren `feat/clean-v2` og flettes inn via Pull Request skannet av **GitHub Actions CI/Security (Maven-tester, Trivy, Semgrep, Gitleaks)** + uavhengig **Checkpoint 4** (`claude`) kun dersom alle 20 tester (`TC-01`–`TC-21`) er grønne.
  3. **Database-migrering (`V1`+`V2`):** Fordi sprint-migreringene `V1`–`V7` ble konsolidert til rene `V1__init_schema.sql` og `V2__seed_data.sql` i v2.0 (ren oppstart på demo/utvikling uten produksjonsdata), må eksisterende lokale Docker-volumer fra v1.2 nullstilles med `docker compose down -v && docker compose up -d` før oppstart.
  4. Kanban-tavle og arbeidslogg skiller tydelig mellom **Fase 1 (Prototype v1.0–v1.2)** og **Fase 2 (Målarkitektur v2.0)**.
- **Konsekvens:** Null nedetids- eller demorisiko, samtidig som levert kodebasen kan løftes til ren domene- og type-drevet kvalitet med kontinuerlig sikkerhetsskanning.

## AVV-007: Live-demo UX-funn og manglende rolletilgangs-feilside (avdekket torsdag 03.12, utbedret 04.12)
- **Kontekst:** Under live-presentasjonen torsdag 03.12 avdekket praktisk bruk fire konkrete UX- og feilhåndteringsmangler:
  1. **Uforståelig utvikler-feilmelding ved rollekonflikt:** Fordi Mobil-PWA (`/felt/`) og Web (`/web/`) deler samme `JSESSIONID`-cookie på `localhost:8080`, utløste direkte navigasjon til `/web/ledelse` som `FELTTEKNIKER` Vaadins engelske utviklerfeil (*«Could not navigate to 'ledelse' — Access is denied by annotations on the view»*) uten handlingsknapper.
  2. **Åpen «Komponenter»-fane og dobbel innramming for Felttekniker (`/felt/`):** Selv om oppdraget skal være låst til tildelt komponent (`END-03`), lå toppfanen «Komponenter» fortsatt åpen og viste både komponentramme og skjema-ramme ved avviksregistrering.
  3. **Informasjonsvegg ved tildeling for Driftskoordinator (`/web/`):** Klikk på `! Må tildeles` lot stort kart, komponent-fokusboks og 7 detaljseksjoner bli stående fremme samtidig, og manglet faglig veiledning mot riktig rolle/faggruppe.
  4. **Manglende beslutningsguide på Ledelsesoversikten (`/web/ledelse`):** Seks visuelle seksjoner lå stablet oppå hverandre uten tydelig handlingsguide øverst.
- **Utbedring (subtraktiv UX-opprydding før endelig innlevering 04.12):**
  1. Ny [`TilgangNektetView.java`](../src/main/java/no/nordicbit/railtrack/web/TilgangNektetView.java) (`HasErrorParameter<AccessDeniedException>`): viser tydelig norsk forklaring på innlogget rolle + 1-klikks **«Logg ut og bytt bruker →»** og **«← Tilbake til din startside»**.
  2. **Låst feltflyt (`/felt/`):** «Komponenter»-fanen skjult helt for `FELTTEKNIKER`; ved funn under inspeksjon skjules både komponent-dropdown og ekstra komponentramme slik at oppdraget er 100 % låst (`sw.js` v10).
  3. **Fokusert tildelingsmodus (`/web/`):** `! Må tildeles` skjuler kart og ekstra komponentramme, kollapser sekundære felter/historikk bak én lukket `Details`, og legger inn **faggruppe-guide** (f.eks. *Grunnforhold og ras → Geolog*) med 1-klikks hurtigvalg.
  4. **Beslutningsguide + faner (`/web/ledelse`):** Toppkort **«Hva bør ledelsen ta stilling til nå?»** (3 datadrevne handlingspunkter) + 3 ryddige faner (*Arbeidsflyt & risikomatrise*, *Banekart & driftsområder*, *Sesong & planlegging*).
- **Læring:** Innføre hard 24-timers kodefrys før demonstrasjoner, fjerne støy fremfor å legge til bokser, og bruke separate nettleservinduer/profiler per rolle i live-demoer.

## AVV-008: Observasjoner for innstramming av `fate` — overivrig agent, gjetting og harness-porter (04.12)
- **Kontekst:** Under Punkt 2 (subtraktiv UX-sluttgjennomgang på `feat/clean-v2`) ble to gjentakende agent-risikoer observert som direkte innspill til videre utvikling av `fate-of-man`:
  1. **Overivrig agent utover oppdrag (*scope creep*):** Selv når oppdraget var eksplisitt *subtraktivt* (fjerne støy), foreslo agenten nytt UI-kort (`lagHurtigKvalitetsKort`) i stedet for å holde seg strengt til fjerning og forenkling.
  2. **Gjetting fremfor avklaring:** Da brukeren ba om notat om *«mulig avvik i fate-funksjon»*, gjettet agenten at det gjaldt en tidligere observasjon (Claude-spesifikke L4-hooks/`fate scan`) i stedet for å stille ett kort avklaringsspørsmål først.
  3. **Tilleggsobservasjon (verktøy):** `fate` sine L4-hooks og `fate scan` gjenkjenner ennå kun Claude Code (`.claude/`), ikke `agy` (`hooks.json` / `.agents/skills/`).
- **Avbøtende tiltak:**
  1. I RailTrack: strengt subtraktiv linje i gjenstående steg (`Steg 2.4`), null gjetting ved uklare formuleringer, og fullføre RailTrack-leveransen før oppfølging i `fate-of-man`.
  2. I `fate-of-man` (etter RailTrack): stramme inn kontrollflyten med eksplisitt anti-gjetting- og oppdragsavgrensningsregel (ikke foreslå tillegg ved subtraktive oppdrag; spør ved tvetydighet) samt agent-agnostiske harde porter (`fate guard`).
- **Konsekvens:** Ærlig sporbarhet på prosessavvik og konkret, empirisk grunnlag for neste iterasjon av `fate-of-man`.
