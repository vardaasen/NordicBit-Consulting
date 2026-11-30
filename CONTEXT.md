# RailTrack — Domenespråk (Bane NOR)

> **Status:** Foreløpig utkast før kundemøte 1 (30.11.2026). Terminologien verifiseres og justeres mot kundens eget fagspråk etter behovskartleggingen.

Domenespråk for digital håndtering av tekniske avvik i en fiktiv driftsavdeling i Bane NOR med 45 ansatte fordelt på tre geografiske områder.

## Language

### Organisasjon og geografi

**Driftsavdeling**:
Den fiktive avdelingen i Bane NOR (45 ansatte) som har ansvar for registrering, oppfølging og utbedring av tekniske avvik.
_Avoid_: Bedrift, firma, enhet

**Område**:
Ett av de tre geografiske driftsområdene som driftsavdelingen er inndelt i.
_Avoid_: Sone, distrikt, avdeling, filial

**Lokasjon**:
Et konkret geografisk sted, anlegg eller strekningspunkt innenfor et område der et teknisk avvik oppstår.
_Avoid_: Adresse, stedspunkt, plass

### Brukere og roller

**Felttekniker**:
Operativ medarbeider ute i felt som oppdager, registrerer og oppdaterer status på tekniske avvik via mobilløsningen.
_Avoid_: Montør, arbeider, vanlig bruker, sluttbruker

**Driftskoordinator**:
Medarbeider i administrasjonen som vurderer innmeldte avvik, setter prioritet, fordeler oppgaver til feltteknikere og følger opp fremdrift via webløsningen.
_Avoid_: Admin, superbruker, saksbehandler, sjef

**Leder**:
Ansvarlig for driftsavdelingen som trenger samlet oversikt, nøkkeltall, trender og rapportering på tvers av områder og perioder.
_Avoid_: Direktør, eier, toppbruker

### Avvik og livssyklus

**Avvik**:
En registrert teknisk feil, mangel eller uønsket tilstand ved en lokasjon som krever oppfølging og utbedring.
_Avoid_: Sak, ticket, hendelse, issue, bug

**Prioritet**:
Klassifisering av hvor raskt et avvik må håndteres (eksakte nivåer avklares med kunden i kundemøte 1, f.eks. *Lav*, *Middels*, *Høy*, *Kritisk*).
_Avoid_: Viktighet, alvor, hastegrad

**Status**:
Hvor et avvik befinner seg i behandlingsløpet fra registrering til lukking (eksakte tilstander avklares med kunden i kundemøte 1).
_Avoid_: Tilstand, fase, steg

**Historikk**:
Sporbar, kronologisk logg over endringer på et avvik (hvem som endret hva, fra hvilken verdi til hvilken verdi, og når), uten at tidligere informasjon overskrives.
_Avoid_: Loggfil, endringsliste, audit-spor

**Eskalering**:
Markering eller varsling når et kritisk eller forsinket avvik krever umiddelbar oppmerksomhet fra driftskoordinator eller leder.
_Avoid_: Alarm, varslingssak, krise
