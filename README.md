# NordicBit Consulting — RailTrack (Bane NOR)

**Konsulentselskap:** NordicBit Consulting  
**Oppdragsgiver:** Bane NOR *(fiktivt kundeoppdrag — driftsavdeling, 45 ansatte på 3 geografiske områder)*  
**Løsning:** **RailTrack** — Digitalt system for teknisk avvikshåndtering  
**Fag:** Programvareutvikling 2 — Samlingsuke 49 (30. november – 4. desember 2026), Fagskolen i Viken  
**Repository:** [github.com/vardaasen/NordicBit-Consulting](https://github.com/vardaasen/NordicBit-Consulting)

> **Merk om data:** Alle data, brukere, lokasjoner og avvik i dette prosjektet er 100 % fiktive og brukes kun til utdannings- og demonstrasjonsformål.

---

## Prosjektstatus

Prosjektet er i **Fase 0–1 (Prosjektorganisering og forberedelse til kundemøte 1)**.  
Teknologivalg, kravspesifikasjon og datamodell låses etter behovskartlegging med kunden mandag 30. november 2026.

Se [`docs/progress.md`](./docs/progress.md) for fortløpende tidsstemplet arbeidslogg og status mot alle leveransekrav.

---

## Leveranseoversikt

Strukturen i repositoriet speiler de ti leveransepunktene i oppgavebeskrivelsen:

| Leveranse | Plassering | Status |
| :--- | :--- | :--- |
| Prosjektdokumentasjon (organisering, roller, fremdrift) | [`docs/00-prosjektorganisering.md`](./docs/00-prosjektorganisering.md) & [`docs/progress.md`](./docs/progress.md) | Etablert |
| Kundedokumentasjon (referat, Hasse-diagram & `BR-*`) | [`docs/01-kundemote.md`](./docs/01-kundemote.md) | Møte 1 ferdig |
| Kravspesifikasjon (MoSCoW, `FR`/`NFR` & `BH-*`) | [`docs/02-kravspesifikasjon.md`](./docs/02-kravspesifikasjon.md) | Ferdig (v1.0) |
| Systemdokumentasjon (arkitektur, ER-modell, RBAC, UU) | [`docs/03-systemdokumentasjon.md`](./docs/03-systemdokumentasjon.md) | Ferdig (v1.0) |
| API-dokumentasjon (endepunkter & feilhåndtering) | `docs/04-api-dokumentasjon.md` *(opprettes ved API-design)* | Planlagt |
| Oppfølgingsmøte & endringshåndtering | `docs/05-oppfolgingsmote.md` *(opprettes onsdag 2. des.)* | Planlagt |
| Testdokumentasjon (testtilfeller & resultater) | `docs/06-testdokumentasjon.md` *(opprettes ved utvikling/test)* | Planlagt |
| Database (ER-diagram, SQL-skript, fiktive testdata) | `database/` *(opprettes ved systemdesign)* | Planlagt |
| Kildekode (Backend/API, Web, Mobil/App) | `backend/`, `web/`, `app/` *(opprettes ved utvikling)* | Planlagt |
| Presentasjon (Salgspitch & live demo) | `docs/07-salgspitch.*` *(opprettes torsdag 3. des.)* | Planlagt |

### Støttedokumenter, agentisk metode og sporbarhetslogger
- [`AGENTS.md`](./AGENTS.md) — Prosessregler og sporbarhetsstandard (`BR`, `FR/NFR`, `END`, `TC`, `ADR`, `AVV`, `KI`)
- [`CONTEXT.md`](./CONTEXT.md) — Domeneordliste for RailTrack / Bane NOR
- [`docs/agentisk-metode.md`](./docs/agentisk-metode.md) & [`.agents/skills/`](./.agents/skills/) — Agentisk arbeidsmetode, portable skills og kryssmodell-kvalitetssikring (`agy`, `claude`, `copilot`)
- [`docs/decisions.md`](./docs/decisions.md) — Arkitektur- og prosessbeslutninger (`ADR-*`)
- [`docs/deviations.md`](./docs/deviations.md) — Avviks- og risikologg (`AVV-*`)
- [`docs/ki-logg.md`](./docs/ki-logg.md) — Dokumentert bruk av kunstig intelligens (`KI-*`)
- [`docs/refleksjonslogg.md`](./docs/refleksjonslogg.md) — Kort individuell refleksjon etter fagskolens mal (Dokument 3/05)

---

## Installasjon og oppstart

*Fylles inn så snart teknologistakk og systemarkitektur er besluttet etter kundemøte 1 (mandag ettermiddag / tirsdag morgen).*
