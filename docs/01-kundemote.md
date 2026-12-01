# Kundemøte 1: Behovskartlegging — Bane NOR (RailTrack)

**Oppdragsgiver:** Bane NOR *(fiktiv driftsavdeling, 45 ansatte fordelt på 3 geografiske områder)*  
**Konsulentselskap:** NordicBit Consulting  
**Deltakere (konsulent):** Willads Storm-Ritter  
**Deltakere (kunde):** *(Navn og rolle fylles ut ved møtestart)*  
**Dato:** 1. desember 2026 *(flyttet fra 30. november — se `AVV-004`)*  
**Planlagt varighet:** 10–15 minutter  
**Status:** Forberedt med Hasse-diagram for beslutningsavhengigheter (`poset`) etter multiagent-revisjon (`KI-004`) — klar for gjennomføring

---

## 1. Forretningsforståelse: Operativt triageringssystem

Utgangspunktet i Bane NOR-oppdraget er et **operativt triageringssystem for tekniske avvik**:

`Oppdagelse i felt` → `Triagering (vurdere, hindre duplikat, prioritere, tildele)` → `Utbedring og lukking (status + historikk)` → `Styringsoversikt (nøkkeltall)`

Kjerneproblemet er en **harmoneringskonflikt mellom tre roller med ulike hverdager**:
- **Felttekniker** vil registrere på under 30 sekunder med minst mulig friksjon, og se om feilen allerede er meldt.
- **Driftskoordinator** vil ha strukturerte data (område, lokasjon, kategori, prioritet, ansvarlig) for å fordele uten telefonrunder.
- **Leder** vil ha sammenlignbare nøkkeltall på tvers av alle tre områdene uten manuell sammenstilling.

---

## 2. Beslutningskart som Hasse-diagram (delvis ordning)

Et kundemøte følger ikke en fast lineær sjekkliste. Vi modellerer derfor spørsmålene som et **Hasse-diagram** (leses nedenfra og opp, kun direkte avhengigheter):
- **Noder på samme nivå** (`F1`, `F2`, `K1`, `L1`) er **uavhengige** og tas i den rekkefølgen kunden naturlig løfter temaene.
- **Kanter** viser **direkte forutsetninger** (`F2 < F2b`, `K1 < K2a/K2b`, `K1, L1 < L2`), slik at oppfølgingsspørsmål kun åpnes når undernoden krever det.
- **Toppelementet (`Z`)** samler de avklarte grenene — eller nås direkte ved 10-minutters tidsvakt.

```mermaid
flowchart BT
    S0["Nivå 0 — S0: Situasjonsbilde (30 sek) + største smerte og dagens flyt"]

    F1["Nivå 1 — F1: Felt: duplikater og minimumsfelt"]
    F2["Nivå 1 — F2: Kodeverk på tvers av 3 områder"]
    K1["Nivå 1 — K1: Eierskap til prioritet og tildeling"]
    L1["Nivå 1 — L1: Leders 2-3 nøkkeltall"]

    F2b["Nivå 2 — F2b: Mandat for felles standard (ved lokale lister)"]
    K2a["Nivå 2 — K2a: Godkjenning av lukking (hvis koordinator låser)"]
    K2b["Nivå 2 — K2b: Eskalering og historikk (hvis felt setter selv)"]
    L2["Nivå 2 — L2: Tilgang, sporbarhet og sletting/arkivering"]

    Z["Nivå 3 — Z: Topp 3 for v1 (MoSCoW) + forventning onsdag"]

    P(["Sideelement — P: v2-parkering (foto / lyd / GPS / offline)"])
    T{{"Tidsvakt 10 min -> gå direkte til Z"}}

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

    T -.-> Z
```

---

## 3. Kort åpning (`S0` — 1 min)

> *«Hei, jeg heter Willads fra NordicBit Consulting. Slik vi forstår utgangspunktet, har driftsavdelingen 45 ansatte på tre geografiske områder som i dag melder og følger opp tekniske avvik via regneark, e-post og manuell kontakt. Det gir dobbeltregistreringer, uklart ansvar, manglende historikk og tung rapportering. Før vi går i detaljer: hva er den største smerten i hverdagen i dag, og hvordan går et typisk avvik fra det oppdages i felt til det er avsluttet?»*

---

## 4. Spørsmålsbank per node (velges dynamisk fra Hub)

*Hopp over noder kunden allerede svarte på i `S0`. Ikke introduser foto, lydopptak, kart/GPS eller full offline-synk selv — parker dem i `P` kun hvis kunden tar dem opp.*

| Node | Tema | Spørsmål (med konkrete alternativer) | Ekte forgrening / konsekvens |
| :--- | :--- | :--- | :--- |
| **F1** | **Felt & duplikater** | *Oppstår dobbeltregistreringer fordi teknikerne ikke ser hva andre allerede har meldt inn? Og hva er absolutt minimum en felttekniker må registrere ute på linjen for at koordinatoren skal slippe å ringe tilbake?* | Avklarer innsyn på tvers av områder (`D1`) og obligatoriske felt (`NOT NULL`). |
| **F2** | **Kodeverk (3 områder)** | *Har de tre geografiske områdene egne lister for lokasjoner og kategorier i dag, eller bruker hele avdelingen samme inndeling — eventuelt fritekst?* | **Ja** → normaliserte oppslagstabeller. **Nei** → gå til `F2b`. |
| **F2b** | **Eierskap til standard** | *Hvis områdene bruker ulike begreper i dag — hvem har mandat til å fastsette én felles liste så ledelsen får sammenlignbare tall?* | Avklarer harmoneringsmandat og evt. administrasjonsbehov (`D2`). |
| **K1** | **Eierskap til prioritet** | *Setter feltteknikeren prioriteten selv, foreslår hen bare et nivå, eller er det alltid driftskoordinatoren som bestemmer prioritet og tildeler ansvarlig?* | **Koordinator låser** → gå til kort `K2a`. **Felt setter selv** → gå til `K2b`. |
| **K2a** | **Godkjenning av lukking** | *Siden koordinator styrer prioriteringen — må koordinator også godkjenne før et avvik lukkes, eller kan felttekniker lukke direkte?* | Avklarer statusflyt (`Utbedret → Lukket` vs. direkte `Lukket`) og gjenåpning (`D4`). |
| **K2b** | **Eskalering & historikk** | *Når felt setter prioritet selv — hvilke endringer må alltid spores i historikken, og hva skjer når et kritisk avvik blir liggende for lenge uten oppfølging?* | Avklarer uforanderlig `Historikk` (1:N) og eskaleringsbehov (`D5`). |
| **L1** | **Leders nøkkeltall** | *Når lederen henter ut oversikt — sammenligner dere først og fremst de tre områdene mot hverandre (f.eks. åpne/kritiske per område), eller ser dere på utvikling over tid?* | Avklarer eksakte SQL-aggregeringer og visning i web (`D6`). |
| **L2** | **Tilgang & sletting** | *Er det opplysninger eller handlinger dere er ekstra strenge på hvem som får se eller endre — og hvem skal eventuelt kunne slette eller arkivere et avvik?* | Avklarer RBAC-grenser og slette-/arkiveringsregel (`D3`/`D5`). |
| **Z** | **Topp 3 & avslutning** | *Hvis første versjon bare skulle løse **tre ting** skikkelig godt til torsdag — hvilke tre gir størst verdi? Og hva forventer dere å se i oppfølgingsmøtet på onsdag?* | Låser MoSCoW-prioritering og akseptanse for onsdag/torsdag. |

### Parkeringsnode (`P` — kun hvis kunden spør selv)
- **Foto / lydopptak / GPS-kart:** *«Godt innspill — jeg parkerer det i v2-listen. I første leveranse prioriterer vi en dønn solid triageringsflyt, historikk og oversikt, og bygger datamodellen slik at vedlegg/koordinater kan kobles på rent senere uten omskriving.»*
- **Dårlig dekning i tunnel/fjell:** *«Full offline-synk med konfliktløsning er for risikabelt å levere halvferdig på tre dager. I v1 sikrer vi at utfylte skjemadata ikke går tapt ved nettverksfeil med tydelig prøv-igjen-melding, og parkerer offline-kø i v2.»*

---

## 5. Strukturerte møtenotater og beslutningslogg (fylles ut under / rett etter møtet)

> **Sporbarhet:** Skill alltid tydelig mellom **hva kunden faktisk svarte** og **egne antakelser/forslag**. Kryss av status (`Dekket`, `Hoppet over — besvart i S0`, `Uavklart`).

| Node | Status | Kundens faktiske svar / sitat | Valgt gren / konsekvens for design |
| :--- | :--- | :--- | :--- |
| **S0** | | *(fylles ut)* | |
| **F1** | | *(fylles ut)* | |
| **F2 / F2b** | | *(fylles ut)* | |
| **K1** | | *(fylles ut)* | |
| **K2a / K2b** | | *(fylles ut)* | |
| **L1** | | *(fylles ut)* | |
| **L2** | | *(fylles ut)* | |
| **P (v2)** | | *(fylles ut hvis relevant)* | |
| **Z** | | *(fylles ut)* | |

### Beslutninger, avgrensninger og uavklarte spørsmål (speiler kundemøtemalen Del B)
| Avklaring | Beslutning / notat |
| :--- | :--- |
| **Avtalte prioriteringer (topp 3)** | *(fylles ut)* |
| **Avgrensninger (parkert i `P` / v2)** | *(fylles ut)* |
| **Uavklarte spørsmål / antakelser** | *(fylles ut)* |
| **Forventninger til oppfølgingsmøtet (ons 2.12)** | *(fylles ut)* |

---

## 6. Utledede forretningsbehov (`BR-*`)

*Utledes umiddelbart etter kundemøte 1 og brukes som sporbarhetsgrunnlag for `docs/02-kravspesifikasjon.md`. Kildekolonnen skal peke direkte på node (`S0`, `F1`–`Z`) og konkret sitat fra tabellen over.*

| ID | Forretningsbehov | Kilde / sitat (node) | Foreløpig MoSCoW |
| :--- | :--- | :--- | :--- |
| **BR-1** | *(Utledes etter kundemøte 1)* | | |
