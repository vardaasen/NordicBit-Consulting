# Kravspesifikasjon — RailTrack (Bane NOR)

**Konsulentselskap:** NordicBit Consulting  
**Oppdragsgiver:** Bane NOR *(fiktiv driftsavdeling, 45 ansatte på Område 1, 2 og 3)*  
**Versjon:** 2.0 (04.12.2026 — synkronisert med rent domenenybygg `v2.0` på `feat/clean-v2`, inkl. `END-01`–`END-03`, `ADR-008` og `AVV-007`; se endringslogg i seksjon 6)  
**Sporbarhetsgrunnlag:** [`docs/01-kundemote.md`](./01-kundemote.md) (`BR-1`–`BR-8`), [`docs/05-oppfolgingsmote.md`](./05-oppfolgingsmote.md) (`END-01`–`END-03`), [`docs/02b-brukerreiser.md`](./02b-brukerreiser.md) (`UJ-01`–`UJ-06`), [`docs/decisions.md`](./decisions.md) (`ADR-004`–`ADR-008`), [`CONTEXT.md`](../CONTEXT.md)

---

## 1. Prioriteringsmodell (MoSCoW)

- **M — Must:** Må være implementert og verifisert i uke 49-leveransen (v2.0).
- **S — Should:** Viktig funksjonalitet som bør implementeres innenfor tidsrammen.
- **C — Could:** Ønskelig tilleggsfunksjonalitet dersom tiden tillater det.
- **W — Won't (denne uken):** Bevisst avgrenset til videreutviklingsfasen etter samlingsuke 49.

---

## 2. Funksjonelle krav (`FR-*`)

| ID | Kravbeskrivelse | Kilde | Prioritet | Akseptansekriterium |
| :--- | :--- | :---: | :---: | :--- |
| **FR-1** | **Komponentbasert registrering av avvik:** Autentisert bruker skal registrere et teknisk avvik knyttet til en konkret, beskrevet **komponent** (`komponent_id`) — enten direkte fra et aktivt **inspeksjonsoppdrag** (`inspeksjonsoppdrag_id`) eller fra komponentregisteret — med `tittel`, `beskrivelse` og foreløpig `alvorlighetsgrad` (*Lav*, *Middels*, *Høy*, *Kritisk*). `Område` (1–3), `kategori` og `sted` arves automatisk fra komponenten (ingen ad-hoc fritekst-lokasjoner). | `BR-1`, `END-02` | **M** | Registrering med gyldig `komponentId` henter område, kategori og sted deterministisk fra `komponenter`, lagres i PostgreSQL med status `Registrert` og initial historikk (`201 Created`); ugyldig komponent eller tomme obligatoriske felt avvises med `400` (`TC-03`, `TC-15`). |
| **FR-2** | **Rolletilpasset avviksoversikt med søk, filtrering og sortering:** Systemet skal gi full oversikt for driftskoordinator på tvers av Område 1–3 med søk på tekst/sted/komponent, filtrering på område, status, kategori og alvorlighetsgrad samt sortering per kolonne — med rolletilpassede startflater (`UJ-01`–`UJ-06`, `ADR-006`). | `BR-2`, `ADR-006` | **M** | Hver rolle lander på sin tilpassede arbeidsflate; valg av filter/sortering returnerer kun matchende avvik fra SQL-spørring inkl. komponentkode/-navn; tomt treff viser tydelig tom-tilstand (`TC-04`). |
| **FR-3** | **Varsel om mulige duplikater på komponent og sted:** Ved valg av komponent (og før lagring) skal systemet søke via SQL blant åpne avvik (`status <> 'Lukket' AND arkivert = FALSE`) og prioritere **eksakt treff på samme komponent** (*Mulig duplikat på samme komponent*) samt relaterte åpne avvik på samme sted/område. | `BR-3`, `END-02` | **M** | Når det allerede finnes et åpent avvik på samme `komponentId` (eller samme sted/kategori), returnerer `GET /api/avvik/duplikater` treffet først, og UI viser tydelig varsel med snarvei til eksisterende avvik (`TC-05`, `TC-15`). |
| **FR-4** | **Prioritering og tildeling med påkrevd oppdragsbeskrivelse:** Driftskoordinator skal kunne endre `alvorlighetsgrad`, skrive `oppdragsbeskrivelse` og tildele `ansvarlig` fagperson på tvers av Område 1–3 (folk sendes dit de trengs). Tildeling til `Felttekniker` krever utfylt `oppdragsbeskrivelse` (eller registrert `Teknisk tiltak`). Tildeling setter automatisk status fra `Registrert` til `Tildelt`. | `BR-4`, `END-03` | **M** | Driftskoordinator oppdaterer alvorlighetsgrad, oppdragsbeskrivelse og ansvarlig via `PATCH /api/avvik/{id}` med `200`; forsøk på å tildele `Felttekniker` uten beskrivelse avvises på serversiden med `400`; uautorisert rolle får `403` (`TC-06`, `TC-07`, `TC-16`). |
| **FR-5** | **Felles tverrfaglig arbeidsflate (faglige vurderinger):** Alle faggrupper (*Felttekniker, Feltingeniør, Geolog, Kvalitetsingeniør, Driftskoordinator*) skal kunne registrere strukturerte faglige vurderinger (*Teknisk tiltak*, *Geologisk risiko*, *Kvalitetskontroll*, *Utført arbeid*) knyttet til samme avvik uten parallelle registreringer. | `BR-5` | **M** | `POST /api/avvik/{id}/vurderinger` lagrer vurderingen med forfatter, rolle, type og tidsstempel; vises kronologisk i både web og mobil (`TC-08`). |
| **FR-6** | **Statusflyt og kontrollert lukking:** Et avvik følger lovlige statusoverganger (*Registrert → Tildelt → Under vurdering → Under utbedring → Til kontroll → Lukket*; retur *Til kontroll → Under utbedring* tillates). Lukking utføres av driftskoordinator (støtte for feltingeniør kan konfigureres via RBAC). | `BR-6` | **M** | Gyldig overgang persisteres; ulovlig hopp (f.eks. *Registrert → Lukket*) avvises med `400`; uautorisert lukking avvises med `403` (`TC-07`). |
| **FR-7** | **Uforanderlig endringshistorikk:** Enhver endring av `status`, `alvorlighetsgrad`, `ansvarlig`, `oppdragsbeskrivelse`, `vedlegg` eller `arkivert` registreres automatisk som en ny, uforanderlig rad i `avvik_historikk` (beskyttet av PostgreSQL `BEFORE UPDATE OR DELETE`-trigger). | `BR-6`, `END-01`, `END-03` | **M** | `GET /api/avvik/{id}/historikk` returnerer kronologisk sporbar logg; forsøk på SQL `UPDATE`/`DELETE` mot `avvik_historikk` blokkeres av databasen (`TC-07`, `TC-09`, `TC-12`). |
| **FR-8** | **Ledelsesoversikt, nøkkeltall og 12-måneders sesong × fagkategori:** Ledelse, driftskoordinator og kvalitetsingeniør skal ha samlet styringsoversikt med sammenlignbare nøkkeltall, interaktiv 12-måneders sesongprofil per fagkategori mot årsnormal, fordeling per område (1–3) og 5-stegs åpent statusløp — beregnet direkte i SQL uten kartesisk duplisering. | `BR-7`, `ADR-006` | **M** | `GET /api/statistikk` returnerer aggregerte nøkkeltall, `sesongSiste12Mnd` (12 mnd) og `sesongPerKategori` (60 rader) uten duplisering; endringer i DB reflekteres umiddelbart (`TC-10`, `TC-13`). |
| **FR-9** | **Selvstendig mobil PWA (`/felt/`) med oppdragsfokus og dataminimering:** Feltteknikere har en mobiltilpasset applikasjon (`/felt/`) som starter i **Fokuskort (`WIP = 1`)** over aktive beskrevne inspeksjons- og utbedringsoppdrag med synlig oppdragsbeskrivelse og vedlegg. For `Felttekniker` er toppfanen «Komponenter» skjult (`AVV-007`) slik at avvik alltid meldes fra tildelt oppdrag (øvrige fagroller har tilgang til komponentfanen). Data minimeres på serversiden. | `BR-8`, `ADR-006`, `ADR-008`, `END-01`–`END-03` | **M** | `GET /api/avvik` og `GET /api/inspeksjonsoppdrag` returnerer kun feltteknikerens egne aktive oppdrag/innmeldinger; avvik meldt i `/felt/` lagres i felles database og vises i `/web/` (`TC-11`, `TC-13`, `TC-15`, `TC-16`). |
| **FR-10** | **Kontrollert arkivering av feilregistrering:** Driftskoordinator kan kalle `DELETE /api/avvik/{id}` for å myk-arkivere (`arkivert = TRUE`) en feilregistrering slik at den skjules fra aktive lister, mens historikk bevares uforanderlig. | `BR-6`, `BR-8` | **S** | `DELETE /api/avvik/{id}` returnerer `204` for driftskoordinator, logger arkivering i historikk, skjuler fra aktiv liste; felttekniker får `403` (`TC-09`). |
| **FR-11** | **Bilder og dokumenter på avvik (`avvik_vedlegg`):** Autentiserte brukere (unntatt skrivebeskyttet ledelse) skal kunne laste opp bilder (`image/jpeg`, `image/png`, `image/webp`) og tekniske dokumenter (`application/pdf`, maks 5 MB) knyttet til et avvik, og felttekniker samt øvrige fagroller skal kunne forhåndsvise/åpne vedleggene i både `/felt/` og `/web/`. | `BR-1`, `END-01` | **M** *(løftet fra C)* | Gyldig bilde/PDF lagres atomisk i `avvik_vedlegg` (`201 Created`) og kan hentes av autorisert bruker (`200 OK`, `X-Content-Type-Options: nosniff`); ulovlig filtype, feil filsignatur eller fil > 5 MB avvises med `400`; uautentisert nedlasting gir `401` (`TC-14`). |
| **FR-12** | **Videreutvikling etter uke 49 (ekstern integrasjon & varsling):** Automatisk e-post/SMS-varsling, ekstern synk mot Bane NORs anleggs-/FDV-register, ekstern skylagring (S3/Azure Blob) og konfliktløsende offline-synk. | `BR-1`, `BR-6`, Møte 2 | **W** *(etter uke 49)* | Bevisst avgrenset fra uke 49-leveransen; grensesnitt (`VedleggLagring`, `komponenter`, `inspeksjonsoppdrag`) er utformet for sømløs videreutvikling. |
| **FR-13** | **Beskrevne inspeksjonsoppdrag (hvordan et avvik blir til):** Driftskoordinator (og feltingeniør) skal kunne opprette og tildele beskrevne **inspeksjonsoppdrag** på en konkret komponent til en felttekniker (`Planlagt → Pågår → Fullført`). Felttekniker skal se sine beskrevne inspeksjonsoppdrag i `/felt/` og kunne opprette avvik direkte fra inspeksjonsoppdraget (koblet til både oppdraget og komponenten) eller direkte fra komponentregisteret. | `BR-1`, `BR-4`, `END-02`, `END-03` | **M** *(ny)* | `POST /api/inspeksjonsoppdrag` krever gyldig komponent, mottaker og beskrivelse ≥ 5 tegn (`400` ellers); felttekniker ser kun egne oppdrag, kan oppdatere status og opprette avvik koblet til `inspeksjonsoppdragId` (`TC-16`). |

---

## 3. Ikke-funksjonelle krav (`NFR-*`)

| ID | Kategori | Kravbeskrivelse | Kilde | Prioritet | Akseptansekriterium |
| :--- | :--- | :--- | :---: | :---: | :--- |
| **NFR-1** | **Sikkerhet — Autentisering & RBAC** | All tilgang (inkl. vedlegg og inspeksjonsoppdrag) krever autentisering via Spring Security-sesjon med `BCrypt`-passordhashing og sesjonsrotasjon. Serverside RBAC støtter alle 6 roller. | `BR-8`, `END-01`–`END-03` | **M** | Uautentiserte kall til `/api/avvik`, `/api/inspeksjonsoppdrag` og `/api/avvik/{id}/vedlegg/{vid}` gir `401`; uautoriserte rolleoperasjoner gir `403`. |
| **NFR-2** | **Sikkerhet — Validering, filopplasting & SQL** | All brukerinput valideres på serversiden; 100 % parameterisert SQL (`JdbcClient`); filopplasting verifiserer MIME-hviteliste, filsignatur (magic bytes), størrelse ≤ 5 MB og sanitert filnavn; feilmeldinger lekker aldri stack traces. | `BR-8`, `END-01` | **M** | SQL-injection behandles som vanlig tekst; ugyldig filtype/signatur gir `400`; nedlasting sender `X-Content-Type-Options: nosniff` (`TC-04`, `TC-14`). |
| **NFR-3** | **Dataintegritet & sterk typing (3NF)** | Relasjonsdatabasen (PostgreSQL 17) er normalisert til **3NF (9 tabeller)** med strenge datatyper, PK, FK, `NOT NULL`, `CHECK`, `ON DELETE RESTRICT` og uforanderlighetstrigger på historikk. | `BR-6`, `ADR-004`, `ADR-005`, `ADR-007`, `ADR-008` | **M** | Alle 9 tabeller migreres rent med konsoliderte Flyway `V1`+`V2`; ugyldige fremmednøkler, MIME-typer eller historikk-endringer avvises av PostgreSQL (`TC-12`, `TC-14`–`TC-16`). |
| **NFR-4** | **Personvern & syntetiske data** | Alle brukere (`@railtrack.example`), komponenter, vedlegg og avvik er 100 % fiktive; ingen hemmeligheter sjekkes inn i git. | `BR-8`, `AVV-002` | **M** | `public-repo-security`-sjekk og GitHub Push Protection passerer med 0 funn. |
| **NFR-5** | **Design & universell utforming (UU)** | Begge grensesnitt bruker Bane NORs fargeprofil (`#142B49`, `#005EB8`, `#E8F2FC`, `#FFFFFF`, `#F3F5F7`, `#202B38`), WCAG AA-kontrast (≥ 4,5:1), tastaturnavigasjon, eksplisitte etiketter og tekst/ikoner i tillegg til farger. | `BR-8`, Fargeprofil | **M** | Hovedprofil og badges ≥ 4,5:1; målt kontraststatus og kjente UU-avvik er dokumentert åpent i `docs/06-testdokumentasjon.md` §4. |
| **NFR-6** | **Vedlikeholdbarhet & kjørbarhet** | Løsningen starter rent fra klonet repo med Docker Compose + `./mvnw spring-boot:run` og verifiseres med `./mvnw test` (Testcontainers PostgreSQL 17). | `ADR-004`, `ADR-008` | **M** | Ren oppstart og 20/20 grønne tester verifisert mot konsoliderte `V1`+`V2`. |

---

## 4. Brukerhistorier (`BH-*`)

| ID | Brukerhistorie | Knyttet til krav |
| :--- | :--- | :--- |
| **BH-01** | Som **felttekniker** ønsker jeg å se mine beskrevne inspeksjons- og utbedringsoppdrag med bilder og dokumenter på mobilen, og melde avvik direkte fra oppdraget eller den inspiserte komponenten med eksakt duplikatvarsel. | `FR-1`, `FR-3`, `FR-9`, `FR-11`, `FR-13` |
| **BH-02** | Som **driftskoordinator** ønsker jeg fullstendig oversikt over alle komponenter, inspeksjonsoppdrag og avvik på tvers av Område 1–3, slik at jeg kan prioritere, beskrive oppdrag før tildeling og sende fagpersonell dit de trengs. | `FR-2`, `FR-4`, `FR-6`, `FR-13` |
| **BH-03** | Som **feltingeniør** eller **geolog** ønsker jeg å legge inn tekniske tiltak, risikovurderinger og dokumenter/bilder direkte i det eksisterende avviket, slik at hele fagkjeden jobber på samme datagrunnlag. | `FR-5`, `FR-7`, `FR-11` |
| **BH-04** | Som **kvalitetsingeniør** ønsker jeg å se historikk, vedlegg og dokumentert utførelse på et avvik og registrere kvalitetskontroll før lukking, slik at tiltak er verifisert og sporbare. | `FR-5`, `FR-6`, `FR-7`, `FR-11` |
| **BH-05** | Som **ledelse** ønsker jeg en samlet styringsoversikt med nøkkeltall, områdebelastning og 12-måneders sesongprofil per fagkategori på tvers av Område 1–3 uten manuell rapportering. | `FR-8` |
| **BH-06** | Som **driftskoordinator** ønsker jeg at all tilgang (inkludert opplasting og nedlasting av bilder/dokumenter) styres av autentisering og serverside RBAC, slik at driftsdata beskyttes. | `NFR-1`, `NFR-2`, `NFR-4` |

---

## 5. Avgrensninger til videreutvikling etter samlingsuke 49

- **Leveres i uke 49 (v2.0):** Alle funksjonelle `Must`- og `Should`-krav (`FR-1`–`FR-11`, `FR-13`, `NFR-1`–`NFR-4`, `NFR-6`, samt delvis oppfylt `NFR-5` med dokumenterte UU-avvik), inkludert alle tre vedtatte endringsbestillinger fra oppfølgingsmøtet (`END-01` bilder/dokumenter, `END-02` komponentregister, `END-03` beskrevne inspeksjons- og utbedringsoppdrag).
- **Videreutvikling etter samlingsuke 49 (`FR-12`):** Ekstern anleggsregister-synk (FDV/SAP), automatisk e-post-/push-varsling, overføring av vedleggslagring fra PostgreSQL `BYTEA` til kryptert objektlagring (S3/Blob) bak samme `VedleggLagring`-port, samt offline-synk med konfliktløsning.

---

## 6. Endringslogg for kravspesifikasjonen

| Versjon | Dato | Endring | Kilde / Begrunnelse | Status mot kunde |
| :---: | :--- | :--- | :--- | :--- |
| **1.0** | 2026-12-01 | Første fullstendige kravspesifikasjon (`FR-1`–`FR-12`, `NFR-1`–`NFR-6`, `BH-01`–`BH-06`) | Kundemøte 1 (`BR-1`–`BR-8`), prosjektvedlegg og Checkpoint 2 | Bekreftet (Teams 01.12) |
| **1.1** | 2026-12-02 | Rolletilpassede startflater (`UJ-01`–`UJ-06`), serverside dataminimering for felttekniker, myk stedsstruktur, 12-måneders sesong × fagkategori-graf og fjerning av manuelt vedleggsfelt | Egen gjennomgang + multiagent-sparring (`ADR-006`, `KI-008`, `KI-009`, `TC-13`) | Godkjent i oppfølgingsmøte 2 |
| **1.2** | 2026-12-02 | Formelle endringsbestillinger fra oppfølgingsmøtet: **`END-01`** (`FR-11` løftet til **Must**: bilder/PDF i `avvik_vedlegg`), **`END-02`** (`FR-1`/`FR-3`: normalisert `komponenter`-register, ingen ad-hoc-lokasjon, `AVV-005` lukket), **`END-03`** (`FR-4`/`FR-9`/`FR-13`: beskrevne inspeksjonsoppdrag + påkrevd `oppdragsbeskrivelse` før utsendelse av felttekniker), samt `NFR-3` utvidet til 9 tabeller i 3NF | Oppfølgingsmøte 2 ([`docs/05-oppfolgingsmote.md`](./05-oppfolgingsmote.md), `ADR-007`) | **Vedtatt for v1.2** |
