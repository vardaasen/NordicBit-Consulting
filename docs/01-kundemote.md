# Kundemøte 1: Behovskartlegging — Bane NOR (RailTrack)

**Oppdragsgiver:** Bane NOR *(fiktiv driftsavdeling, 45 ansatte fordelt på 3 geografiske områder)*  
**Konsulentselskap:** NordicBit Consulting  
**Deltakere (konsulent):** Willads Storm-Ritter  
**Deltakere (kunde):** *(Navn og rolle fylles ut ved møtestart)*  
**Dato:** 1. desember 2026 *(flyttet fra 30. november — se `AVV-004`)*  
**Planlagt varighet:** 10–15 minutter  
**Status:** Forberedt og kvalitetssikret (Checkpoint 1) — klar for gjennomføring

---

## 1. Mål og prinsipper for møtet

- **Hovedmål:** Forstå driftsavdelingens faktiske arbeidsflyt, smertepunkter, roller, datakrav og prioriteringer *før* vi designer løsningen.
- **Ikke selg ferdig løsning:** Vi møter med åpne, målrettede spørsmål — ikke ferdig datamodell eller låste skjermbilder.
- **Aktiv lytting:** Still oppfølgingsspørsmål når kunden nevner flaskehalser, spesialtilfeller eller usikkerhet (*«Kan du gi et eksempel på når det går galt i dag?»*, *«Hvem må varsles da?»*).
- **Verifiser forståelsen:** Oppsummer de viktigste behovene og topp 3 prioriteringer før vi avslutter møtet.

---

## 2. Kjøreplan (15 min / hurtigvariant 10 min)

| 15 min | 10 min | Fase | Formål og stikkord |
| :--- | :--- | :--- | :--- |
| **00–01 min** | **00–01 min** | **1. Introduksjon** | Presenter NordicBit Consulting, deltaker(e) og hensikten med møtet (forstå behov før løsning). |
| **01–05 min** | **01–03 min** | **2. Behovskartlegging** | Dagens arbeidsprosess fra feil oppdages i felt til lukking. Største tidstyver og risikoer. |
| **05–09 min** | **03–06 min** | **3. Avklaring** | Roller/tilganger, data/status/historikk/eskalering, arbeidsforhold i felt, nøkkeltall og sikkerhet. |
| **09–12 min** | **06–08 min** | **4. Prioritering** | Avklar topp 3 behov i første versjon (MoSCoW) og forventninger til demo onsdag/torsdag. |
| **12–14 min** | **08–09 min** | **5. Oppsummering** | Gjenta hovedfunn og prioriteringer med egne ord og få bekreftelse fra kunden. |
| **14–15 min** | **09–10 min** | **6. Avslutning** | Avtal veien videre: kravspesifikasjon og første demo i oppfølgingsmøtet onsdag 2. desember. |

---

## 3. Åpne domeneantakelser vi skal avklare i møtet

*(I tråd med kundemøtemalen: skill tydelig mellom våre foreløpige antakelser og det kunden faktisk bekrefter.)*

| ID | Foreløpig antakelse (må verifiseres) | Hva svaret avgjør i design/datamodell |
| :--- | :--- | :--- |
| **D1** | Dobbeltregistrering oppstår fordi feltteknikere ikke ser eksisterende åpne avvik på samme lokasjon. | Om feltteknikere bør se åpne avvik i området, ikke bare egne. |
| **D2** | De tre områdene har faste lokasjoner/strekninger, ikke bare fritekst. | Egen normalisert `Lokasjon`-tabell med fremmednøkkel til `Område`. |
| **D3** | Tre adskilte roller: *Felttekniker* (melde/oppdatere), *Driftskoordinator* (prioritere/fordele), *Leder* (oversikt/rapporter). | Eksakte tilgangsregler (RBAC) på hvert API-endepunkt. |
| **D4** | Avvik følger en enkel statusflyt (f.eks. Ny → Under arbeid → Lukket) med fast prioritet og kategori. | Tillatte statusoverganger, `CHECK`-regler og evt. gjenåpning. |
| **D5** | Endringer på status, prioritet og ansvarlig må logges uforanderlig i historikk, og kritiske/forsinkede avvik kan eskaleres. | Egen `Historikk`-tabell (1:N) + regler for sletting/arkivering og frister. |
| **D6** | Feltteknikere trenger rask mobilregistrering (evt. med varsling ved dårlig dekning); leder trenger 2–3 nøkkeltall per område/prioritet. | Skillet mellom mobil- og webflyt samt SQL-aggregeringer. |

---

## 4. Kort åpning (sjekk at vi har forstått situasjonen riktig)

> *«Hei og takk for at dere tar dere tid. Jeg heter Willads og representerer NordicBit Consulting. Slik vi har forstått utgangspunktet, har driftsavdelingen deres 45 ansatte fordelt på tre geografiske områder, og i dag håndteres tekniske avvik med regneark, e-post og manuell kommunikasjon. Det skaper utfordringer med dobbeltregistrering, manglende oversikt over prioriterte avvik, uklar ansvarsfordeling, manglende historikk og tidkrevende rapportering. Stemmer dette bildet, eller er det noe dere vil nyansere?»*

---

## 5. Spørsmålsguide (tilpasset Bane NOR)

Spørsmål merket **`[MÅ]`** dekker kjernebehovene dersom møtet varer 10 minutter. Bruk øvrige spørsmål og oppfølgingsspørsmål ut fra svarene kunden gir — unngå å foreslå løsningen i selve spørsmålet.

### A. Dagens prosess og største smertepunkter
1. **`[MÅ]`** *Kan dere beskrive kort hva som skjer i dag fra en medarbeider oppdager et teknisk avvik ute i felt til det er utbedret og avsluttet?*
2. **`[MÅ]`** *Hvilken av dagens utfordringer koster dere mest tid eller gir størst driftsrisiko i dag?*
   - *Oppfølging:* Hvordan oppdager og håndterer dere i dag at samme avvik blir meldt inn flere ganger?

### B. Brukere, roller og tilgangsstyring
3. **`[MÅ]`** *Hvem er involvert i prosessen fra et avvik oppdages til det er lukket og rapportert, og hva skal de ulike rollene kunne gjøre — og ikke gjøre?*
   - *Oppfølging (hvis kunden bekrefter felttekniker, driftskoordinator og leder):* Skal en felttekniker se og kunne registrere avvik på tvers av alle tre områder (f.eks. ved midlertidig bistand og for å unngå dobbeltregistrering), eller kun innenfor eget område?
   - *Oppfølging:* Hvem har ansvar for å sette prioritet, tildele ansvarlig og godkjenne at et avvik kan lukkes?

### C. Data, statusflyt, historikk og eskalering
4. **`[MÅ]`** *Hvilke opplysninger må alltid registreres ved et nytt teknisk avvik, og hvordan kategoriserer, prioriterer og følger dere status på avvik i dag?*
   - *Oppfølging:* Hvordan registrerer dere lokasjon innenfor de tre områdene i dag (faste lokasjoner/strekninger eller fritekst)?
   - *Oppfølging:* Hva skjer hvis et lukket avvik viser seg å ikke være løst — skal det kunne gjenåpnes, eller registreres på nytt?
5. *Hva skjer i dag når et avvik er kritisk for sikkerhet eller drift, eller blir liggende for lenge uten oppfølging? Finnes det faste frister eller eskaleringsrutiner, og hvem skal varsles?*
6. *Når status, prioritet eller ansvarlig endres underveis — hvilken historikk trenger dere å kunne spore i ettertid?*

### D. Arbeidssituasjon i felt vs. kontor og rapportering
7. *Hvordan er arbeidshverdagen for dem som registrerer avvik ute langs sporet (f.eks. tidspress, behov for enkel registrering, dokumentasjon/bilder eller varierende mobildekning i tunneler og fjellstrekninger)?*
8. *Hvilke oversikter, søke-/filtreringsbehov og nøkkeltall trenger driftskoordinator og leder for å styre ressursene og rapportere fremdrift?*

### E. Sikkerhet og personvern
9. **`[MÅ]`** *Siden Bane NOR forvalter samfunnskritisk infrastruktur: hvilke krav stiller dere til innlogging, tilgangskontroll, sporbarhet og håndtering av opplysninger?*
   - *Oppfølging:* Hvem skal eventuelt kunne slette eller arkivere et avvik, og hva må alltid bevares av hensyn til sporbarhet?

### F. Prioritering og forventninger til leveransen
10. **`[MÅ]`** *Hvis første versjon av RailTrack bare skal løse tre ting skikkelig godt til demonstrasjonen på torsdag, hvilke tre gir størst verdi for dere?*
    - *Oppfølging:* Hva forventer dere å se allerede i oppfølgingsmøtet på onsdag, og hva vil gjøre dere trygge på å velge vår løsning på torsdag?

---

## 6. Møtenotater og referat (fylles ut under / rett etter møtet)

> **Sporbarhet:** Skill tydelig mellom **hva kunden faktisk sa** og **egne forslag/antakelser**.

### Behovskartlegging (speiler kundemøtemalen Del B)
- **Dagens prosess og utfordringer (`D1`):** *(fylles ut)*
- **Mål, brukergrupper og roller (`D3`):** *(fylles ut)*
- **Viktigste funksjoner & topp 3 prioriteringer:** *(fylles ut)*
- **Data, lokasjoner, status, prioritet, historikk og eskalering (`D2`, `D4`, `D5`):** *(fylles ut)*
- **Tekniske rammer, feltbruk (dekning/enkelhet) og nøkkeltall (`D6`):** *(fylles ut)*
- **Sikkerhet, personvern og sletting/arkivering:** *(fylles ut)*

### Beslutninger, avgrensninger og uavklarte spørsmål
| Avklaring | Beslutning / notat |
| :--- | :--- |
| **Beslutninger og avgrensninger** | *(fylles ut)* |
| **Uavklarte spørsmål / risiko** | *(fylles ut)* |
| **Forventninger til oppfølgingsmøtet (ons 2.12)** | *(fylles ut)* |

---

## 7. Utledede forretningsbehov (`BR-*`)

*Fylles ut umiddelbart etter kundemøte 1 og brukes som sporbarhetsgrunnlag for `docs/02-kravspesifikasjon.md`. Kildekolonnen skal inneholde konkret sitat eller henvisning til referatet over.*

| ID | Forretningsbehov | Kilde / sitat fra kundemøtet | Foreløpig MoSCoW |
| :--- | :--- | :--- | :--- |
| **BR-1** | *(Utledes etter kundemøte 1)* | | |
