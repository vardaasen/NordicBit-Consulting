---
name: codebase-design
description: >-
  Felles vokabular og prinsipper for å designe dype moduler med smale
  grensesnitt, tydelige seams og høy testbarhet. Brukes ved arkitekturdesign,
  API-utforming, refaktorering og valg av test-seam.
---

# Codebase Design — Dype moduler og seams

Design **dype moduler**: mye forretningslogikk bak et lite, tydelig grensesnitt, plassert ved en ren seam som både klienter (web/app) og tester bruker.

## Vokabular (bruk presist)
- **Module:** Enhver enhet med et grensesnitt og en implementasjon (funksjon, klasse, pakke eller lagoverspennende snitt). _Unngå_: vag bruk av «component» eller «service».
- **Interface:** Alt en kaller må vite for å bruke modulen riktig — signatur, invarianter, feilmoduser, rekkefølgekrav og forutsetninger.
- **Implementation:** Innholdet bak grensesnittet.
- **Depth:** Hvor mye atferd en kaller eller test får per enhet grensesnitt den må forholde seg til. En dyp modul har et lite grensesnitt og rik implementasjon; en grunn (*shallow*) modul er bare gjennomstrømning.
- **Seam:** Stedet der grensesnittet lever, hvor atferd kan testes eller byttes ut uten å endre koden på stedet.
- **Adapter:** Konkret implementasjon som oppfyller et grensesnitt ved en seam (f.eks. relasjonsdatabase-adapter).
- **Leverage & Locality:** Endringer, validering, tilgangskontroll og historikklogging konsentreres på ett sted fremfor å spres på tvers av web og mobil.

## Kjerneprinsipper for RailTrack
1. **Én felles sannhet bak REST API-et:** Forretningsregler (validering, rollebasert tilgangskontroll, statusoverganger og automatisk historikkføring) lever i backend/domenekjernen — ikke duplisert i `web/` og `app/`.
2. **Slettetesten:** Hvis sletting av en modul får kompleksitet til å forsvinne, var den unødvendig gjennomstrømning. Hvis kompleksitet dukker opp igjen på tvers av kallere, tjener den sin plass.
3. **Grensesnittet er testflaten:** Kallere (web, app) og tester krysser samme seam.
4. **Én adapter = hypotetisk seam; to adaptere = reell seam:** Ikke innfør abstraksjoner før noe faktisk varierer.
5. **Testbar utforming:**
   - Injiser avhengigheter (f.eks. databaseforbindelse/konfigurasjon) i stedet for å hardkode globale tilstander.
   - Returner eksplisitte resultater og tydelige feilkoder uten å lekke sensitive detaljer.
   - Hold grensesnittflaten liten og konsistent med `CONTEXT.md`.
