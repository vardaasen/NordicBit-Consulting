# Individuell refleksjon — RailTrack (Bane NOR)

*Stram mal basert på fagskolens offisielle mal (`Individuell refleksjon`, Dokument 3/05). Hold hvert felt til 1–2 konkrete setninger med referanse til fil, commit, krav-ID eller test.*

| Felt | Verdi |
| :--- | :--- |
| **Navn / gruppe** | Willads Storm-Ritter (Solo — NordicBit Consulting) |
| **Prosjekt / virksomhet** | RailTrack — Bane NOR |
| **Rolle og ansvar** | Totalansvar (prosjektstyring, kundedialog, database, API, web, app, sikkerhet, test) |

---

## 1. Egne bidrag (fylles ut av meg fortløpende, maks 1–2 rader per dag)

| Dag | Eget bidrag / beslutning | Sporbarhet (fil / commit / ID) | Faglig vurdering / erfaring |
| :--- | :--- | :--- | :--- |
| **Man 30.11** | Prosjektorganisering, valg av Bane NOR, Kanban `#6` (`#1`–`#10`), prosjektskills og møteforberedelse | `ca8c6d4`..`dbee30f`, `ADR-001`–`003`, `AVV-001`–`004` | Oppstarten gikk greit, men dagen var så full at kundemøtet ble skjøvet til det til slutt måtte flyttes til tirsdag. Det er et mønster jeg kjenner igjen hos meg selv og vil bryte: Når et møte virker vanskelig å få plass til, utsetter jeg det i stedet for å sette av tid. Planen holder foreløpig, men slike utsettelser hoper seg opp og kan bli et hinder senere. |
| **Tir 01.12** | Kundemøte 1, MoSCoW-kravspesifikasjon, 3NF PostgreSQL 17-datamodell og komplett vertikal MVP v1.0 (REST API, Vaadin Web, Mobil-PWA, 11/11 tester) | `b39bb91`..`ba7d878`, `BR-1`–`BR-8`, `ADR-004`/`005`, `KI-004`–`KI-007` | Å holde teknologivalg og skjema åpne til etter kundemøtet ga ren sporbarhet. Vertikal MVP tidlig ga et reelt kjørende produkt å vise kunden onsdag, men første UI ble for tabell- og databasepreget. |
| **Ons 02.12** | Rolletilpassede brukerreiser (`UJ-01`–`UJ-06`), visuell ledelsesoversikt (`UC-L1`–`UC-L4`), Oppfølgingsmøte 2 og `END-01`–`03` låst som `prototype-v1.2` (15/15 tester) | `c8a597f`..`655e950`, `ADR-006`/`007`, `END-01`–`03`, `AVV-005`, `KI-008`–`KI-010` | Manuell gjennomgang som alle 6 roller avdekket UX-mangler automatiske tester ikke ser. Ledende brukerflytdiagrammer (`Regel 10`) og å fryse prototypen på egen git-tag ga trygghet for videre ombygging. |
| **Tor 03.12** | Rent domenenybygg v2.0 på `feat/clean-v2` (package-by-feature, verdityper, konfigurerbar `Driftsmodell`, Flyttavle, `WIP = 1` Fokuskort, Banekart, CI/Security, 20/20 tester) og salgspitch/demo | `8631eb8`..`c697bd7`, `ADR-008`, `AVV-006`, `KI-011`–`KI-013` | Grøntfelt-nybygg fra domenet ga langt renere struktur i kjernen enn å flikke på prototypen. Kontinuerlig utvikling helt inn mot live-demo ga likevel synlig UX-støy og feilhåndteringshull i praktisk bruk (`AVV-007`) — tydelig lærdom om hard kodefrys før demonstrasjoner. |
| **Fre 04.12** | Fagsamtale (karakter A), UX-post-mortem (`TilgangNektetView`, låst feltflyt, subtraktiv UX-opprydding), ærlig arkitektur-/UU-revisjon og kontrollflyt-innstramming (`AGENTS.md` Invarianter + Stopp-port, `CLAUDE.md`) | `cf4667e`..`350ab97`, `AVV-007`/`008`, `KI-014` | Utviklingen fra tirsdag til fredag ble i praksis én sammenhengende arbeidsøkt med løse overganger mellom dagene. Det ga høy fremdrift og full kodeforståelse, men også viktige lærdommer om UI-størrelse, etterprøving av UU-påstander og agentstyring — som direkte utløste arbeidet med eget kontrollflyt-verktøy (`fate-of-man`). |

---

## 2. Tekniske valg og alternativer

*Hvilke tekniske valg tok jeg selv, og hvilke alternativer vurderte jeg?* *(Full begrunnelse i [`docs/decisions.md`](./decisions.md))*
- **Java 25 + Spring Boot 4.2 + Vaadin 25 + Mobil-PWA (`/felt/`) + PostgreSQL 17 (`ADR-004`):** Valgt fremfor Node/Python + SQLite for streng typing i både kode og database, ekte `FOREIGN KEY`/`CHECK`/trigger-håndheving og tydelig klient-server-arkitektur der Mobil-PWA og Vaadin Web deler samme REST API og database.
- **9-tabells 3NF-datamodell med `BYTEA`-vedlegg bak `VedleggLagring`-port (`ADR-005`, `ADR-007`):** Valgt fremfor lokal diskmappe (`./uploads/`) for atomisk lagring og enkel migrering til S3/Azure Blob etter uke 49.
- **Få, målrettede interfaces og `enum`-basert domenekjerne (`ADR-008`):** Unngikk 1:1 `Service`/`ServiceImpl`-interfaces (*shallow abstractions*) og beholdt kun to lagringsporter (`VedleggLagring`, `AvvikLager`). Brukte `enum` + `EnumMap`/`EnumSet` for lukkede regelsett (`AvvikStatus`, `Rolle`, `Handling`, `Driftsmodell`), mens `Omrade` og `Kategori` ligger i databasen som utvidbare grunndata.
- **Kodefrys (Nivå B) fremfor sen refaktorering:** Valgte å fryse koden på 20/20 grønne tester og dokumentere kjente svakheter åpent (3 store Vaadin-klasser på 708–879 linjer, 5 sekundære kontrastbrudd og 3 klikkbare `Div`-elementer uten tastaturhåndtering) i stedet for å introdusere regresjonsrisiko før innlevering.

---

## 3. Bruk av KI og egen kontroll

*Hvordan brukte jeg KI, og hvordan kontrollerte jeg resultatet?* *(Full logg: [`docs/ki-logg.md`](./ki-logg.md), metode: [`docs/agentisk-metode.md`](./agentisk-metode.md))*
- **Multiagent og uavhengige checkpoints (`KI-001`–`KI-014`):** Brukte `agy` som hovedagent og skrivebeskyttet `claude` (null delt samtalehistorikk) + `copilot` til uavhengige revisjoner (`Checkpoint 1`–`4`). Checkpoint 4 fanget konkrete sikkerhetshull (bl.a. IDOR for `Felttekniker` og forfalskning av `Kvalitetskontroll`) som ble rettet og dekket med integrasjonstester (`TC-20`, `TC-21`).
- **Egen kontroll og begrensninger avdekket underveis (`AVV-008`):** Alle krav, arkitekturvalg og endringer er verifisert med 20/20 automatiserte tester, Trivy/Semgrep/Gitleaks og manuell gjennomgang. Samtidig viste praksis at myke regler ikke alltid hindrer kontraktsdrift (`CLAUDE.md`), overivrige agenter som legger til UI i subtraktive oppdrag, gjetting fremfor avklaring, eller ukritisk gjentatte påstander (f.eks. «WCAG AA overalt» uten måling). Dette ble direkte initiativ til mitt neste prosjekt, **`fate-of-man`**, for strammere og etterprøvbar kontrollflyt.

---

## 4. Oppsummering mot fagområder og læringsutbytte

| Tema | Konkrete punkter / kodeeksempler og egen vurdering |
| :--- | :--- |
| **Web:** brukerflyt og frontend/backend | Vaadin 25 (`/web/`, `/web/inspeksjoner`, `/web/ledelse`) med Banekart, 5-kolonners Flyttavle, fokusert tildelingsguide og `TilgangNektetView`. Hovedlærdom: UI-klasser må holdes små under tidspress (`AvvikOversiktView`, `AvvikDetaljPanel` og `LedelseDashboardView` vokste over 700 linjer). |
| **App:** struktur, funksjoner og feilhåndtering | Modulær Mobil-PWA (`/felt/`: `api.js`, `fokuskort.js`, `komponentView.js`, `felt.js`, `sw.js` v11) mot `/api/*` med `WIP = 1` Fokuskort og låst oppdragsflyt (`AVV-007`). Neste steg er IndexedDB offline-kø og nettleser-E2E-tester (Playwright). |
| **Database:** relasjoner, spørringer og integritet | PostgreSQL 17, 9 tabeller i 3NF (`V1__init_schema.sql`), parameterisert `JdbcClient`, myk arkivering (`ON DELETE RESTRICT`) og uforanderlighetstrigger på `avvik_historikk`. |
| **Testing:** feil, retting og retest | 20/20 automatiserte tester (`DomeneEnhetsTest` + Testcontainers `RailTrackIntegrationTest` + `DriftsmodellUtvidetIntegrationTest`). Lærdom: automatiske backend-tester erstatter ikke visuell kontroll, tastaturtest eller nettleser-E2E. |
| **Sikkerhet og personvern** | BCrypt, sesjonsrotasjon (`changeSessionId()`), server-side RBAC + IDOR-vern, magic-bytes-validering + `nosniff`, 100 % fiktive data (`@railtrack.example`) og GitHub Actions med Trivy/Semgrep/Gitleaks. |
| **Hva ville jeg gjort annerledes?** | 1) Ikke utsatt kundemøte 1 fra mandag (`AVV-004`). 2) Innført hard 24-timers kodefrys før live-demo (`AVV-007`). 3) Holdt UI-komponenter under ~200 linjer med stramt typografisystem fra start. 4) Målt WCAG-kontrast og tastaturstøtte automatisk i stedet for å anta at profilfargene dekket alle grafer. 5) Innført streng Stopp-port og anti-gjetting-disiplin fra dag 1 (`AVV-008`, `fate-of-man`). |
