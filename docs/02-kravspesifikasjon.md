# Kravspesifikasjon — RailTrack (Bane NOR)

**Konsulentselskap:** NordicBit Consulting  
**Oppdragsgiver:** Bane NOR *(fiktiv driftsavdeling, 45 ansatte på Område 1, 2 og 3)*  
**Versjon:** 1.0 (etter Kundemøte 1 og prosjektvedlegg 01.12.2026)  
**Sporbarhetsgrunnlag:** [`docs/01-kundemote.md`](./01-kundemote.md) (`BR-1`–`BR-8`), [`docs/02b-brukerreiser.md`](./02b-brukerreiser.md) (`UJ-01`–`UJ-06`), [`CONTEXT.md`](../CONTEXT.md)

---

## 1. Prioriteringsmodell (MoSCoW)

- **M — Must:** Må være implementert og verifisert i leveransen.
- **S — Should:** Viktig funksjonalitet som bør implementeres innenfor tidsrammen.
- **C — Could:** Ønskelig tilleggsfunksjonalitet dersom tiden tillater det.
- **W — Won't:** Bevisst avgrenset fra denne leveransen (v2-veikart).

---

## 2. Funksjonelle krav (`FR-*`)

| ID | Kravbeskrivelse | Kilde | Prioritet | Akseptansekriterium |
| :--- | :--- | :---: | :---: | :--- |
| **FR-1** | **Strukturert registrering av avvik:** Autentisert bruker skal kunne registrere et teknisk avvik med obligatorisk `område` (Område 1, 2 eller 3), `sted`, `kategori`, `tittel`, `beskrivelse` og foreløpig `alvorlighetsgrad` (*Lav*, *Middels*, *Høy*, *Kritisk*). Område knyttes til avviket, ikke låses til brukeren. | `BR-1` | **M** | Gyldig registrering lagres i PostgreSQL med unik ID, status `Registrert`, tidsstempel og innmelder-ID; ugyldige/tomme obligatoriske felt avvises med HTTP `400` og forståelig feilmelding uten lagring. |
| **FR-2** | **Samlet avviksoversikt med søk, filtrering og sortering:** Systemet skal vise én samlet oversikt over avvik på tvers av Område 1–3 med søk på tekst/sted, filtrering på område, status, kategori og alvorlighetsgrad, samt sortering på alvorlighetsgrad og opprettelsestidspunkt. | `BR-2` | **M** | Valg av f.eks. `Område 2` + `Status = Registrert` returnerer kun matchende avvik fra SQL-spørring; fjerning av filter gjenoppretter full liste; tomt treff viser tydelig tom-tilstand. |
| **FR-3** | **Varsel om mulige duplikater:** Ved registrering av nytt avvik skal systemet søke via SQL blant åpne avvik (`status <> 'Lukket' AND arkivert = FALSE`) i samme område der `sted` matcher (delvis/case-insensitivt) eller samme `kategori` er meldt siste 14 dager, og varsle brukeren før innsending. | `BR-3` | **M** | Når det allerede finnes et åpent avvik i samme område og sted/kategori, returnerer `GET /api/avvik/duplikater` treff og brukergrensesnittet viser tydelig duplikatvarsel med lenke til eksisterende avvik samt mulighet til å bekrefte ny registrering. |
| **FR-4** | **Prioritering og tildeling av ansvar på tvers av områder:** Driftskoordinator skal kunne endre `alvorlighetsgrad` og tildele `ansvarlig` fagperson til et avvik — uavhengig av hvilket område fagpersonen arbeider i til vanlig. Tildeling setter automatisk status fra `Registrert` til `Tildelt`. | `BR-4` | **M** | Driftskoordinator kan oppdatere alvorlighetsgrad og ansvarlig via `PATCH /api/avvik/{id}` med HTTP `200`; felttekniker som prøver samme operasjon avvises på serversiden med HTTP `403`. |
| **FR-5** | **Felles tverrfaglig arbeidsflate (faglige vurderinger):** Alle faggrupper (*Felttekniker, Feltingeniør, Geolog, Kvalitetsingeniør, Driftskoordinator*) skal kunne registrere strukturerte faglige vurderinger (type: *Teknisk tiltak*, *Geologisk risiko*, *Kvalitetskontroll*, *Utført arbeid*) knyttet til samme avvik uten å opprette parallelle registreringer. | `BR-5` | **M** | `POST /api/avvik/{id}/vurderinger` lagrer vurderingen med forfatter, rolle, vurderingstype og tidsstempel; vurderingen vises kronologisk i detaljvisningen av avviket i både web og mobil. |
| **FR-6** | **Statusflyt og kontrollert lukking:** Et avvik skal følge lovlige statusoverganger (*Registrert → Tildelt → Under vurdering → Under utbedring → Til kontroll → Lukket*; tilbakesending fra *Til kontroll* til *Under utbedring* tillates). Tildeling/vurdering/utbedring oppdateres av koordinator og tildelt fagpersonell; lukking krever driftskoordinator (konfigurerbar støtte for feltingeniør avklares onsdag). | `BR-6` | **M** | Gyldig statusovergang persisteres; ugyldig verdi eller ulovlig hopp (f.eks. *Registrert → Lukket* uten mellomsteg) avvises med `400`; uautorisert lukking avvises med `403`. |
| **FR-7** | **Uforanderlig endringshistorikk:** Enhver endring av `status`, `alvorlighetsgrad`, `ansvarlig` eller `arkivert` skal automatisk registreres som en ny, uforanderlig rad i `avvik_historikk` med hvem som endret, felt, gammel verdi, ny verdi og tidsstempel. | `BR-6` | **M** | Etter status- og alvorlighetsgradsendring returnerer `GET /api/avvik/{id}/historikk` kronologisk sporbar logg uten at tidligere historikk overskrives eller slettes. |
| **FR-8** | **Ledelsesoversikt og nøkkeltall:** Ledelse, driftskoordinator og kvalitetsingeniør skal ha et samlet oversiktsbilde med nøkkeltall per område (totalt åpne avvik, kritiske avvik og fordeling per status; kategori-fordeling som `Should`) beregnet direkte via SQL `GROUP BY`. | `BR-7` | **M** | `GET /api/statistikk` returnerer aggregerte tall via SQL `GROUP BY`; når et nytt kritisk avvik registreres i Område 2, øker telleren for Område 2 og kritiske avvik umiddelbart ved oppdatering. |
| **FR-9** | **Selvstendig mobil brukerflyt (PWA) for feltbruk:** Feltteknikere skal ha en egen mobiltilpasset applikasjon (`/felt/`) med berøringsvennlige valg, rask registrering av avvik, duplikatvarsel og enkel oppdatering av utførte tiltak mot samme REST API. | `BR-8` | **M** | Et avvik registrert i mobil-PWA (`/felt/`) lagres via `POST /api/avvik` og er umiddelbart synlig i Vaadin-webapplikasjonen uten ny synkronisering. |
| **FR-10** | **Kontrollert arkivering av feilregistrering (uten å bryte historikk):** Driftskoordinator skal kunne kalle `DELETE /api/avvik/{id}` for å myk-arkivere (`arkivert = TRUE`) en feilregistrering slik at den skjules fra aktive lister, mens raden og `avvik_historikk` bevares uforanderlig (`ON DELETE RESTRICT` på historikk/vurderinger). | `BR-6`, `BR-8` | **S** | `DELETE /api/avvik/{id}` returnerer `204` for driftskoordinator, setter `arkivert = TRUE`, logger arkivering i `avvik_historikk`, og skjuler avviket fra standardlisten; felttekniker får `403`. |
| **FR-11** | **Bildevedlegg ved feltregistrering:** Mulighet for å laste opp binære bilder fra mobilkamera til skylagring og knytte dem til et avvik. | `BR-1`, Vedlegg §2/§4 | **C** | Datamodellen klargjøres med `vedlegg_ref`; full binær filopplasting implementeres kun dersom tid tillater, ellers v2. |
| **FR-12** | **E-postvarsling, automatisk eskalering og full offline-synk:** Automatisk utsending via Outlook/SMTP, automatisk frist-eskalering og konfliktløsende offline-kø. | `BR-1`, `BR-6` | **W** | Bevisst avgrenset til v2 (automatisk eskalering kan håndteres som kontrollert endringsbestilling onsdag dersom kunden bestiller det). |

---

## 3. Ikke-funksjonelle krav (`NFR-*`)

| ID | Kategori | Kravbeskrivelse | Kilde | Prioritet | Akseptansekriterium |
| :--- | :--- | :--- | :---: | :---: | :--- |
| **NFR-1** | **Sikkerhet — Autentisering & RBAC** | All tilgang krever autentisering via Spring Security-sesjon (felles cookie for både Vaadin og `/api/*` + `/felt/`) med `BCrypt`-passordhashing. Serverside RBAC støtter alle 6 roller (minst 3 demonstreres aktivt: *Felttekniker*, *Driftskoordinator*, *Ledelse*). | `BR-8` | **M** | Uautentiserte kall til `/api/avvik` gir `401`; felttekniker som kaller koordinator-operasjon gir `403`; passord lagres aldri i klartekst. |
| **NFR-2** | **Sikkerhet — Validering, SQL & feilhåndtering** | All brukerinput valideres på serversiden; alle SQL-spørringer bruker parameteriserte spørringer; feilmeldinger lekker aldri stack traces eller intern databasestruktur. | `BR-8` | **M** | SQL-injection-strenger i søk/registrering behandles som vanlig tekst; valideringsfeil gir strukturert JSON (`400`) uten stack trace. |
| **NFR-3** | **Dataintegritet & sterk typing** | Relasjonsdatabasen (PostgreSQL) skal være normalisert til 3NF (6 tabeller) med strenge datatyper, PK, FK, `NOT NULL`, `CHECK` og `ON DELETE RESTRICT` på historikk/vurderinger. | `BR-6`, `ADR-004`, `ADR-005` | **M** | Forsøk på å sette inn ugyldig `omrade_id`, ugyldig `status` eller `NULL` i obligatorisk felt avvises på databasenivå. |
| **NFR-4** | **Personvern & syntetiske data** | Alle brukere, e-postadresser (`@railtrack.example`), steder og avvik skal være 100 % fiktive; ingen hemmeligheter sjekkes inn i git. | `BR-8`, `AVV-002` | **M** | `public-repo-security`-sjekk og GitHub Push Protection passerer med 0 funn. |
| **NFR-5** | **Design & universell utforming (UU)** | Begge grensesnitt skal bruke Bane NORs fargeprofil fra vedlegget (`#142B49`, `#005EB8`, `#E8F2FC`, `#FFFFFF`, `#F3F5F7`, `#202B38`), oppfylle WCAG AA-kontrast (min. 4,5:1 for vanlig tekst), ha tastaturnavigasjon, eksplisitte etiketter, samt tekst/ikoner i tillegg til statusfarger. | `BR-8`, Fargeprofil | **M** | Kontrastforhold ≥ 4,5:1, tastaturnavigasjon (Tab/Enter) og alle UI-tilstander (*Loading, Empty, Error, Success*) skal verifiseres i testprotokollen (`docs/06-testdokumentasjon.md`). |
| **NFR-6** | **Vedlikeholdbarhet & kjørbarhet** | Løsningen skal kunne startes rent fra klonet repo med dokumentert oppsett i `README.md` (Docker Compose for PostgreSQL + `./mvnw spring-boot:run`) og verifiseres med automatiske tester (`./mvnw test`). | `ADR-004` | **M** | Ren oppstart og komplett grønn testsuite verifisert mot ren PostgreSQL-database. |

---

## 4. Brukerhistorier (`BH-*`)

| ID | Brukerhistorie | Knyttet til krav |
| :--- | :--- | :--- |
| **BH-01** | Som **felttekniker** ønsker jeg å registrere et teknisk avvik raskt fra mobilen og få varsel hvis et lignende avvik allerede er åpent i området, slik at jeg slipper dobbeltregistrering på tvers av skift. | `FR-1`, `FR-3`, `FR-9` |
| **BH-02** | Som **driftskoordinator** ønsker jeg å se alle innmeldte avvik på tvers av Område 1–3, filtrere/sortere dem, sette alvorlighetsgrad og tildele ansvarlig fagperson, slik at de mest kritiske avvikene løses først. | `FR-2`, `FR-4`, `FR-6` |
| **BH-03** | Som **feltingeniør** eller **geolog** ønsker jeg å legge inn tekniske tiltak eller geologiske risikovurderinger direkte i det eksisterende avviket, slik at hele fagkjeden jobber på samme datagrunnlag. | `FR-5`, `FR-7` |
| **BH-04** | Som **kvalitetsingeniør** ønsker jeg å se historikk og dokumentert utførelse på et avvik og registrere kvalitetskontroll før lukking, slik at tiltak er verifisert og sporbare. | `FR-5`, `FR-6`, `FR-7` |
| **BH-05** | Som **ledelse** ønsker jeg en samlet oversikt med nøkkeltall for åpne og kritiske avvik fordelt på Område 1, 2 og 3, slik at jeg har styringsoversikt uten manuell rapportering. | `FR-8` |
| **BH-06** | Som **driftskoordinator** ønsker jeg at kun autentiserte brukere har tilgang, og at sensitive handlinger styres etter rolle på serversiden, slik at driftsdata beskyttes mot uautoriserte endringer. | `NFR-1`, `NFR-2`, `NFR-4` |

---

## 5. Avgrensninger og punkter til oppfølgingsmøtet onsdag

- **Bevisst avgrenset fra v1:** Outlook/SMTP-integrasjon, full binær bildelagring i sky (felt klargjøres i datamodellen), kart/GPS-integrasjon og offline-synk med konfliktløsning (`FR-12`).
- **Avklares med kunde i oppfølgingsmøtet onsdag 2. desember (vedlegg §6):**
  1. Endelig regel for hvem som kan endre alvorlighetsgrad, godkjenne tiltak og lukke avvik (kun driftskoordinator, eller også feltingeniør).
  2. Hvilke opplysninger som eventuelt skal skjermes per faggruppe.
  3. Ønsket regel/terskel for automatisk duplikatvarsling.
