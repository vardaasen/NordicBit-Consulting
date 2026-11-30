# Arkitektur- og prosessbeslutninger (ADR)

Beslutninger registreres her når et valg har reelle alternativer, påvirker løsningen eller prosessen merkbart, og skal kunne begrunnes faglig i presentasjon og individuell fagsamtale.

---

## ADR-001: Prosjektrammeverk med monorepo, ID-sporbarhet og løpende logging

### Status
Akseptert (2026-11-30)

### Problem
Prosjektet gjennomføres på fire intensive arbeidsdager (mandag–torsdag) med ti formelle leveranser (kildekode, database, kravspesifikasjon, kundedokumentasjon, systemdokumentasjon, API-dokumentasjon, testdokumentasjon, prosjektdokumentasjon, README og salgspitch) samt krav om dokumentert KI-bruk og individuell fagsamtale. Uten tydelig struktur oppstår risiko for manglende sporbarhet og dokumentasjonsetterslep mot innlevering.

### Alternativer
- **Ad-hoc dokumentasjon mot slutten av uken:** Raskere de første timene, men høy risiko for glemte begrunnelser, hull i sporbarhet og tidspress torsdag.
- **Separate repositorier per komponent (`backend`, `web`, `app`, `docs`):** Mer realistisk for store organisasjoner, men gir unødvendig koordinerings- og oppsettkostnad i en firedagers sprint.
- **Ett strukturert monorepo med faste sporbarhets-ID-er og løpende logger (`AGENTS.md`, `CONTEXT.md`, `progress.md`, `decisions.md`, `deviations.md`, `ki-logg.md`):** Speiler leveranselisten fra dag 1 og holder kode, database og dokumentasjon synkronisert i én git-historikk.

### Valg
Vi velger ett **monorepo** på GitHub (`vardaasen/NordicBit-Consulting`) kombinert med et fast sporbarhetsrammeverk (`BR-* → FR-*/NFR-* → END-* → TC-*`, samt `ADR-*`, `AVV-*`, `KI-*`) og Kanban-tavle i GitHub Projects.

### Konsekvens
- Hver funksjon, endringsbestilling og test kan spores tilbake til et dokumentert kundebehov.
- Lavere friksjon ved installasjon og gjennomgang for kunde/sensor (alt er samlet i ett repo).
- Krever disiplin til å oppdatere loggene fortløpende ved hver milepæl.

---

## ADR-002: Valg av oppdragsgiver — Bane NOR (RailTrack)

### Status
Akseptert (2026-11-30)

### Problem
Oppgaven gir valg mellom tre fiktive kundeoppdrag med identiske tekniske minimumskrav: **Bane NOR (RailTrack — avvikshåndtering)**, **Statnett (GridFlow — vedlikeholdsplanlegging)** og **Kongsberg Gruppen (QualityHub — kvalitetskontroll)**. Valget må gjøres før kundemøte 1.

### Alternativer
- **Bane NOR — RailTrack:** Fokus på teknisk avvikshåndtering mellom feltteknikere (mobil) og driftskoordinator/leder (web) på tvers av tre geografiske områder.
- **Statnett — GridFlow:** Fokus på utstyrsregister (120 installasjoner), inspeksjonsplaner og tidsfrister.
- **Kongsberg Gruppen — QualityHub:** Fokus på produksjonskontroller, godkjenningsflyt og kvalitetsstatistikk.

### Valg
Vi velger **Bane NOR — RailTrack**.

### Begrunnelse og konsekvens
- **Tydelig skille mellom mobil og web:** Feltteknikere har et åpenbart behov for en enkel, mobiltilpasset brukerflyt ute langs sporet, mens driftskoordinator og leder trenger en rikere webapplikasjon for prioritering, fordeling, filtrering og statistikk.
- **Sterk relasjonsdatamodell:** Domeneentiteter som brukere, roller, områder, lokasjoner, avvik og endringshistorikk gir naturlig grunnlag for normalisering, fremmednøkler, `JOIN`-spørringer og aggregeringer.
- **Tydelig sikkerhets- og sporbarhetsprofil:** Samfunnskritisk infrastruktur gjør rollebasert tilgangsstyring, validering og uforanderlig avvikshistorikk direkte forretningskritisk.
- **Avgrensning før kundemøte:** Teknologistakk, eksakt datamodell og funksjonsomfang holdes bevisst åpne frem til behovskartlegging i kundemøte 1 er gjennomført.

---

## ADR-003: Portable prosjektskills i `.agents/skills/` og kryssmodell-kvalitetssikring

### Status
Akseptert (2026-11-30)

### Problem
Prosjektet utvikles solo under stram tidsramme med krav om høy faglig kvalitet, dokumentert KI-bruk (oppgave side 34) og full portabilitet i et offentlig GitHub-repo. Uten strukturerte skills og uavhengig kvalitetssikring øker risikoen for inkonsistent domenespråk, *alignment bias* fra én enkelt modell og utilsiktet lekkasje av maskinspesifikke stier eller fremmede repo-regler.

### Alternativer
- **Ad-hoc bruk av KI uten prosjektskills:** Raskest å starte, men ujevn kvalitet, ingen gjenbrukbar metode og vanskelig å etterprøve i fagsamtale.
- **Lokal `.agents/skills.json` med absolutte stier til eksterne mapper:** Fungerer kun på utviklerens egen maskin og bryter portabiliteten i et offentlig repo.
- **Kuraterte, rensede skills direkte i `.agents/skills/` kombinert med tynne harness-pekere (`CLAUDE.md`, `.github/copilot-instructions.md`) og skrivebeskyttet kryssmodell-revisjon (`claude`/`copilot`):** Fullt portabelt, etterprøvbart på GitHub og gir uavhengig kvalitetskontroll ved faste sjekkpunkter.

### Valg
Vi legger åtte rensede, RailTrack-tilpassede skills i `.agents/skills/` (`domain-modeling`, `customer-meeting-prep`, `grilling`, `intent-grounding`, `codebase-design`, `tdd`, `two-axis-review`, `public-repo-security`), oppretter tynne pekere for `claude` og `copilot`, og dokumenterer hele multiagent-oppsettet i [`docs/agentisk-metode.md`](./agentisk-metode.md).

### Konsekvens
- Alle tre tilgjengelige agent-harnesser (`agy`, `claude`, `copilot`) deler én kilde til sannhet (`AGENTS.md`, `CONTEXT.md` og `.agents/skills/`) uten absolutte maskinstier.
- Kritiske milepæler gjennomgår uavhengig to-akset revisjon (Standarder vs. Krav/Spec) uten delt samtalehistorikk.
- All vesentlig KI-bruk og revisjon spores løpende i [`docs/ki-logg.md`](./ki-logg.md) og [`docs/progress.md`](./progress.md).
