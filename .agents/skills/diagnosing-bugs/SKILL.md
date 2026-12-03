---
name: diagnosing-bugs
description: Hypotesedrevet feilsøking som finner rotårsak og skriver regresjonstest før feilretting. Brukes ved testfeil, runtime-feil, visuelle graf-/layoutfeil eller uventet oppførsel i API/UI/database.
---

# Hypotesedrevet feilsøking (`diagnosing-bugs`)

Stopp symptomplaster. En feil er ikke løst før rotårsaken er bevist og låst med en regresjonstest.

## Prosedyre
1. **Reproduser og avgrens:** Hva er eksakt observert atferd vs. forventet atferd? Les feilmelding, logg, SQL eller skjermbilde nøye.
2. **Formuler 1–3 konkrete hypoteser** om rotårsak (lag: SQL/data, domene/validering, sikkerhet/RBAC, HTTP/API, eller UI/CSS).
3. **Test én hypotese om gangen med lesbare bevis** (spørring, logg, test, DOM/CSS-inspeksjon) — ikke gjør blinde kodeendringer.
4. **Skriv feilende regresjonstest først** (jf. `tdd`), f.eks. mot kartesisk SQL-duplisering, manglende RBAC-annotasjon eller feil dataminimering.
5. **Rett rotårsaken minimalt og verifiser:** Kjør hele testsuiten (`./mvnw test`) og utfør visuell kontroll dersom UI er berørt.
6. **Løkkestopp:** Hvis samme feil oppstår to ganger, stopp og gå tilbake til `intent-grounding` og `docs/decisions.md`.
