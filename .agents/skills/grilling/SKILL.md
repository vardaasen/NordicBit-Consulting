---
name: grilling
description: >-
  Intervju utvikleren/konsulenten strukturert, ett spørsmål av gangen, til alle
  åpne grener i et beslutningstre er avklart før design eller koding starter.
  Brukes når brukeren ber om «grill meg», før arkitektur-/datamodellvalg, eller
  når en plan har uavklarte beslutninger.
---

# Grilling — Strukturert beslutningsavklaring

Mål: oppnå en presis, felles forståelse av en plan, domenemodell eller arkitektur *før* kode skrives. Uavklarte beslutninger er billige nå og dyre under implementasjon.

## Slik gjennomføres økten

1. **Grunnfest først:** Les det repoet allerede har besluttet før du stiller et eneste spørsmål: `CONTEXT.md`, `docs/00-prosjektorganisering.md`, `docs/01-kundemote.md`, `docs/decisions.md` og `docs/deviations.md`. Spør aldri om noe som allerede står i repoet — konstater det i stedet kort.
2. **Kartlegg beslutningstreet:** List opp åpne beslutninger og hvilke som avhenger av hverandre. Avklar rotbeslutninger før detaljer.
3. **Ett spørsmål av gangen:** Still ett konkret spørsmål om gangen. Legg ved din anbefaling og kort begrunnelse, samt 2–4 reelle alternativer når valget er åpent.
4. **Utfordre uklarhet:** Erstatt vage ord med domenebegreper fra `CONTEXT.md`. Test svarene med konkrete kanttilfeller (f.eks. *«Hva skjer hvis en felttekniker prøver å endre et avvik som allerede er lukket?»*).
5. **Kontroller mot begrensninger:** Hvis et svar motsier en eksisterende `ADR-*`, `AVV-*` eller kundebehov (`BR-*`), si fra med en gang og avklar hva som skal gjelde.
6. **Dokumenter fortløpende:** Hold en kort «avklart så langt»-oversikt. Når domene- eller arkitekturbeslutninger faller på plass, oppdater `CONTEXT.md` og `docs/decisions.md` direkte.
7. **Avslutt tydelig:** Stopp når alle åpne grener er avklart eller bevisst utsatt. Oppsummer beslutninger, utsatte punkter og neste konkrete steg.
