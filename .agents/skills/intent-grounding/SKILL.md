---
name: intent-grounding
description: >-
  Grunnfest hver endring i RailTracks domenespråk, arkitekturbeslutninger,
  avvikslogg og kravspesifikasjon før koding, og stopp fikse-løkker. Brukes ved
  starten av enhver funksjonell endring, feilretting eller arkitekturendring, og
  alltid når samme fil eller symptom har blitt rettet mer enn én gang.
---

# Intent Grounding — RailTrack (Bane NOR)

Feilen denne skillen hindrer: å behandle hvert symptom som en ny feil, stable midlertidige workarounds og miste samsvaret med prosjektets egne beslutninger og domenemodell.

Regel: **ingen kode før en kort grunnfestingsnotis.** Dokumentert intensjon slår tilfeldig kode. Når de er uenige, er avviket funnet.

## 1. Last intensjonen (les, ikke skumles)

| Kilde | Hva den gir |
| :--- | :--- |
| `CONTEXT.md` | Kanonisk domenespråk. Bruk begrepene; unngå `_Avoid_`. |
| `docs/decisions.md` | `ADR-*`: gjeldende arkitektur- og prosessbeslutninger. |
| `docs/deviations.md` | `AVV-*`: kjente risikoer, begrensninger og bevisste avvik. |
| `docs/02-kravspesifikasjon.md` | `FR-*` / `NFR-*` og akseptansekriterier (når opprettet). |
| `docs/02b-brukerreiser.md` | Ledende use-cases (`UC-*`) og brukerflytdiagrammer (`UJ-*`). Påkrevd før UI-endringer. |
| `AGENTS.md` & `docs/progress.md` | Prosessregler, sporbarhets-ID-er og Hasse-avhengigheter (sjekk at underliggende designnode er ferdig). |

## 2. Kort grunnfestingsnotis (før kodeendring)

1. **Intensjon:** Hvilket systemlag (`database`, `backend`, `web`, `app`) og hvilke krav (`FR-*`/`NFR-*`/`END-*`) berøres? Hvilke begreper fra `CONTEXT.md` gjelder?
2. **Begrensninger:** Hvilke `ADR-*` og `AVV-*` setter rammer?
3. **Samsvar:** Stemmer eksisterende kode og skjema med dem? Sjekk faktiske filer, ikke hukommelsen.
4. **Historikk:** Sjekk `git log --oneline -10 -- <filer>` ved feilretting.
5. **Plan:** Konkret endring og hvorfor den hører hjemme på valgt seam.
6. **Motbevis:** Hva ville vist at vi behandler et symptom i stedet for rotårsaken?

Ved konflikt mot en `ADR-*` eller `BR-*` — eller dersom en påkrevd designnode i Hasse-diagrammet / et brukerflytdiagram mangler før UI-koding: **stopp og ferdigstill diagram og beslutning før implementasjon.**

## 3. Løkkedetektor

Stopp og revurder rotårsaken dersom:
- dette er andre eller senere fiks for samme feil/fil,
- fiksen **skrur av** validering, tilgangskontroll eller feilhåndtering,
- fiksen dupliserer forretningslogikk i både web og app i stedet for å legge den i backend/API eller databasen,
- fiksen omgår relasjonsintegritet (f.eks. manglende fremmednøkler eller overskriving av historikk).

## 4. Etter endringen
Oppdater `docs/decisions.md` ved nytt arkitekturvalg, `docs/deviations.md` ved nytt avvik/risiko, `docs/ki-logg.md` ved vesentlig KI-støtte og `docs/progress.md` ved nådd milepæl.
