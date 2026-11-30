# Kundemøte 1: Behovskartlegging — Bane NOR (RailTrack)

**Oppdragsgiver:** Bane NOR *(fiktiv driftsavdeling, 45 ansatte fordelt på 3 geografiske områder)*  
**Konsulentselskap:** NordicBit Consulting  
**Deltakere (konsulent):** Willads Storm-Ritter  
**Dato:** 30. november 2026  
**Planlagt varighet:** 10–15 minutter  
**Status:** Forberedt — klar for gjennomføring

---

## 1. Mål og prinsipper for møtet

- **Hovedmål:** Forstå driftsavdelingens faktiske arbeidsflyt, smertepunkter, roller, datakrav og prioriteringer *før* vi designer løsningen.
- **Ikke selg ferdig løsning:** Vi møter med åpne, målrettede spørsmål — ikke ferdig datamodell eller låste skjermbilder.
- **Aktiv lytting:** Still oppfølgingsspørsmål når kunden nevner flaskehalser, spesialtilfeller eller usikkerhet (*«Kan du gi et eksempel på når det går galt i dag?»*, *«Hvem må godkjenne det?»*).
- **Verifiser forståelsen:** Oppsummer de viktigste behovene og topp 3 prioriteringer før vi avslutter møtet.

---

## 2. Kjøreplan (15 minutter)

| Tid | Fase | Formål og stikkord |
| :--- | :--- | :--- |
| **00–01 min** | **1. Introduksjon** | Presenter NordicBit Consulting, deltaker(e) og hensikten med møtet (forstå behov før vi foreslår løsning). |
| **01–05 min** | **2. Behovskartlegging** | Dagens arbeidsprosess fra feil oppdages i felt til lukking. Hvor oppstår dobbeltregistrering, forsinkelser og manglende historikk? |
| **05–09 min** | **3. Avklaring (roller, data, sikkerhet)** | Brukergrupper og tilganger, hva som må registreres på et avvik, behov i felt vs. kontor, rapporter/nøkkeltall og sikkerhetskrav. |
| **09–12 min** | **4. Prioritering** | Avklar hva som gir størst verdi i første versjon (MoSCoW) og hva som bevisst kan vente. Avklar forventninger til demo. |
| **12–14 min** | **5. Oppsummering** | Gjenta hovedfunn og prioriteringer med egne ord og få bekreftelse fra kunden. |
| **14–15 min** | **6. Avslutning** | Avtal veien videre: utarbeidelse av kravspesifikasjon og første demo i oppfølgingsmøtet onsdag 2. desember. |

---

## 3. Kort åpning (sjekk at vi har forstått situasjonen riktig)

> *«Hei og takk for at dere tar dere tid. Jeg representerer NordicBit Consulting. Slik vi har forstått utgangspunktet, har driftsavdelingen deres 45 ansatte fordelt på tre geografiske områder, og i dag håndteres tekniske avvik med regneark, e-post og manuell kommunikasjon. Det skaper utfordringer med dobbeltregistrering, manglende oversikt over prioriterte avvik, uklar ansvarsfordeling, manglende historikk og tidkrevende rapportering. Stemmer dette bildet, eller er det noe dere vil nyansere?»*

---

## 4. Spørsmålsguide (tilpasset Bane NOR)

Spørsmålene er gruppert etter tema. Bruk **kjernespørsmålene** først, og bruk **oppfølgingsspørsmålene** ved behov slik at samtalen flyter naturlig innenfor 10–15 minutter.

### A. Dagens prosess og største smertepunkter
1. **Kjernespørsmål:** *Kan dere beskrive kort hva som skjer i dag fra en felttekniker oppdager et teknisk avvik ute på linjen til avviket er utbedret og avsluttet?*
2. **Kjernespørsmål:** *Hvilken av dagens utfordringer (dobbeltregistrering, manglende oversikt, ansvarsfordeling, historikk, rapportering eller flyt mellom felt og kontor) koster dere mest tid eller gir størst risiko i dag?*
   - *Oppfølging:* Hvordan oppdager dere i dag hvis samme avvik blir meldt inn to ganger?

### B. Brukere, roller og tilgangsstyring
3. **Kjernespørsmål:** *Vi ser tre naturlige brukergrupper: felttekniker, driftskoordinator og leder. Stemmer det med organiseringen deres, og hva skal hver rolle ha lov til å gjøre — og ikke gjøre?*
   - *Oppfølging:* Skal en felttekniker kun se egne/eget områdes avvik, eller alle avvik for å unngå dobbeltregistrering?
   - *Oppfølging:* Hvem har lov til å endre prioritet, tildele ansvarlig, lukke eller eventuelt slette et avvik?

### C. Data, statusflyt og historikk
4. **Kjernespørsmål:** *Hvilke opplysninger må alltid registreres når et teknisk avvik meldes inn, og hvilke statuser og prioritetsnivåer bruker dere (f.eks. Ny, Under arbeid, Løst/Lukket — Lav til Kritisk)?*
5. **Kjernespørsmål:** *Når et avvik endrer status, prioritet eller ansvarlig — hva slags historikk trenger dere å kunne spore i ettertid?*
   - *Oppfølging:* Trenger dere faste avvikskategorier (f.eks. signal, spor, kontaktledning, sikkerhet) og en fast liste over lokasjoner innenfor de tre områdene?

### D. Bruk i felt vs. kontor og rapportering til ledelse
6. **Kjernespørsmål:** *Hvordan jobber feltteknikerne ute — hva er viktigst for at de faktisk skal ta i bruk mobilløsningen i en travel hverdag?*
7. **Kjernespørsmål:** *Hvilke oversikter, søke-/filtreringsmuligheter og nøkkeltall trenger driftskoordinator og leder (f.eks. antall åpne/kritiske avvik per område, statusfordeling, tidsbruk)?*

### E. Sikkerhet og personvern
8. **Kjernespørsmål:** *Siden Bane NOR forvalter samfunnskritisk infrastruktur: hvilke krav stiller dere til innlogging, tilgangskontroll, sporbarhet og behandling av opplysninger i denne løsningen?*
   - *Oppfølging:* Skal avvik noen gang slettes permanent, eller bør kun driftskoordinator/leder kunne slette/arkivere av hensyn til sporbarhet?

### F. Prioritering og forventninger til leveransen
9. **Kjernespørsmål:** *Hvis første versjon av RailTrack bare skal løse tre ting skikkelig godt ved demonstrasjonen på torsdag, hvilke tre funksjoner gir størst verdi for dere?*
10. **Kjernespørsmål:** *Hva forventer dere å se allerede i oppfølgingsmøtet på onsdag, og hva vil gjøre dere trygge på å velge vår løsning i presentasjonen på torsdag?*

---

## 5. Møtenotater og referat (fylles ut under / rett etter møtet)

> **Rånotater:** Lagres også i `backlog/log-kundemote-1.txt` ved behov.

### Hovedfunn per tema
- **Dagens prosess og største smertepunkter:** *(fylles ut)*
- **Brukergrupper, roller og tilganger:** *(fylles ut)*
- **Obligatoriske datafelter, kategorier, statuser og prioriteter:** *(fylles ut)*
- **Krav til historikk og sporbarhet:** *(fylles ut)*
- **Feltbruk (mobil) vs. administrasjon (web):** *(fylles ut)*
- **Rapporter og nøkkeltall for ledelse:** *(fylles ut)*
- **Sikkerhet og personvern:** *(fylles ut)*
- **Kundens topp-prioriteringer (MoSCoW-innspill):** *(fylles ut)*
- **Forventninger til onsdag (oppfølging) og torsdag (demo/salgspitch):** *(fylles ut)*

### Avtalte neste steg
- *(Bekreftet tidspunkt for oppfølgingsmøte onsdag 2. desember og hva som skal demonstreres.)*

---

## 6. Utledede forretningsbehov (`BR-*`)

*Fylles ut umiddelbart etter kundemøte 1 og brukes som sporbarhetsgrunnlag for `docs/02-kravspesifikasjon.md`.*

| ID | Forretningsbehov | Kilde i kundemøtet | Foreløpig MoSCoW |
| :--- | :--- | :--- | :--- |
| **BR-1** | *(Utledes etter kundemøte 1)* | | |
