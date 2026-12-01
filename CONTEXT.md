# RailTrack — Domenespråk (Bane NOR)

> **Status:** Verifisert og oppdatert etter Kundemøte 1 og prosjektvedlegg (`BaneNOR RailTrack FSV.pdf`, 01.12.2026). Ordlisten er fri for tekniske og kanalmessige implementasjonsdetaljer.

Domenespråk for digital håndtering av tekniske avvik i en fiktiv driftsavdeling i Bane NOR med 45 ansatte på tvers av tre geografiske områder og seks samarbeidende faggrupper.

## Language

### Organisasjon og geografi

**Driftsavdeling**:
Den fiktive enheten i Bane NOR (45 ansatte) som har ansvar for registrering, faglig vurdering, oppfølging og utbedring av tekniske avvik.
_Avoid_: Bedrift, firma, selskap

**Område**:
Ett av de tre geografiske driftsområdene (**Område 1**, **Område 2**, **Område 3**). Område knyttes til selve avviket, ikke låses til en brukers faste arbeidssted, fordi fagpersonell arbeider på tvers av områdene.
_Avoid_: Sone, distrikt, filial

**Sted**:
Konkret strekningspunkt, anlegg eller lokasjon innenfor et område der et teknisk avvik oppstår.
_Avoid_: Adresse, punkt, plass

### Brukere og roller (felles arbeidsflate)

**Felttekniker**:
Operativ medarbeider ute i felt som oppdager og registrerer tekniske avvik, beskriver funn (og eventuelle bilder i videreutvikling) og dokumenterer gjennomførte tiltak.
_Avoid_: Montør, arbeider, vanlig bruker, sluttbruker

**Feltingeniør**:
Fagperson som vurderer tekniske funn i et avvik, foreslår tiltak, styrer tekniske avklaringer i felt og samarbeider på samme avvik.
_Avoid_: Prosjektleder, konsulent

**Geolog**:
Fagspesialist som vurderer grunnforhold, rasfare og stabilitet, og dokumenterer geologiske funn, risikovurderinger og anbefalte tiltak i samme avvik.
_Avoid_: Ekspert, rådgiver

**Kvalitetsingeniør**:
Fagperson som kontrollerer dokumentasjon, vurderer kvalitet og verifiserer at gjennomførte tiltak er tilstrekkelig dokumentert før lukking.
_Avoid_: Kontrollør, revisor

**Driftskoordinator**:
Koordinator som mottar innmeldte avvik, setter/følger opp prioritet, fordeler ansvar til relevant fagpersonell på tvers av områder, og lukker avvik etter nødvendig faglig avklaring.
_Avoid_: Admin, superbruker, saksbehandler, sjef

**Ledelse**:
Ansvarlig for driftsavdelingen som trenger samlet oversikt over status, kritiske avvik, utvikling og nøkkeltall på tvers av alle tre områdene uten manuell sammenstilling.
_Avoid_: Direktør, eier, toppbruker

**Ansvarlig**:
Den konkrete fagpersonen som er tildelt oppfølgings- eller utbedringsansvar for et bestemt avvik.
_Avoid_: Eier, mottaker, utfører

### Avvik, samarbeid og livssyklus

**Avvik**:
En registrert teknisk feil, skade eller mangel ved et sted i et område som alle seks faggrupper samarbeider om i én felles arbeidsflate uten å opprette egne dupliserte registreringer.
_Avoid_: Sak, ticket, hendelse, issue, bug

**Kategori**:
Faglig klassifisering av et teknisk avvik (f.eks. spor, signal, kontaktledning, grunnforhold/ras, sikkerhet).
_Avoid_: Type, tagg, merkelapp

**Alvorlighetsgrad**:
Klassifisering av hvor kritisk et avvik er og hvor raskt det må prioriteres (f.eks. *Lav*, *Middels*, *Høy*, *Kritisk*). Felttekniker kan foreslå foreløpig alvorlighetsgrad ved registrering.
_Avoid_: Viktighet, alvor, hastegrad

**Status**:
Hvor et avvik befinner seg i behandlingsløpet fra registrering til lukking (f.eks. *Registrert*, *Tildelt*, *Under vurdering*, *Under utbedring*, *Til kontroll*, *Lukket*).
_Avoid_: Tilstand, saksstatus, stegnummer

**Faglig vurdering**:
Strukturert innlegg knyttet til et avvik fra feltingeniør, geolog, kvalitetsingeniør eller felttekniker (teknisk tiltak, geologisk risikovurdering, kvalitetskontroll eller dokumentert utførelse) i samme felles arbeidsflate.
_Avoid_: Merknad, chat, e-posttråd

**Duplikatvarsel**:
Automatisk varsel ved registrering dersom det allerede finnes et åpent avvik i samme område/sted eller med tilsvarende beskrivelse, for å hindre dobbeltregistrering på tvers av skift.
_Avoid_: Kollisjonsmelding, feilmelding

**Historikk**:
Sporbar, uforanderlig og kronologisk logg over endringer på et avvik (hvem som endret hva, fra hvilken verdi til hvilken verdi, og når), uten at tidligere informasjon overskrives.
_Avoid_: Loggfil, endringsliste, audit-spor

**Eskalering**:
Markering eller varsling når et kritisk eller forsinket avvik krever umiddelbar oppmerksomhet fra driftskoordinator eller ledelse.
_Avoid_: Alarm, varslingssak, krise
