---
name: tdd
description: >-
  Testdrevet utvikling (red-green-refactor) med atferdstesting ved pre-avtalte
  seams og vertikale snitt. Brukes ved implementasjon av forretningslogikk,
  REST API, validering, tilgangskontroll, databaseoperasjoner og feilretting.
---

# Test-Driven Development (TDD)

TDD er den disiplinerte `rød → grønn`-sløyfen. Målet er tester som verifiserer faktisk bruker- og systemadferd mot kravene (`FR-*`, `NFR-*`, `TC-*`), ikke interne implementasjonsdetaljer.

Før du skriver tester, les `CONTEXT.md` (domenespråk), `docs/decisions.md` (`ADR-*`) og gjeldende kravspesifikasjon (`docs/02-kravspesifikasjon.md`).

## Hva en god test er
- Tester **observerbar atferd** gjennom et offentlig grensesnitt (f.eks. domenekjerne eller HTTP/REST API + testdatabase), slik at testen leses som en spesifikasjon og overlever refaktorering.
- Hver test kobles til et dokumentert testtilfelle (`TC-*`) og krav (`FR-*` / `NFR-*`) i `docs/06-testdokumentasjon.md`.

## Seams: hvor testene bor
- Avtal og noter **test-seams** før testskriving (f.eks. REST API-endepunkter mot isolert testdatabase, samt domenekjerne/databehandlingsfunksjoner).
- Konsulter `.agents/skills/codebase-design/SKILL.md` dersom grensesnittets form eller seam-plassering er uklar.

## Anti-mønstre (skal unngås)
1. **Implementasjonskoblet test:** Mocker interne hjelpefunksjoner eller tester private metoder. Testen skal ikke ryke ved ren refaktorering når ekstern atferd er uendret.
2. **Tautologisk test:** Forventet verdi beregnes med samme logikk som koden som testes. Forventet resultat skal komme fra en uavhengig kilde (eksplisitt literal, grenseverdi, akseptansekriterium).
3. **Horisontal slicing:** Å skrive alle tester før all kode uten tilbakemelding. Jobb i **vertikale snitt** (*tracer bullets*): én test → minimal implementasjon → verifiser → neste test.

## Regler for sløyfen
1. **Rød før grønn:** Skriv den feilende testen først og verifiser at den feiler av riktig årsak.
2. **Ett vertikalt snitt av gangen:** Én seam, én atferd, minimal kode for å gå grønn.
3. **Sikkerhets- og negativtesting er obligatorisk:** Test alltid ugyldige inndata, manglende autentisering, feil rolle (403), ikke-eksisterende ressurser (404), SQL-injection-forsøk og grenseverdier.
4. **Refaktorering etter grønn:** Hold refaktorering adskilt fra funksjonsendring og gjennomgå med `two-axis-review`.
