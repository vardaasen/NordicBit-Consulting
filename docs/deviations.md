# Avviks- og risikologg (AVV)

Logger prosessavvik, begrensninger og tekniske eller fremdriftsmessige risikopunkter fortløpende, slik at vurderinger og avbøtende tiltak er transparente gjennom hele prosjektet.

| ID | Dato | Kategori | Status | Kort beskrivelse |
| :--- | :--- | :--- | :--- | :--- |
| AVV-001 | 2026-11-30 | Risiko / Omfang | Aktiv / overvåkes | Stram tidsramme (3,5 utviklingsdager inkl. varslet endringsbestilling onsdag); krever tydelig MoSCoW-prioritering og tidlig MVP. |
| AVV-002 | 2026-11-30 | Sikkerhet / Data | Aktiv / håndtert | Bane NOR er samfunnskritisk infrastruktur; alle data i løsning, database og skjermbilder må være 100 % fiktive. |
| AVV-003 | 2026-11-30 | Organisering | Aktiv / håndtert | Prosjektet gjennomføres individuelt (solo) i stedet for gruppe på 2–4 personer; krever stram MoSCoW-prioritering og enkel, fokusert arkitektur. |
| AVV-004 | 2026-11-30 | Fremdrift | Aktiv / håndtert | Kundemøte 1 flyttet fra mandag 30.11 til tirsdag 01.12; utviklingsvinduet mot oppfølgingsmøte onsdag blir kortere. |
| AVV-005 | 2026-12-02 | Domene / Innsikt | Aktiv / håndtert | Kundemøte 1 ble holdt med ledelse uten felttekniker til stede; detaljert lokasjonsstruktur i felt er en dokumentert antakelse inntil brukertest med feltpersonell. |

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

## AVV-005: Manglende feltinnsikt — kundemøte 1 kun gjennomført med ledelse
- **Kontekst:** I kundemøte 1 deltok representanter fra ledelsen, som selv påpekte begrenset detaljinnsikt i den daglige feltpraksisen ved sporet (hvordan lokasjoner, strekninger og anleggsobjekter faktisk navngis under rapportering).
- **Tiltak:**
  1. Unngå å gjette et strengt, låst anleggsregister i v1 som kan blokkere feltteknikere i praksis.
  2. Bruke «myk struktur» i v1: faste valg for `Område 1–3` og `Kategori`, kombinert med `Sted`-felt som foreslår kjente steder i valgt område (`stederPerOmrade`), men tillater fri tekst ved nye lokasjoner — pluss live visning av både mulige duplikater og relaterte åpne avvik på samme sted.
  3. Løfte konkret avklaringsspørsmål i oppfølgingsmøtet onsdag om eksisterende lokasjonskodeverk / anleggsregister og behov for brukertest med felttekniker i v2.
- **Konsekvens:** Lav risiko for å bygge feil domeneantakelser inn i datamodellen, samtidig som datakvalitet og duplikatsjekk styrkes umiddelbart.
