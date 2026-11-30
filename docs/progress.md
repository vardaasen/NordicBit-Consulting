# Fremdrifts- og arbeidslogg

Sporer leveransen for **NordicBit Consulting — RailTrack (Bane NOR)** løpende mot prosjektleveransene (oppgave side 35), tekniske minimumskrav (side 16) og vurderingsgrunnlaget (side 38).

---

## Statusoversikt mot prosjektleveranser

| Leveranse (oppgave side 35) | Innhold | Plassering | Status |
| :--- | :--- | :--- | :--- |
| Prosjektdokumentasjon | Organisering, ansvarsfordeling, fremdrift, rutiner | `docs/00-prosjektorganisering.md`, `docs/progress.md` | Etablert |
| Kundedokumentasjon | Spørsmålsguide + referat fra kundemøte 1 og 2 | `docs/01-kundemote.md`, `docs/05-oppfolgingsmote.md` | Klar for møte 1 |
| Kravspesifikasjon | Prioriterte krav (MoSCoW) og akseptansekriterier | `docs/02-kravspesifikasjon.md` | Avventer møte 1 |
| Systemdokumentasjon | Arkitektur, teknologivalg, sikkerhet og UU | `docs/03-systemdokumentasjon.md` | Avventer møte 1 |
| Database | ER-diagram, SQL-skript og fiktive testdata | `database/` | Planlagt |
| API-dokumentasjon | Endepunkter, payloads og feilhåndtering | `docs/04-api-dokumentasjon.md` | Planlagt |
| Kildekode | Backend/API, Web og Mobil/App | `backend/`, `web/`, `app/` | Planlagt |
| Testdokumentasjon | Testtilfeller (`TC-*`), forventet/faktisk resultat | `docs/06-testdokumentasjon.md` | Planlagt |
| README | Installasjon, oppstart, arkitektur- og testguide | `README.md` | Opprettet (grunnstruktur) |
| Presentasjon | Salgspitch og live demonstrasjon (15 min) | `docs/07-salgspitch.*` | Planlagt |

## Statusoversikt mot vurderingsgrunnlag (oppgave side 38)

| Vurderingsområde | Vekt (forslag) | Status |
| :--- | :---: | :--- |
| Webutvikling | 20 % | Ikke påbegynt |
| Apputvikling | 20 % | Ikke påbegynt |
| Datastrukturer og databaser | 20 % | Ikke påbegynt |
| Systemintegrasjon og sikkerhet | 15 % | Ikke påbegynt |
| Kundedialog og prosjektprosess | 10 % | Pågår (organisering + møteforberedelse klar) |
| Testing og dokumentasjon | 10 % | Pågår (rammeverk og logger etablert) |
| Salgspitch og demonstrasjon | 5 % | Ikke påbegynt |

---

## Tidsstemplet arbeidslogg

### 2026-11-30 (Mandag — Samlingsdag 1)
- **11:56** — Gjennomgikk oppgavegrunnlaget i `backlog/Samlingsuke 49 (Prosjektoppgave) PRG2.pdf` og `backlog/Samlingsuke 49 – Programvareutvikling 2.pdf`. Kartla felles tekniske minimumskrav, de tre oppdragsgiverne, ukeplan og vurderingskriterier.
- **12:10** — Besluttet konsulentselskap (**NordicBit Consulting**), valgt oppdragsgiver (**Bane NOR — RailTrack**) og felles GitHub-repository (`https://github.com/vardaasen/NordicBit-Consulting`). Overførte dokumentasjons- og sporbarhetspraksis fra tidligere referanseprosjekt (`../sopra-steria-trening`).
- **12:15** — Etablerte komplett prosjektrammeverk før kundemøte 1:
  - `.gitignore`, `README.md`, `AGENTS.md` og foreløpig domeneordliste i `CONTEXT.md`
  - `docs/00-prosjektorganisering.md` (alle 7 punkter før kundemøtet)
  - `docs/decisions.md` (`ADR-001`, `ADR-002`), `docs/deviations.md` (`AVV-001`, `AVV-002`), `docs/ki-logg.md` (`KI-001`) og `docs/progress.md`
  - `docs/01-kundemote.md` (kjøreplan, introduksjon, skreddersydd spørsmålsguide for Bane NOR og referatmal)
- **12:18** — Avklarte individuell (solo) gjennomføring: oppdaterte rollefordeling og forenklet Kanban-oppsettet til 4 kolonner i `docs/00-prosjektorganisering.md`, og dokumenterte avvik/tiltak i `docs/deviations.md` (`AVV-003`).

---

## Neste steg
1. Initiere lokalt git-repository, koble mot `https://github.com/vardaasen/NordicBit-Consulting`, gjøre første commit og sette opp Kanban-tavle i GitHub Projects.
2. Gjennomføre **Kundemøte 1** (behovskartlegging med Bane NOR) med utgangspunkt i [`docs/01-kundemote.md`](./01-kundemote.md).
3. Dokumentere kundemøtereferat, utlede forretningsbehov (`BR-*`), utarbeide prioritert kravspesifikasjon (`docs/02-kravspesifikasjon.md`), samt foreslå systemarkitektur og foreløpig ER-datamodell.
