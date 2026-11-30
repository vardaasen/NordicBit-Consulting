# RailTrack — Domenespråk (Bane NOR)

> **Status:** Foreløpig utkast før kundemøte 1 (30.11.2026). Terminologien verifiseres og justeres mot kundens eget fagspråk etter behovskartleggingen. Ordlisten er bevisst fri for tekniske og kanalmessige implementasjonsdetaljer.

Domenespråk for digital håndtering av tekniske avvik i en fiktiv driftsavdeling i Bane NOR med 45 ansatte fordelt på tre geografiske områder.

## Language

### Organisasjon og geografi

**Driftsavdeling**:
Den fiktive enheten i Bane NOR (45 ansatte) som har ansvar for registrering, oppfølging og utbedring av tekniske avvik.
_Avoid_: Bedrift, firma, selskap

**Område**:
Ett av de tre geografiske driftsområdene som driftsavdelingen er inndelt i.
_Avoid_: Sone, distrikt, filial

**Lokasjon**:
Et konkret geografisk sted, anlegg eller strekningspunkt innenfor et område der et teknisk avvik oppstår.
_Avoid_: Adresse, stedspunkt, plass

### Brukere og roller

**Felttekniker**:
Operativ medarbeider ute i felt som oppdager, registrerer og oppdaterer fremdrift på tekniske avvik.
_Avoid_: Montør, arbeider, vanlig bruker, sluttbruker

**Driftskoordinator**:
Medarbeider i administrasjonen som vurderer innmeldte avvik, setter prioritet, fordeler oppgaver til feltteknikere og følger opp fremdrift.
_Avoid_: Admin, superbruker, saksbehandler, sjef

**Leder**:
Ansvarlig for driftsavdelingen som trenger samlet oversikt, nøkkeltall, trender og rapportering på tvers av områder og perioder.
_Avoid_: Direktør, eier, toppbruker

**Ansvarlig**:
Den konkrete feltteknikeren (eller rollen) som er tildelt oppfølgings- og utbedringsansvar for et bestemt avvik.
_Avoid_: Eier, mottaker, utfører

### Avvik og livssyklus

**Avvik**:
En registrert teknisk feil, mangel eller uønsket forhold ved en lokasjon som krever oppfølging og utbedring.
_Avoid_: Sak, ticket, hendelse, issue, bug

**Kategori**:
Faglig klassifisering av hva slags teknisk avvik som er registrert (eksakt kodeverk avklares i kundemøte 1).
_Avoid_: Type, tagg, merkelapp

**Prioritet**:
Klassifisering av hvor raskt et avvik må håndteres (eksakte nivåer og eventuelle frister avklares i kundemøte 1).
_Avoid_: Viktighet, alvor, hastegrad

**Status**:
Hvor et avvik befinner seg i behandlingsløpet fra registrering til lukking (eksakte verdier og regler for gjenåpning avklares i kundemøte 1).
_Avoid_: Tilstand, saksstatus, stegnummer

**Historikk**:
Sporbar, kronologisk logg over endringer på et avvik (hvem som endret hva, fra hvilken verdi til hvilken verdi, og når), uten at tidligere informasjon overskrives.
_Avoid_: Loggfil, endringsliste, audit-spor

**Eskalering**:
Markering eller varsling når et kritisk eller forsinket avvik krever umiddelbar oppmerksomhet fra driftskoordinator eller leder.
_Avoid_: Alarm, varslingssak, krise
