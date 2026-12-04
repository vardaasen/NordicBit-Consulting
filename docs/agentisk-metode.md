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

Alle prosjektskills under [`.agents/skills/`](../.agents/skills/) er knyttet til konkrete faser i utviklingsløpet:

| Skill | Primærfase | Formål og ansvar |
| :--- | :--- | :--- |
| [`domain-modeling`](../.agents/skills/domain-modeling/SKILL.md) | Fase 1–3 (Domene & design) | Skjerper `CONTEXT.md`, utfordrer `_Avoid_`-termer, stresstester domene-kanttilfeller og håndhever ADR-kriterier. |
| [`customer-meeting-prep`](../.agents/skills/customer-meeting-prep/SKILL.md) | Fase 1 & 5 (Kundemøter) | Kvalitetssikrer 10–15 min kjøreplan og åpne spørsmål uten å låse løsningen på forhånd; strukturerer referat → `BR-*` / `END-*`. |
| [`grill-with-docs`](../.agents/skills/grill-with-docs/SKILL.md) | Fase 2–3 (UX, krav & arkitektur) | Strukturert beslutningsintervju (ett spørsmål av gangen) som oppdaterer `CONTEXT.md`, brukerreiser og `ADR-*` fortløpende. |
| [`grilling`](../.agents/skills/grilling/SKILL.md) | Fase 2–3 (Krav & arkitektur) | Lettvekts intervjuteknikk når kun rask avklaring trengs uten dokumentendring. |
| [`research`](../.agents/skills/research/SKILL.md) | Før design & API-valg | Systematisk forundersøkelse av kodebase, biblioteker (Java 25, Spring Boot 4, Vaadin 25, PostgreSQL 17) og alternativer før koding. |
| [`intent-grounding`](../.agents/skills/intent-grounding/SKILL.md) | Fase 4–6 (Utvikling & fiks) | Krever kort grunnfestingsnotis mot `CONTEXT.md`/`ADR`/`AVV`/brukerreiser før kodeendringer, og har løkkedetektor mot symptomfiksing. |
| [`codebase-design`](../.agents/skills/codebase-design/SKILL.md) | Fase 3–4 (Arkitektur & kode) | Prinsipper for dype moduler, smale grensesnitt, én felles sannhet bak REST API-et og tydelige test-seams. |
| [`improve-codebase-architecture`](../.agents/skills/improve-codebase-architecture/SKILL.md) | Arkitekturrevisjon | Avdekker grunne moduler, monolittiske views, God-klasser, anemic domene og manglende porter/komposisjon. |
| [`java-ddd-vaadin`](../.agents/skills/java-ddd-vaadin/SKILL.md) | Implementasjon (Java/Vaadin/PG) | Package-by-feature, verdityper & `sealed interface` (*Make Illegal States Unrepresentable*), Vaadin 25 Core/komposisjon og 3NF-SQL uten kartesiske joins. |
| [`diagnosing-bugs`](../.agents/skills/diagnosing-bugs/SKILL.md) | Feilsøking | Hypotesedrevet rotårsaksanalyse med feilende regresjonstest før retting. |
| [`tdd`](../.agents/skills/tdd/SKILL.md) | Fase 4 & 6 (Utvikling & test) | Atferdstesting mot pre-avtalte seams (raske domene-enhetstester + dype Testcontainers-integrasjonstester). |
| [`two-axis-review`](../.agents/skills/two-axis-review/SKILL.md) | Alle sjekkpunkter | Skiller revisjon i **Akse 1 (Standarder)** og **Akse 2 (Krav/Spec)** med eksplisitte fil-/linjereferanser og samlet dom. |
| [`public-repo-security`](../.agents/skills/public-repo-security/SKILL.md) | Før push & sluttinnlevering | Kontrollerer at offentlig GitHub-repo er fritt for hemmeligheter, ekte Bane NOR-/persondata, maskinstier og utrygg feilhåndtering. |

> **Anbefalt MCP-støtte (valgfritt i IDE/agent):** `vaadin` Docs MCP (`https://mcp.vaadin.com/docs`) for direkte oppslag i fersk Vaadin 25-dokumentasjon under UI-utvikling. Øvrige eksterne MCP-er holdes bevisst utenfor for å unngå kontekststøy.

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
| **Checkpoint 3** | Tirsdag 01.12 | Kjørende MVP, REST API, SQL-skjema, tilgangskontroll, sikkerhet og testdekning | Uavhengig `claude` (`two-axis-review` + `public-repo-security`) | Gjennomført (`PASS WITH MINOR FIXES` → alle 7 funn utbedret inkl. `V3`-trigger, sesjonsrotasjon og `TC-12`) |
| **Checkpoint 4** | Torsdag 03.12 (før salgspitch & PR) | Komplett slutt-kontroll av v2.0-kode, sikkerhet (`public-repo-security`, Trivy/Semgrep/Gitleaks), testdokumentasjon (`06`), `README.md` og salgspitch (`07`) | Uavhengig `claude` (`two-axis-review`) + automatisert Trivy/Semgrep/Gitleaks | Gjennomført (`PASS WITH MINOR FIXES` → `S1`–`S6`, `S8`, `K1`–`K8` utbedret + `TC-21` lagt til; 20/20 PASS) |

---

## 5. Sporbarhet og dokumentasjon av KI-bruk

- Alle vesentlige KI-bidrag og gjennomførte kryssmodell-sjekkpunkter føres fortløpende i [`docs/ki-logg.md`](./ki-logg.md) (`KI-*`) og [`docs/progress.md`](./progress.md).
- Ingen kode eller arkitekturbeslutning tas inn i `main` uten at den er lest, forstått, verifisert med tester og koblet til kundebehov (`BR-*` / `FR-*` / `NFR-*`).

---

## 6. 5-lags kontrollflyt (L1–L5)

For å sikre forutsigbar, etterprøvbar og verktøyuavhengig styring på tvers av alle harnesser og kjøremiljøer (`agy`, `claude`, `copilot`, lokal utvikling, Docker/Testcontainers og GitHub Actions CI) er arbeidsflyten organisert i fem lag:

| Lag | Formål | Implementasjon i RailTrack | Styrke / type |
| :--- | :--- | :--- | :--- |
| **L1 — Invarianter og kontekst** | Ufravikelige regler og felles fagspråk | [`AGENTS.md`](../AGENTS.md) (`## Invarianter`), kanonisk domeneordliste i [`CONTEXT.md`](../CONTEXT.md), [`docs/decisions.md`](./decisions.md) og [`docs/deviations.md`](./deviations.md) | Kontrakt + domenekjerne |
| **L2 — Prosesskontrakt og Stopp-port** | Felles arbeidsavtale og stopp før endringer | [`AGENTS.md`](../AGENTS.md) (Regel 1–11 inkl. Stopp-port) + rene 3-linjers pekerfiler ([`CLAUDE.md`](../CLAUDE.md), [`.github/copilot-instructions.md`](../.github/copilot-instructions.md)) med `0` kontraktsdrift | Myk regel på tvers av alle harnesser |
| **L3 — Progressiv metodikk (Skills)** | Fasebestemte arbeidsprosedyrer ved behov | 13 kuraterte, portable skills i [`.agents/skills/`](../.agents/skills/) etter `agentskills.io`-standarden | Myk regel (progressiv lasting) |
| **L4 — Lokale vakter / hooks** | Deterministiske verktøyvakter ved redigering | **Bevisst utelatt i RailTrack** for å holde repoet lett og 100 % harness-agnostisk (hook-protokoller varierer i dag mellom `claude` og `agy`). Sikkerhets- og stisjekk dekkes av `public-repo-security` (L3) og L5. | Valgfri (utelatt) |
| **L5 — Harde porter (CI & tester)** | Maskinell, uavhengig verifisering før merge | [`.github/workflows/ci-security.yml`](../.github/workflows/ci-security.yml) (**Maven `20/20`** enhets- og integrasjonstester i `src/test/` mot PostgreSQL 17, **Trivy**, **Semgrep**, **Gitleaks**) + skrivebeskyttet kryssmodell-revisjon (`two-axis-review`) | Hard port (harness-uavhengig) |
