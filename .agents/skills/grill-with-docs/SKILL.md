---
name: grill-with-docs
description: Intervju utvikleren strukturert, ett spørsmål av gangen, og oppdater CONTEXT.md, brukerreiser (docs/02b-brukerreiser.md) og arkitekturbeslutninger (docs/decisions.md) fortløpende underveis. Brukes før UX-design, arkitekturvalg og større funksjonelle endringer.
---

# Grill med dokumentasjon (`grill-with-docs`)

Utvider vanlig `grilling` ved å sikre at hver avklart beslutning umiddelbart forankres i prosjektets ledende dokumenter — ingen designbeslutning skal bli liggende igjen kun i chat-historikken.

## Arbeidsflyt
1. **Grunnfest før første spørsmål:** Les [`CONTEXT.md`](../../../CONTEXT.md), [`docs/02b-brukerreiser.md`](../../../docs/02b-brukerreiser.md) og [`docs/decisions.md`](../../../docs/decisions.md).
2. **Identifiser beslutningstreet:** List mentalt de uavklarte grenene (UX-flyt, skjermstruktur, domene-invarianter, tilgangsregler, tekniske grenser).
3. **Still nøyaktig ett skarpt spørsmål av gangen:**
   - Start med høyeste risiko / mest strukturelle beslutning (UX-flyt og domene før detaljer).
   - Presenter alltid **konkret anbefaling** med kort begrunnelse og tydelige alternativer.
   - Dersom svaret allerede finnes i koden eller eksisterende dokumenter, undersøk det selv i stedet for å spørre.
4. **Oppdater dokumentasjon fortløpende:**
   - Nytt eller spisset domenebegrep → oppdater [`CONTEXT.md`](../../../CONTEXT.md).
   - Avklart brukerflyt eller skjermbilde → oppdater [`docs/02b-brukerreiser.md`](../../../docs/02b-brukerreiser.md) (inkl. Mermaid-diagram).
   - Arkitektur- eller teknologivalg med alternativer → registrer `ADR-*` i [`docs/decisions.md`](../../../docs/decisions.md).
5. **Avslutt med tydelig oppsummering:** Bekreft at alle åpne grener er lukket før implementasjon starter.
