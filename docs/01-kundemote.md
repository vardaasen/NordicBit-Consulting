# Kundemøte 1: Behovskartlegging — Bane NOR (RailTrack)

**Oppdragsgiver:** Bane NOR *(fiktiv driftsavdeling, 45 ansatte på tvers av Område 1, Område 2 og Område 3)*  
**Konsulentselskap:** NordicBit Consulting  
**Deltakere (konsulent):** Willads Storm-Ritter  
**Deltakere (kunde):** Kunde (Bane NOR — simulert av faglærer)  
**Dato:** 1. desember 2026 kl. 11:05–11:26 *(flyttet fra 30. november — se `AVV-004`)*  
**Kilder:** Muntlig kundemøte (rånotater i lokal `backlog/log-kundemote-1.json`) + utleverte prosjektvedlegg (`BaneNOR RailTrack FSV.pdf`, `BaneNOR fargeprofil.pdf`)  
**Status:** Gjennomført og dokumentert — oppsummering sendt til kunde for bekreftelse

---

## 1. Forretningsforståelse: Operativt triageringssystem på tvers av skift og fag

Kundemøtet og prosjektvedlegget bekreftet at RailTrack skal løse et **operativt triagerings- og samarbeidsproblem**:
- I dag havner alle tekniske avvik som **fritekst i én felles, åpen Outlook e-postpool** uten struktur på område, sted eller kategori.
- Forskjellige **skift i felt** registrerer samme avvik flere ganger fordi det ikke finnes noe felles avviksregister eller varsling om mulige duplikater.
- **Seks faggrupper** samarbeider om samme avvik på tvers av **Område 1, 2 og 3** (*Felttekniker, Feltingeniør, Geolog, Kvalitetsingeniør, Driftskoordinator og Ledelse*). Område knyttes til selve avviket, ikke låses til brukeren.
- I dag finnes det **ingen mulighet for prioritering** og **ingen samlet oversikt for ledelsen**.

---

## 2. Oppdatert Hasse-diagram etter avklaring (før → etter møtet)

Fargekoding etter gjennomført kundemøte og vedlegg:
- **Grønn (`✓`)** = Avklart i møtet og/eller prosjektvedlegget (`BaneNOR RailTrack FSV.pdf`)
- **Grå (`–`)** = Utelukket/lukket gren
- **Gul (`?`)** = Åpen detalj som tas med til avklaring i oppfølgingsmøtet onsdag 2. desember (jf. vedlegget §6)

```mermaid
flowchart BT
    S0["✓ N0 — S0: Åpen Outlook-pool, fritekst, duplikater på tvers av skift, 6 faggrupper"]

    F1["✓ N1 — F1: Felles arbeidsflate + varsel om mulige duplikater på tvers av skift"]
    F2["✓ N1 — F2: Område 1-3 på avvik (ikke bruker), sted, kategori, alvorlighetsgrad"]
    K1["✓ N1 — K1: Driftskoordinator fordeler/prioriterer på tvers av områder; 6 roller"]
    L1["✓ N1 — L1: Ledelsen får samlet status, kritiske avvik og nøkkeltall (fra ingen oversikt)"]

    F2b["– N2 — F2b: Lukket (felles struktur fastsatt i vedlegg)"]
    K2a["✓/? N2 — K2a: Kvalitetskontroll + lukking (Koordinator / Feltingeniør — bekreftes ons)"]
    K2b["– N2 — K2b: Lukket via K1 (koordinator triagerer; historikk uansett påkrevd)"]
    L2["? N2 — L2: Skjerming av sensitive data, endring av alvorlighetsgrad og sletteregel (ons)"]

    Z["✓ N3 — Z: Enkel, strukturert v1-prototype som erstatter Outlook-poolen + Bane NOR fargeprofil"]

    P(["Side — P: Vedlegg/bilder og avansert varsling (modell klar for v2)"])

    S0 --- F1
    S0 --- F2
    S0 --- K1
    S0 --- L1

    F2 --- F2b
    K1 --- K2a
    K1 --- K2b
    K1 --- L2
    L1 --- L2

    F1 --- Z
    F2b --- Z
    K2a --- Z
    K2b --- Z
    L2 --- Z

    classDef done fill:#E6F4EA,stroke:#137333,color:#0D652D,stroke-width:2px;
    classDef skip fill:#F1F3F4,stroke:#9AA0A6,color:#5F6368,stroke-dasharray: 4 4;
    classDef open fill:#FEF7E0,stroke:#B06000,color:#7A4100,stroke-width:2px;
    classDef side fill:#E8F2FC,stroke:#005EB8,color:#142B49;

    class S0,F1,F2,K1,L1,Z done;
    class F2b,K2b skip;
    class K2a,L2 open;
    class P side;
```

---

## 3. Referat og beslutningslogg (skiller bekreftede behov fra antakelser)

| Node | Status | Kundens faktiske svar / vedlegg | Konsekvens for krav og datamodell |
| :--- | :--- | :--- | :--- |
| **S0** | Dekket | Alt ligger i Outlook e-postpool og regneark; kommunikasjon er manuell. Forskjellige skift i felt dobbeltregistrerer avvik. 6 faggrupper samarbeider (felttekniker, feltingeniør, geolog, kvalitetsingeniør, driftskoordinator, ledelse). Ingen prioritering i dag. | Én felles database og arbeidsflate som erstatter Outlook-poolen; felles avvik på tvers av alle faggrupper. |
| **F1** | Dekket | Bekreftet: alle avvik ligger åpent i samme Outlook-pool uten oversikt på tvers av skift. Vedlegg §5 krever varsling om mulige duplikater. | Felles avviksliste synlig på tvers av skift/områder + automatisk duplikatsjekk ved registrering. |
| **F2** | Dekket | I dag kun fritekst uten faste felter for område, sted eller kategori. Vedlegg §1 & §5 fastsetter **Område 1, 2 og 3** knyttet til avviket (ikke låst til bruker), samt sted, kategori, beskrivelse, alvorlighetsgrad og status. | Normaliserte tabeller for `omrader` og `kategorier`; fremmednøkkel `omrade_id` på `avvik` (ikke låst på `brukere`). |
| **F2b** | Lukket | Felles standard fastsatt gjennom prosjektvedlegget. | Ikke nødvendig med eget harmoneringsmøte i v1. |
| **K1** | Dekket | Driftskoordinator tildeler oppgaver og prioriterer på tvers av områder. Feltingeniør vurderer tekniske tiltak i felt; geolog vurderer grunnforhold/rasfare; kvalitetsingeniør verifiserer dokumentasjon. | Rollebasert tilgangsstyring (RBAC) + egen tabell `faglige_vurderinger` (1:N mot `avvik`) for tverrfaglig samarbeid i samme avvik. |
| **K2a** | Delvis / avklares ons | I muntlig møte nevnte kunde at feltingeniør styrer i felt og kan lukke; vedlegg §4–5 angir at kvalitetsingeniør kontrollerer dokumentasjonen og driftskoordinator lukker etter faglig avklaring. | I v1-prototypen kan driftskoordinator (og evt. feltingeniør via konfigurerbar RBAC) lukke avvik; endelig regel bekreftes i oppfølgingsmøtet onsdag (§6). |
| **K2b** | Lukket | Driftskoordinator styrer triagering, men historikk er uansett et kjernekrav i vedlegg §4–5. | Uforanderlig `avvik_historikk`-tabell (1:N mot `avvik`) for alle status-, alvorlighetsgrads- og tildelingsendringer. |
| **L1** | Dekket | Ledelsen har i dag ingen samlet oversikt og ønsker status, kritiske avvik, utvikling og nøkkeltall på tvers av Område 1–3. | Ledelsesoversikt med SQL-aggregeringer per område, status og alvorlighetsgrad. |
| **L2** | Avklares ons | Vedlegg §3 & §6: Tilgang til endring, godkjenning og sensitiv informasjon styres etter rolle og tjenstlig behov; eksakt skjermingsregel og hvem som kan endre alvorlighetsgrad/slette avklares i oppfølgingsmøtet onsdag. | Serverside RBAC håndheves i v1 (minst 2–3 demonstrerte roller + støtte for alle 6 i datamodellen); enkel å justere etter onsdag. |
| **Z** | Dekket | Kunden ønsker det **enkelt** og løst direkte mot det beskrevne problemet — med Bane NORs fargeprofil (`#142B49`, `#005EB8`, `#E8F2FC`, `#FFFFFF`, `#F3F5F7`, `#202B38`) og WCAG AA-kontrast. | Fokusert, solid MVP med mobil feltflyt + web administrasjon/ledelse, klar for demo onsdag. |

### Avgrensninger og åpne punkter til oppfølgingsmøtet onsdag 2. desember (vedlegg §6)
| Kategori | Beslutning / avklaring |
| :--- | :--- |
| **Avklart i v1** | Felles arbeidsflate for Område 1–3, strukturert registrering, søk/filtrering/sortering, duplikatvarsel, tildeling, faglige vurderinger i samme avvik, historikk, rollebasert tilgang, mobil feltflyt + web oversikt, og fargeprofilen fra vedlegget. |
| **Avgrensning (v2)** | Ekte e-postutsending/Outlook-integrasjon, full binær bildelagring i sky (felt/referanse klargjøres i datamodellen), og full offline-synk med konfliktløsning. |
| **Avklares i oppfølgingsmøtet ons 2.12** | 1) Eksakt regel for endring av alvorlighetsgrad, godkjenning av tiltak og lukking (kun driftskoordinator eller også feltingeniør). 2) Hvilke opplysninger som skal skjermes per rolle. 3) Ønsket regel/terskel for duplikatvarsling. |

---

## 4. Utledede forretningsbehov (`BR-*`)

Alle sentrale krav i `docs/02-kravspesifikasjon.md` spores direkte tilbake til disse åtte dokumenterte forretningsbehovene:

| ID | Forretningsbehov | Kilde (møte / vedlegg) | Prioritet (MoSCoW) |
| :--- | :--- | :--- | :---: |
| **BR-1** | Erstatte dagens fritekst-baserte Outlook e-postpool med strukturert registrering av tekniske avvik (område 1–3, sted, kategori, beskrivelse, alvorlighetsgrad, status), der område knyttes til avviket og ikke brukeren. | `S0`, `F2`, Vedlegg §1 & §5 | Must |
| **BR-2** | Én samlet, søkbar, filtrerbar og sorterbar avviksoversikt på tvers av Område 1–3 og skift. | `S0`, `F1`, Vedlegg §5 | Must |
| **BR-3** | Automatisk varsling om mulige duplikater ved registrering for å hindre dobbeltregistrering mellom skift. | `S0` («registrert flere ganger av forskjellige skift»), `F1`, Vedlegg §5 | Must |
| **BR-4** | Prioritering og tildeling av ansvar på tvers av geografiske områder utført av driftskoordinator. | `S0` («Ingen mulighet for prioritering»), `K1`, Vedlegg §2 & §4 | Must |
| **BR-5** | Felles tverrfaglig arbeidsflate på samme avvik (faglige vurderinger fra feltingeniør, geolog, kvalitetsingeniør og utførte tiltak fra felttekniker) uten å opprette parallelle registreringer. | `S0` («5-6 grupper som samarbeider»), Vedlegg §2, §3 & §4 | Must |
| **BR-6** | Sporbar, uforanderlig historikk for status-, alvorlighetsgrads- og tildelingsendringer samt kontrollert lukking. | `K2a`, Vedlegg §4 & §5 | Must |
| **BR-7** | Samlet ledelsesoversikt med nøkkeltall (status, kritiske avvik, fordeling per område) uten manuell sammenstilling. | `L1` («Ledelsen ønsker oversikt fra ingen oversikt»), Vedlegg §2 & §4 | Must |
| **BR-8** | Rollebasert tilgangsstyring og sikker databehandling tilrettelagt for både mobil bruk i felt og web på kontor, med Bane NORs fargeprofil og universell utforming (WCAG AA). | `S0` («alt spredt og åpent»), Vedlegg §3, §5 & Fargeprofil | Must |

> **Skriftlig verifisering (Teams, 01.12.2026):** Kort oppsummering av situasjonsbildet, felles arbeidsflate på tvers av Område 1–3, fargeprofil og plan for første prototype ble sendt til kunden på Teams og positivt bekreftet (*«Bra jobbet i dag. Blir under samlingsøkta i morgen»*). Oppfølgingsmøte er satt opp onsdag 2. desember fra kl. 12:30.
