# Agentisk utviklingsmetode — NordicBit Consulting (RailTrack)

Dette dokumentet dokumenterer den strenge metodikken for agentstøttet programvareutvikling i **RailTrack (Bane NOR)**: hvilke åpne standarder som benyttes, hvordan skills er kuratert og portabelt strukturert på tvers av flere agent-harnesser (`agy`, `claude`, `copilot`), samt hvordan uavhengig kryssmodell-kvalitetssikring gjennomføres ved faste sjekkpunkter.

> **Kjerneprinsipp (oppgave side 34):** KI og agenter brukes som et faglig støtte- og kvalitetssikringsverktøy. Utvikleren har fullt ansvar for alle tekniske valg, sikkerhet, testing, dokumentasjon og individuell forståelse av all levert kode.

---

## 1. Åpne standarder og prosjektkontrakt

Arbeidsflyten bygger på åpne, verktøyuavhengige konvensjoner for agentstøttet utvikling kombinert med et strengt sporbarhetsrammeverk:

1. **`AGENTS.md` (prosjektkontrakt — [agents.md](https://agents.md)):**
   - Fungerer som felles arbeidsavtale for alle agenter som arbeider i repositoriet: norsk bokmål, obligatorisk grunnfesting før endringer, ID-sporbarhet (`BR-*`, `FR-*`/`NFR-*`, `END-*`, `TC-*`, `ADR-*`, `AVV-*`, `KI-*`), kundestyrt utvikling og krav om 100 % fiktive data.
2. **`SKILL.md` (Agent Skills — [agentskills.io](https://agentskills.io)):**
   - Modulære arbeidsprosedyrer i `.agents/skills/<navn>/SKILL.md` med YAML-frontmatter (`name`, `description`).
   - Bruker **progressiv lasting (*progressive disclosure*)**: ved sesjonsstart leses kun metadata; hele prosedyren lastes først når oppgaven krever det.
3. **`CONTEXT.md` (kanonisk domeneordliste):**
   - Definerer prosjektets fagspråk (Bane NOR / RailTrack) og lister eksplisitte `_Avoid_`-termer slik at både kode, database, UI og dokumentasjon bruker konsistent terminologi.
4. **Løpende beslutnings-, avviks-, fremdrifts- og KI-logger:**
   - [`docs/decisions.md`](./decisions.md) (`ADR-*`), [`docs/deviations.md`](./deviations.md) (`AVV-*`), [`docs/progress.md`](./progress.md) og [`docs/ki-logg.md`](./ki-logg.md) (`KI-*`).

---

## 2. Harness-portabilitet (`agy`, `claude`, `copilot`)

Tre agentverktøy er tilgjengelige og verifisert i utviklingsmiljøet: **Antigravity (`agy`)**, **Claude Code (`claude`)** og **GitHub Copilot CLI (`copilot`)**. Siden ulike harnesser har ulik katalogoppdagelse og ulike konvensjoner, er oppsettet gjort **100 % portabelt uten maskinspesifikke absolutte stier**:

| Utfordring på tvers av harnesser | Hvordan det løses i `NordicBit-Consulting` |
| :--- | :--- |
| **Ulike inngangsfiler** (`AGENTS.md`, `CLAUDE.md`, `.github/copilot-instructions.md`) | `AGENTS.md` er én kilde til sannhet. Slanke pekerfiler i [`CLAUDE.md`](../CLAUDE.md) og [`.github/copilot-instructions.md`](../.github/copilot-instructions.md) viser direkte til `AGENTS.md` og `.agents/skills/` uten å duplisere regler. |
| **Lokale stier i `.agents/skills.json`** | I stedet for å peke på maskinspesifikke kataloger utenfor repoet, ligger de kuraterte skillsene direkte i `.agents/skills/` i versjonskontrollen. Repoet fungerer likt på alle maskiner og kan etterprøves rett på GitHub. |
| **Verktøy- og domenelekkasje fra eldre skills** | Skills gjenbrukt fra tidligere prosjekter er gjennomgått og renset for verktøyspesifikke primitiv (f.eks. *«Call the Skill tool»*) og fremmede repo-antakelser (PowerShell/Windows), og tilpasset RailTrack / Bane NOR. |
| **Sandbox og skallmiljø** | Ikke-interaktive subshells laster ikke alltid interaktive aliaser, og sandbox kan blokkere enkelte eksterne verktøy. Preflight-verifisering av CLI-binærer gjennomføres før kryssmodell-revisjon. |

---

## 3. Kuraterte prosjektskills (`.agents/skills/`)

Alle åtte skills under [`.agents/skills/`](../.agents/skills/) er knyttet til konkrete faser i samlingsuken:

| Skill | Primærfase | Formål og ansvar |
| :--- | :--- | :--- |
| [`domain-modeling`](../.agents/skills/domain-modeling/SKILL.md) | Fase 1–3 (Domene & design) | Skjerper `CONTEXT.md`, utfordrer `_Avoid_`-termer, stresstester domene-kanttilfeller og håndhever ADR-kriterier. |
| [`customer-meeting-prep`](../.agents/skills/customer-meeting-prep/SKILL.md) | Fase 1 & 5 (Kundemøter) | Kvalitetssikrer 10–15 min kjøreplan og åpne spørsmål uten å låse løsningen på forhånd; strukturerer referat → `BR-*` / `END-*`. |
| [`grilling`](../.agents/skills/grilling/SKILL.md) | Fase 2–3 (Krav & arkitektur) | Strukturert beslutningsintervju (ett spørsmål av gangen) for å avklare åpne grener før koding starter. |
| [`intent-grounding`](../.agents/skills/intent-grounding/SKILL.md) | Fase 4–6 (Utvikling & fiks) | Krever kort grunnfestingsnotis mot `CONTEXT.md`/`ADR`/`AVV` før kodeendringer, og har løkkedetektor mot symptomfiksing. |
| [`codebase-design`](../.agents/skills/codebase-design/SKILL.md) | Fase 3–4 (Arkitektur & kode) | Prinsipper for dype moduler, smale grensesnitt, én felles sannhet bak REST API-et og tydelige test-seams. |
| [`tdd`](../.agents/skills/tdd/SKILL.md) | Fase 4 & 6 (Utvikling & test) | Atferdstesting mot pre-avtalte seams i vertikale snitt (*red → green*), inkl. obligatoriske sikkerhets- og negativtester. |
| [`two-axis-review`](../.agents/skills/two-axis-review/SKILL.md) | Alle sjekkpunkter | Skiller revisjon i **Akse 1 (Standarder)** og **Akse 2 (Krav/Spec)** med eksplisitte fil-/linjereferanser og samlet dom. |
| [`public-repo-security`](../.agents/skills/public-repo-security/SKILL.md) | Før push & sluttinnlevering | Kontrollerer at offentlig GitHub-repo er fritt for hemmeligheter, ekte Bane NOR-/persondata, maskinstier og utrygg feilhåndtering. |

---

## 4. Multiagent- og kryssmodell-strategi

For å unngå både koordineringsstøy og *alignment bias* (at en agent bekrefter egne antakelser) har hvert verktøy én tydelig rolle:

1. **Antigravity (`agy`) — Hovedagent (bygger & koordinerer):** Driver planlegging, dokumentasjon, koding, testing og deterministiske GitHub-operasjoner via `gh` CLI (Issues, labels, PR/Kanban) i hovedsesjonen.
2. **Claude Code (`claude`) — Primær uavhengig revisor:** Kalles **skrivebeskyttet** og med **null delt samtalehistorikk** ved de faste sjekkpunktene langs `two-axis-review`:
   - Kommando: `claude -p --allowedTools Read Glob Grep -- "<revisjonsoppdrag>"` *(merk: `--allowedTools` er variadic, så `--` skiller verktøylisten fra prompten)*
3. **GitHub Copilot CLI (`copilot`) — Sekundær revisor ved behov:** Brukes kun for målrettet second-opinion (f.eks. PR-/diff-gjennomgang eller slutt-kontroll i Checkpoint 4), ikke i hvert trinn.
4. **Utvikler — Portvokter og eier:** Vurderer alle revisjonsfunn faglig og er den eneste som godkjenner flytting av Kanban-kort fra `Review / Verifisering` til `Ferdig`.

### Planlagte kvalitetssjekkpunkter (Checkpoints)

| Sjekkpunkt | Tidspunkt | Omfang | Revisor | Status |
| :--- | :--- | :--- | :--- | :--- |
| **Checkpoint 1** | Mandag 30.11 (før kundemøte 1) | Domeneordliste (`CONTEXT.md`), organisering (`00`), kundemøteforberedelse (`01`) og sikkerhet i offentlig repo | Uavhengig `claude` (skrivebeskyttet, null delt historikk) | Gjennomført (`PASS WITH MINOR FIXES` → harde og prioriterte funn utbedret; re-verifisert før commit) |
| **Checkpoint 2** | Tirsdag 01.12 (etter kundemøte 1) | Referat/`BR-*`, MoSCoW-kravspesifikasjon (`02`), systemarkitektur, ER-datamodell (`03`) og `ADR-004`/`005` | Uavhengig `claude` (skrivebeskyttet, null delt historikk) | Gjennomført (`PASS WITH MINOR FIXES` → 3NF, arkivering/historikk, `_Avoid_` og forenklet solo-auth utbedret før koding) |
| **Checkpoint 3** | Tirsdag 1.12 / Onsdag 2.12 | Kjørende MVP, REST API, SQL-skjema, tilgangskontroll, endringshåndtering (`05`) og testdekning | Uavhengig `claude` (`two-axis-review` + testrevisjon) | Planlagt |
| **Checkpoint 4** | Torsdag 3.12 (før salgspitch) | Komplett slutt-kontroll av kode, sikkerhet (`public-repo-security`), testdokumentasjon (`06`), `README.md` og salgspitch | Uavhengig `claude` + `copilot` | Planlagt |

---

## 5. Sporbarhet og dokumentasjon av KI-bruk

- Alle vesentlige KI-bidrag og gjennomførte kryssmodell-sjekkpunkter føres fortløpende i [`docs/ki-logg.md`](./ki-logg.md) (`KI-*`) og [`docs/progress.md`](./progress.md).
- Ingen kode eller arkitekturbeslutning tas inn i `main` uten at den er lest, forstått, verifisert med tester og koblet til kundebehov (`BR-*` / `FR-*` / `NFR-*`).
