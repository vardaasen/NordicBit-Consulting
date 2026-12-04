# AGENTS.md — NordicBit Consulting | RailTrack (Bane NOR)

## Formål
Dette repositoriet inneholder konsulentleveransen fra **NordicBit Consulting** for samlingsuke 49 i **Programvareutvikling 2 (H26)** ved Fagskolen i Viken: **RailTrack**, et digitalt system for teknisk avvikshåndtering for en fiktiv driftsavdeling i **Bane NOR**.

Prosjektet kombinerer alle tre emnene i Programvareutvikling 2 i én helhetlig leveranse:
- `01TD01C` — Webutvikling
- `01TD01D` — Apputvikling
- `01TD01E` — Datastrukturer og databaser

## Invarianter
Følgende system- og prosessinvarianter skal alltid gjelde i RailTrack og brytes aldri uten eksplisitt godkjent `ADR-*`:
- **Domenespråk:** [`CONTEXT.md`](./CONTEXT.md) er kanonisk domeneordliste (forblir i `CONTEXT.md`); begreper oppført under `_Avoid_` brukes aldri i kode, UI eller dokumentasjon.
- **100 % fiktive data og ingen hemmeligheter:** Ingen ekte driftsdata fra Bane NOR, ekte personopplysninger, API-nøkler eller maskinspesifikke stier skal inn i repositoriet (`AVV-002`).
- **Beskrevet anlegg og beskrevne oppdrag:** Ethvert avvik peker alltid til en forhåndsbeskrevet `Komponent` (`END-02`), og `Felttekniker` tildeles aldri et oppdrag uten obligatorisk `Oppdragsbeskrivelse` (`END-03`).
- **Uforanderlig historikk og én felles sannhet:** `avvik_historikk` er kun tillegg (håndhevet med PostgreSQL-trigger), og web (`/web/`) og mobil (`/felt/`) deler samme REST API og database.
- **Én kontrakt (null kontraktsdrift):** `AGENTS.md` er eneste kilde til sannhet; harness-pekere (`CLAUDE.md`, `.github/copilot-instructions.md`) holdes på maks 5 ikke-tomme linjer uten kopierte regler eller skill-lister.

## Prosessregler
1. **Språk:** Alle leveransedokumenter, UI-tekster, ADR-er og logger skrives på **norsk (bokmål)**. Domenetermer skal følge [`CONTEXT.md`](./CONTEXT.md); unngå begreper oppført under `_Avoid_`.
2. **Grunnfesting før endring:** Før ny funksjonalitet, arkitektur eller dokumentasjon skrives, les:
   - [`CONTEXT.md`](./CONTEXT.md) (domenespråk)
   - [`docs/00-prosjektorganisering.md`](./docs/00-prosjektorganisering.md) (organisering, roller, plan og rutiner)
   - [`docs/decisions.md`](./docs/decisions.md) (arkitektur- og prosessbeslutninger)
   - [`docs/deviations.md`](./docs/deviations.md) (kjente avvik og risikopunkter)
   - [`docs/progress.md`](./docs/progress.md) (tidsstemplet arbeidslogg og status mot leveransekrav)
3. **Sporbarhet:** Alle sentrale artefakter kobles sammen med faste ID-er:
   - `BR-*` — Dokumenterte kundebehov fra kundemøter (`docs/01-kundemote.md`)
   - `FR-*` / `NFR-*` — Funksjonelle og ikke-funksjonelle krav med MoSCoW og akseptansekriterier (`docs/02-kravspesifikasjon.md`)
   - `END-*` — Endringsbestillinger og konsekvensvurderinger fra oppfølgingsmøte (`docs/05-oppfolgingsmote.md`)
   - `TC-*` — Testtilfeller med forventet/faktisk resultat (`docs/06-testdokumentasjon.md`)
   - `ADR-*` — Arkitektur- og prosessbeslutninger (`docs/decisions.md`)
   - `AVV-*` — Avviks- og risikologg (`docs/deviations.md`)
   - `KI-*` — Vesentlig bruk av kunstig intelligens (`docs/ki-logg.md`)
4. **Kundestyrt utvikling:** Ikke lås kravspesifikasjon, datamodell eller teknologivalg før kundemøte 1 er gjennomført og dokumentert. Alle sentrale funksjoner skal kunne spores tilbake til et dokumentert kundebehov (`BR-*`).
5. **Kvalitet over omfang:** Prioriter en helhetlig, sikker, testet og godt forklart løsning fremfor mange halvferdige funksjoner. Web- og mobil-/appløsningen skal benytte samme API og relasjonsdatabase.
6. **Sikkerhet og fiktive data:** Alle data i prosjektet skal være 100 % fiktive (ingen faktiske driftsdata eller ekte personopplysninger fra Bane NOR). Ingen hemmeligheter eller API-nøkler skal sjekkes inn i git.
7. **Løpende logging:** Når en milepæl nås, en beslutning tas, et avvik oppstår eller KI brukes vesentlig, oppdater henholdsvis `docs/progress.md`, `docs/decisions.md`, `docs/deviations.md` og `docs/ki-logg.md` umiddelbart.
8. **Forståelse og eierskap:** All kode som leveres skal være gjennomgått, testet og fullt ut forstått slik at den kan forklares og endres i live-demo og individuell fagsamtale.
9. **Prosjektskills og kryssmodell-kvalitetssikring:** Prosjektets kuraterte, portable skills ligger i [`.agents/skills/`](./.agents/skills/) (`domain-modeling`, `customer-meeting-prep`, `grill-with-docs`, `grilling`, `research`, `intent-grounding`, `codebase-design`, `improve-codebase-architecture`, `java-ddd-vaadin`, `diagnosing-bugs`, `tdd`, `two-axis-review`, `public-repo-security`). Multiagent-oppsett (`agy`, `claude`, `copilot`) og faste sjekkpunkter følger [`docs/agentisk-metode.md`](./docs/agentisk-metode.md).
10. **Ledende diagrammer og UX-port før UI-koding:** Fremdrifts-Hasse ([`docs/progress.md`](./docs/progress.md)) og brukerreise-/use-case-diagrammer ([`docs/02b-brukerreiser.md`](./docs/02b-brukerreiser.md)) er **ledende**, ikke etterarbeid. Ingen nye skjermbilder eller større UI-endringer skal implementeres før tilhørende use-cases (`UC-*` / `UJ-*`) og brukerflytdiagram er på plass og godkjent. Enhver visuell flate med grafer eller aggregeringer skal verifiseres både med SQL-regresjonstest (ingen kartesisk duplisering) og visuell kontroll før den meldes ferdig.
11. **Stopp-port før endring:** Før kode-, skjema-, UX- eller kontraktsendringer (utover trivielle skrivefeil) skrives, skal agenten legge frem en kort, konkret plan (berørte filer, krav-/domenekobling og verifisering) og **STOPPE** for eksplisitt godkjenning fra utvikler. Samme Stopp-port gjelder ved løkkedeteksjon (samme fil eller symptom rettet mer enn én gang) eller dersom et funn krever endring fra godkjent plan eller `ADR-*`.
