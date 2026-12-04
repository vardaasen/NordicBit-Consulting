# Begreps- og kodekart — RailTrack (NordicBit Consulting)

Dette dokumentet er en leseguide for **sensor, kunde og utvikler**. Interne prosjektkoder brukes i dokumentasjonen som et **sporbarhets- og indekssystem** slik at krav, design, tester og beslutninger henger sammen uten tvil.

> **Hovedregel for salgspitch og kundepresentasjon:** I selve salgspitchen (`docs/07-salgspitch.md`) brukes **vanlig norsk fagspråk** — ikke interne koder som `BR-4`, `END-03` eller `ADR-008`. Kodene hører hjemme i den tekniske leveransen og fagsamtalen.

---

## 1. Sporbarhetskoder i prosjektdokumentasjonen

| Kode | Fullt navn | Hva betyr den i praksis? | Hvor finnes listen? |
| :--- | :--- | :--- | :--- |
| **`BR-*`** | *Business Requirement* (Forretningsbehov) | Kundens faktiske behov dokumentert direkte fra Kundemøte 1 og prosjektvedlegget (f.eks. `BR-1` = erstatte Outlook-pool). | [`docs/01-kundemote.md`](./01-kundemote.md) |
| **`FR-*`** | *Functional Requirement* (Funksjonelt krav) | Konkret funksjon systemet må utføre for å dekke et kundebehov, prioritert med MoSCoW (*Must/Should/Could/Won't*). | [`docs/02-kravspesifikasjon.md`](./02-kravspesifikasjon.md) |
| **`NFR-*`** | *Non-Functional Requirement* (Ikke-funksjonelt krav) | Kvalitetskrav til sikkerhet, personvern, dataintegritet, universell utforming og kjørbarhet. | [`docs/02-kravspesifikasjon.md`](./02-kravspesifikasjon.md) |
| **`BH-*`** | Brukerhistorie | Kort beskrivelse av nytteverdi sett fra én rolle (*«Som felttekniker ønsker jeg … slik at …»*). | [`docs/02-kravspesifikasjon.md`](./02-kravspesifikasjon.md) |
| **`END-*`** | Endringsbestilling | Formelle endringer bestilt eller avklart i Oppfølgingsmøte 2 (bilder/PDF, komponentregister, beskrevne oppdrag), inkl. konsekvensanalyse. | [`docs/05-oppfolgingsmote.md`](./05-oppfolgingsmote.md) |
| **`UC-L*`** | *Use Case — Ledelse* | Ledelsens fire kjernespørsmål for orden og oversikt (*Hva brenner? Hvor står det fast? Hvilket område? Sesongtrykk?*). | [`docs/02b-brukerreiser.md`](./02b-brukerreiser.md) |
| **`UJ-*`** | *User Journey* (Brukerreise) | Steg-for-steg arbeidsflyt for hver av de seks rollene (`UJ-01` Felttekniker til `UJ-06` Ledelse). | [`docs/02b-brukerreiser.md`](./02b-brukerreiser.md) |
| **`TC-*`** | *Test Case* (Testtilfelle) | Automatisk eller manuell test som beviser at et krav eller sikkerhetsvern fungerer. | [`docs/06-testdokumentasjon.md`](./06-testdokumentasjon.md) |
| **`ADR-*`** | *Architecture Decision Record* (Arkitekturbeslutning) | Begrunnelse for et viktig teknisk eller metodisk valg, med vurderte alternativer og konsekvenser. | [`docs/decisions.md`](./decisions.md) |
| **`AVV-*`** | Avviks- og risikologg | Dokumenterte prosessavvik, tids-/omfangsrisikoer og hvordan de ble håndtert eller lukket. | [`docs/deviations.md`](./deviations.md) |
| **`KI-*`** | KI-brukslogg | Dokumentasjon av vesentlig bruk av kunstig intelligens og egen faglig kontroll/revisjon. | [`docs/ki-logg.md`](./ki-logg.md) |

---

## 2. Faglige og tekniske forkortelser (oversatt til klarspråk)

| Forkortelse | Betydning | Klarspråk i RailTrack (til rapport og fagsamtale) |
| :--- | :--- | :--- |
| **WIP = 1** | *Work In Progress = 1* (Lean / Kanban) | Felttekniker har kun **ett prioritert oppdrag i fokus** om gangen på mobilskjermen (visningsregel som reduserer kontekstbytte, feillogging og duplikater). |
| **RBAC** | *Role-Based Access Control* | Rollebasert tilgangsstyring håndhevet på tjeneren (hver av de 6 rollene får kun utføre sine tillatte handlinger). |
| **3NF** | 3. normalform (databasedesign) | Tabellene er organisert uten unødig dataduplisering eller skjulte avhengigheter, slik at oppdateringer ikke skaper motstridende data. |
| **PWA** | *Progressive Web App* | Mobilapplikasjon (`/felt/`) som kjører rett i mobilnettleseren og kan installeres på hjemskjermen uten app-butikk. |
| **UUID / FK / PK** | Primær- og fremmednøkler | Tekniske databasenøkler som sikrer at et avvik aldri kan peke til et ikke-eksisterende område, bruker eller komponent. |
| **WCAG AA** | *Web Content Accessibility Guidelines (nivå AA)* | Internasjonal standard for universell utforming (bl.a. minstekrav til tekstkontrast ≥ 4,5:1, tastaturnavigasjon og merking uavhengig av farge). |
| **SAST / CI-sikkerhet** | *Static Application Security Testing* | Automatisert sikkerhetsskanning via GitHub Actions ([`.github/workflows/ci-security.yml`](../.github/workflows/ci-security.yml): **Trivy**, **Semgrep** og **Gitleaks**) som ser etter sårbarheter, usikre avhengigheter og hemmeligheter før kode flettes inn i `main`. |
| **TDD** | *Test-Driven Development* | Skrive test for ønsket atferd/feiltilfelle først, implementere minste rene løsning, og verifisere at alt forblir grønt. |
| **DDD** | *Domain-Driven Design* | Programvarestruktur som speiler virksomhetens eget fagspråk (`CONTEXT.md`) og forretningsregler fremfor tekniske databasetabeller. |
| **ISO 55000 / ITIL** | Standarder for anleggsforvaltning og drift | Faglig forankring for at ethvert avvik knyttes til en beskrevet anleggskomponent med kontrollert livssyklus og sporbar historikk. |

---

## 3. Fiktive komponentkoder i demodataene

I RailTrack er hele jernbaneanlegget beskrevet gjennom et komponentregister (`komponenter`). Kodene i de syntetiske demodataene følger dette mønsteret (`<Fagprefiks>-<Områdesiffer><løpenummer>`):

| Prefiks | Faglig betydning | Eksempel i demodata |
| :--- | :--- | :--- |
| **`SPV`** | Sporveksel (*Spor*) | `SPV-104` — Sporveksel 14 i Område 1 |
| **`BRU`** | Bruoverbygning / skinnefeste (*Spor*) | `BRU-318` — Skinnefeste Elvebru nord i Område 3 |
| **`SIG`** | Hovedsignal eller akselteller (*Signal*) | `SIG-102` — Hovedsignal 14B med signalskap |
| **`KL`** | Kontaktledning / strammeanlegg (*Kontaktledning*) | `KL-309` — Strammeanlegg kontaktledning 309 |
| **`SKJ`** | Fjellskjæring / skråning (*Grunnforhold og ras*) | `SKJ-204` — Fjellskjæring km 142,8 |
| **`DRN`** | Stikkrenne og drenering (*Grunnforhold og ras*) | `DRN-115` — Stikkrenne og avskjæringsgrøft 115 |
| **`SIK`** | Sikkerhetsgjerde, bom, varslingslys eller nødbelysning (*Sikkerhet og anlegg*) | `SIK-107` — Sikkerhetsgjerde planovergang 7 |
