---
name: two-axis-review
description: >-
  Revider endringer eller dokumenter langs to uavhengige akser: Standarder
  (AGENTS.md, CONTEXT.md, ADR/AVV, sikkerhet, code smells) og Krav/Spec
  (BR-*, FR-*/NFR-*, END-*, TC-*, leveransekrav). Brukes ved sjekkpunkter før
  kundemøte, etter MVP, etter endringshåndtering og før endelig leveranse.
---

# Two-Axis Review — RailTrack (Bane NOR)

Revider dokumentasjon, arkitektur eller kodeendringer (f.eks. `git diff <base>...HEAD`) langs **to adskilte akser**, helst med uavhengige skrivebeskyttede revisorer slik at vurderingen ikke farges av implementasjonshistorikken:

1. **Akse 1 — Standarder:** Følger leveransen repoets dokumenterte regler, domenespråk, beslutninger, sikkerhetskrav og kodekvalitet?
2. **Akse 2 — Krav og spesifikasjon:** Dekker leveransen faktisk kundens behov, oppgavens krav og akseptansekriterier uten hull eller uønsket scope creep?

Presenter funnene side om side under `## Standarder` og `## Krav / Spec` uten å skjule eller slå sammen funn.

## Kilder for Akse 1 (Standarder)
- `AGENTS.md` (norsk bokmål, sporbarhets-ID-er, kundestyrt utvikling, løpende logging)
- `CONTEXT.md` (kanoniske domenebegreper — flagg enhver bruk av `_Avoid_`-termer i docs/UI/kode)
- `docs/decisions.md` (`ADR-*` — brudd på akseptert ADR er et hardt avvik)
- `docs/deviations.md` (`AVV-*`) og `docs/ki-logg.md` (`KI-*`)
- Sikkerhetskrav: 100 % fiktive data, ingen hemmeligheter/lokale stier, validering, rollebasert tilgangsstyring, parameteriserte SQL-spørringer, trygg feilhåndtering
- Kodekvalitet (skjønnsmessige *code smells*): *Mysterious Name*, *Duplicated Code*, *Feature Envy*, *Data Clumps*, *Primitive Obsession*, *Repeated Switches*, *Shotgun Surgery*, *Divergent Change*, *Speculative Generality*.

## Kilder for Akse 2 (Krav / Spec)
- `docs/00-prosjektorganisering.md` (etableringskrav før kundemøte)
- `docs/01-kundemote.md` (`BR-*` og møteforberedelse/referat)
- `docs/02-kravspesifikasjon.md` (`FR-*`, `NFR-*`, MoSCoW, akseptansekriterier)
- `docs/02b-brukerreiser.md` (`UC-*`, `UJ-*` — kontroller at UI faktisk støtter brukerreisene fremfor rå databasevisninger, og at diagrammer oppdateres før/samtidig med UI-kode)
- `docs/05-oppfolgingsmote.md` (`END-*` og konsekvensanalyse)
- `docs/06-testdokumentasjon.md` (`TC-*` og verifiserte resultater)

## Kjøremåte (multiagent / kryssmodell)
- **Internt (rask sjekk):** Kjør to parallelle skrivebeskyttede subagenter — én per akse — med maks ~400 ord per akse.
- **Kryssmodell (anbefalt ved sjekkpunkter):** Kjør en uavhengig skrivebeskyttet CLI-agent med **null delt samtalehistorikk** for å unngå *alignment bias*, for eksempel:
  - Claude Code: `claude -p --allowedTools Read Glob Grep -- "<revisjonsoppdrag>"`
  - GitHub Copilot CLI: `copilot -p "<revisjonsoppdrag>"` *(kun leseoppdrag)*
- Loggfør hvert formelt sjekkpunkt (dato, agent/modell, konklusjon og rettede funn) i `docs/progress.md` og `docs/ki-logg.md`.

## Utdataformat
- `## Standarder` — (a) Harde brudd med fil- og linjereferanse, (b) Skjønnsmessige forbedringspunkter.
- `## Krav / Spec` — (a) Manglende/delvise krav, (b) Uønsket scope creep eller for tidlig løsningslåsing, (c) Uklarheter eller tvetydigheter.
- Avslutt med én samlet dom (`PASS`, `PASS WITH MINOR FIXES` eller `NEEDS REVISION`) og antall funn per akse.
