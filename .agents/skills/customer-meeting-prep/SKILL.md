---
name: customer-meeting-prep
description: >-
  Forbered, gjennomfør og etterarbeid kundemøter og oppfølgingsmøter for
  NordicBit Consulting (RailTrack / Bane NOR). Brukes før kundemøte 1 og
  oppfølgingsmøte onsdag for å kvalitetssikre kjøreplan, åpne spørsmål,
  domeneforståelse, samt etter møtet for å utlede sporbare BR-* og END-*.
---

# Kundemøteforberedelse og behovskartlegging

Sikrer profesjonell konsulentopptreden i kundedialogen: vi møter forberedt med skarpe, åpne spørsmål og går ut av møtet med verifiserte, sporbare kundebehov (`BR-*`) eller endringsbestillinger (`END-*`).

## Grunnregler før møtet

1. **Grunnfest i eksisterende dokumenter:** Les `CONTEXT.md`, `docs/00-prosjektorganisering.md`, `docs/decisions.md` og `docs/deviations.md` før spørsmål skrives eller revideres.
2. **Ikke selg ferdig løsning i møte 1:** Unngå ledende tekniske spørsmål (*«Vil dere ha FastAPI og React?»* eller *«Skal vi bruke 5 tabeller?»*). Spør om forretningsproblem, arbeidsflyt, roller, datakrav, risiko og prioritering.
3. **Respekter tidsrammen (10–15 minutter):**
   - Maks **8–10 prioriterte kjernespørsmål** gruppert i temaer, med korte oppfølgingsspørsmål i bakhånd.
   - Kjøreplanen skal dekke alle 6 faser: *Introduksjon → Behovskartlegging → Avklaring → Prioritering → Oppsummering → Avslutning*.
4. **Sjekk mot samtlige undersøkelsesområder:** Kontroller at spørsmålsguiden dekker:
   - Dagens arbeidsprosess og største flaskehalser
   - Brukergrupper, roller og tilgangsgrenser (felt vs. administrasjon vs. ledelse)
   - Obligatoriske opplysninger, statusflyt, prioritering og historikk/sporbarhet
   - Presentasjon, søk/filtrering, rapporter og nøkkeltall for ledelsen
   - Informasjonssikkerhet, personvern og sletting/arkivering
   - Prioritering (hva som er viktigst i v1 / MoSCoW) og forventninger til demo onsdag/torsdag
5. **Terminologi- og kanttilfellesjekk:** Kjør spørsmålsguiden mot `CONTEXT.md` (ingen `_Avoid_`-ord) og sjekk om kritiske domene-tvetydigheter (dobbeltregistrering, tilgang på tvers av områder, sletting vs. historikk, eskalering) er dekket av åpne oppfølgingsspørsmål.

## Etterarbeid umiddelbart etter møtet

1. **Dokumenter referat** i `docs/01-kundemote.md` (eller `docs/05-oppfolgingsmote.md` for møte 2) uten å dikte opp svar kunden ikke ga. Eventuelle uavklarte punkter merkes tydelig som **antakelse** og logges i `docs/deviations.md`.
2. **Utled sporbare behov (`BR-*`) / endringer (`END-*`):** Hvert behov skal ha:
   - Fast ID (`BR-1`, `BR-2`, ... eller `END-1`, ...)
   - Presis beskrivelse i domenespråket (`CONTEXT.md`)
   - Direkte kilde/sitat fra kundemøtet
   - Foreløpig MoSCoW-prioritet
3. **Synkroniser `CONTEXT.md` og `docs/progress.md`:** Juster domeneordlisten hvis kunden brukte andre termer eller presiserte roller/statuser, og logg gjennomført møte i `docs/progress.md`.
