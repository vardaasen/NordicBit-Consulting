# Oppfølgingsmøte og endringshåndtering — RailTrack (Bane NOR)

*Strukturert etter Fagskolen i Vikens mal (`Oppfølgingsmøte MAL FSV PRG`, Del B side 5–7).*

---

## 1. Møteinformasjon

| Felt | Verdi |
| :--- | :--- |
| **Prosjektnavn / virksomhet** | RailTrack — Bane NOR *(fiktiv driftsavdeling, Område 1–3)* |
| **Konsulentselskap / deltaker** | NordicBit Consulting — Willads Storm-Ritter (Solo) |
| **Dato / tidspunkt** | Onsdag 2. desember 2026 (fra kl. 12:30) |
| **Møteleder / referent** | Willads Storm-Ritter |
| **Kunderepresentanter** | *(Fylles ut i møtet)* |
| **Sporbarhetsgrunnlag** | [`docs/01-kundemote.md`](./01-kundemote.md), [`docs/02-kravspesifikasjon.md`](./02-kravspesifikasjon.md), [`docs/02b-brukerreiser.md`](./02b-brukerreiser.md), `AVV-005` |

---

## 2. Kjøreplan (anbefalt 15–18 min)

| Tid | Aktivitet | Fokus |
| :---: | :--- | :--- |
| **2 min** | Oppsummering av avtalte behov (`BR-1`–`BR-8`) | Ramme inn visningen som **kjørende prototype v1** (ikke låst design) for å bekrefte retning og brukerreiser |
| **5–6 min** | Live demonstrasjon av helhetsflyt *(skjermbilder som reserve)* | 1. **Felttekniker (`/felt/`, `UJ-01`):** Registrering med stedsforslag + automatisk duplikat-/sammenhengsvarsel + *Mine oppdrag* (dataminimering på serversiden)<br>2. **Driftskoordinator (`/web/`, `UJ-02`):** Triage-stripe (*Ikke tildelt*, *Kritiske*, *Til kontroll*), prioritering og tildeling av oppdrag til felttekniker/spesialist<br>3. **Fagspesialister (`UJ-03`–`UJ-05`):** Fokusert fagkø uten styringsstøy (Geolog / Kvalitetsingeniør) + vurdering på samme avvik og uforanderlig historikk<br>4. **Ledelse (`/web/ledelse`, `UJ-06`):** Lander rett på nøkkeltall per område + 7-dagers trend (fortid → fremtid) |
| **4 min** | Kundens tilbakemeldinger og avklaringer (`A1`–`A5`) | Diskuter arbeidsdeling (Modell A vs. B), lokasjonskodeverk i felt (`AVV-005`), lukkerettigheter og duplikatterskel |
| **4 min** | Krav, endringsbestillinger (`END-*`) og prioritering | Bekreft hva som tas inn før torsdagens presentasjon og hva som plasseres i videreutvikling (v2) |
| **2 min** | Beslutninger og neste steg | Oppsummer avtalte endringer og forventninger til torsdagens salgspitch |

---

## 3. Avklaringspunkter før endelig låsing (`A1`–`A5`)

| # | Tema | Konkret spørsmål til kunden | Beslutning i møtet |
| :---: | :--- | :--- | :--- |
| **A1** | **Rolletilpasning og skjerming (`UJ-01`–`UJ-06`)** | Vi demonstrerer rolletilpassede startflater der felttekniker kun ser egne oppdrag/innmeldinger + steds-/duplikatkontroll, fagfolk får fokusert fagkø og ledelse lander på nøkkeltall/trender. Ønsker dere **Modell A** (streng avgrensning) eller **Modell B** (fokusert startflate med valgfri knapp «Vis alle aktive avvik» for fagpersoner)? | *(Fylles ut i møtet)* |
| **A2** | **Lokasjonsstruktur i felt (`AVV-005`)** | Siden møte 1 var med ledelsen, har vi valgt «myk struktur» (faste områder + forslag fra kjente steder + fri tekst). Bruker feltteknikerne km-merking, stasjonsnavn eller faste objekt-ID-er i praksis, og har dere et anleggsregister RailTrack bør integreres mot i v2? | *(Fylles ut i møtet)* |
| **A3** | **Endring av alvorlighetsgrad og lukking** | Skal kun **Driftskoordinator** kunne endre alvorlighetsgrad og lukke avvik, eller skal **Feltingeniør** også ha rettighet til å lukke etter kvalitetskontroll? | *(Fylles ut i møtet)* |
| **A4** | **Terskel for duplikat- og sammenhengsvarsel** | I prototypen varsles åpne avvik i samme område ved treff på sted eller samme kategori siste 14 dager (med skille mellom *Mulig duplikat* og *Relatert sted*). Ønsker dere strengere eller bredere regel? | *(Fylles ut i møtet)* |
| **A5** | **Sesongstyring, gruppering og personvern (`UJ-06`, AML/GDPR)** | Styringsoversikten viser **12-måneders sesongprofil mot årsnormal** (vinter/vårsmelting/sommer/høst) og sammenligning mot samme sesong i fjor — aggregert på område- og fagnivå (ikke individmåling, jf. AML/GDPR). (1) Bruker dere disse fagkategoriene eller et eget internt kodeverk? (2) Er fri flyt over Område 1–3 planlagt ressursdeling eller brannslukking? | *(Fylles ut i møtet)* |

> **Konsulentnotat — løftes kun dersom kunden selv spør (unngår omfangsglidning):**
> - **Bildevedlegg (`FR-11` Could):** Bevisst utelatt fra registreringsskjemaet i v1 for å sikre rent skjema og unngå uferdig filopplasting/EXIF-risiko; `vedlegg_ref` ligger klargjort i database og API dersom kunden prioriterer det.
> - **GPS-assistert stedsvalg (v2-forslag til rapport/salgspitch):** Automatisk forslag med manuell bekreftelse er vurdert, men avgrenset fra v1 grunnet manglende kartkobling til km-punkter, tunneldekning og personvern.

---

## 4. Status og kundetilbakemelding (Del B / 01)

| Tema | Status / kundens svar i møtet |
| :--- | :--- |
| **Status siden kundemøte 1** | Kravspesifikasjon (`FR-1`–`FR-12`), brukerreiser (`UJ-01`–`UJ-06`), 3NF PostgreSQL 17-database, REST API med BCrypt/RBAC, Vaadin Web, Mobil-PWA (`/felt/`) og 12/12 automatiserte integrasjonstester er ferdigstilt og kvalitetssikret (Checkpoint 2 og 3). |
| **Demonstrerte funksjoner** | Mobil feltregistrering med stedsforslag og duplikat-/sammenhengsvarsel, *Mine oppdrag* med serverside dataminimering, driftskoordinering med triage-stripe og oppdragstildeling, tverrfaglige vurderinger i samme avvik, uforanderlig historikk (PostgreSQL-trigger), og ledelsesoversikt med 7-dagers trend. |
| **Kundens tilbakemelding** | *(Fylles ut i møtet)* |
| **Feil og mangler** | *(Fylles ut i møtet)* |
| **Data, sikkerhet og personvern** | 100 % fiktive data (`@railtrack.example`), BCrypt, sesjonsrotasjon, parameterisert SQL, serverside RBAC og dataminimering for felttekniker. *(Noter eventuelle kundekommentarer i møtet.)* |
| **Endringer og uavklarte spørsmål** | *(Fylles ut i møtet)* |

---

## 5. Kravoppfølging (Del B / 02)

| ID | Krav (kort) | Prioritet | Status før møtet | Kundens respons / neste steg |
| :--- | :--- | :---: | :--- | :--- |
| **FR-1** | Strukturert registrering av avvik (Område 1–3, sted, kategori, alvorlighet) | **M** | Oppfylt (Web + Mobil + `TC-03`) | *(Fylles ut)* |
| **FR-2** | Samlet oversikt med søk, filtrering og sortering | **M** | Oppfylt (`TC-04`) + rolletilpasset | *(Fylles ut)* |
| **FR-3** | Varsel om mulige duplikater og relaterte avvik på samme sted | **M** | Oppfylt (`TC-05`) + stedsforslag | *(Fylles ut)* |
| **FR-4** | Prioritering og tildeling av oppdrag på tvers av områder | **M** | Oppfylt (`TC-06`, `TC-07`, `TC-13`) | *(Fylles ut)* |
| **FR-5** | Felles tverrfaglig arbeidsflate (faglige vurderinger i samme avvik) | **M** | Oppfylt (`TC-08`) | *(Fylles ut)* |
| **FR-6** | Lovlige statusoverganger og kontrollert lukking | **M** | Oppfylt (`TC-07`) — endelig lukkerolle avklares (`A3`) | *(Fylles ut)* |
| **FR-7** | Uforanderlig endringshistorikk (inkl. PostgreSQL-trigger) | **M** | Oppfylt (`TC-07`, `TC-09`, `TC-12`) | *(Fylles ut)* |
| **FR-8** | Ledelsesoversikt med nøkkeltall og 7-dagers trend | **M** | Oppfylt (`TC-10`, `TC-13`) | *(Fylles ut)* |
| **FR-9** | Selvstendig mobil brukerflyt (PWA `/felt/`) mot felles API | **M** | Oppfylt (`TC-11`, `TC-13`) | *(Fylles ut)* |
| **FR-10** | Myk arkivering av feilregistrering uten å slette historikk | **S** | Oppfylt (`TC-09`) | *(Fylles ut)* |
| **FR-11** | Bildevedlegg ved feltregistrering | **C** | Datamodell klargjort (`vedlegg_ref`); ikke i v1-UI | *(Fylles ut)* |
| **FR-12** | E-postvarsling, automatisk eskalering, GPS/offline-synk | **W** | Bevisst avgrenset til v2 | *(Fylles ut)* |

---

## 6. Endringsbestillinger (`END-*`), konsekvensanalyse og handlingsplan (Del B / 03)

| ID | Beskrivelse av endringsbestilling | Kilde | Konsekvens (DB / API / Web / Mobil / Tid) | Beslutning | Sporing |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **END-01** | *(Registreres i møtet)* | Oppfølgingsmøte | *(Vurderes)* | *(Vedtas / v2)* | — |

### Handlingsplan etter oppfølgingsmøtet (onsdag ettermiddag → torsdag)

| Arbeidsoppgave | Ansvarlig | Frist / status |
| :--- | :--- | :--- |
| Oppdatere kravspesifikasjon og `docs/05-oppfolgingsmote.md` etter møtet | Willads | Onsdag 2. des. |
| Implementere vedtatte endringsbestillinger (`END-*`) og ev. justere RBAC | Willads | Onsdag 2. des. |
| Utvide automatiske tester, manuell UU-sjekk og ferdigstille `docs/06-testdokumentasjon.md` | Willads | Torsdag morgen 3. des. |
| Gjennomføre Checkpoint 4 (slutt-revisjon + `public-repo-security`) | Willads + `claude` | Torsdag 3. des. |
| Ferdigstille salgspitch og 15 min live demo (`docs/07-salgspitch.*`) | Willads | Torsdag 3. des. |
