---
name: research
description: Systematisk forundersøkelse av kodebase, rammeverks-API-er (Java 25, Spring Boot 4, Vaadin 25, PostgreSQL 17) og arkitekturalternativer før design eller koding. Brukes før nye integrasjoner, ukjente API-er eller arkitekturvalg.
---

# Systematisk forundersøkelse (`research`)

Aldri gjett metode-signaturer, rammeverksoppførsel eller krav — verifiser fakta først.

## Regler
1. **Sjekk prosjektets kilder først:** Les `AGENTS.md`, `CONTEXT.md`, `docs/decisions.md`, `docs/02-kravspesifikasjon.md` og relevante kildefiler.
2. **Verifiser faktiske API-er i kjøretidsmiljøet:**
   - Ved usikkerhet om Spring Boot 4 / Vaadin 25 / Testcontainers 2-metoder, bruk `vaadin` Docs MCP (hvis tilgjengelig), `javap` mot lokal Maven-cache, eller offisiell dokumentasjon — aldri antakelser fra eldre hovedversjoner (f.eks. Vaadin 24 vs. Vaadin 25).
3. **Sammenlign minst to reelle alternativer** når valget påvirker arkitektur, datamodell eller sikkerhet, og dokumenter avveininger (enkelhet, testbarhet, portabilitet, sikkerhet).
4. **Lever kort, faktabasert konklusjon:** Skill alltid tydelig mellom *verifiserte fakta* og *gjenstående antakelser*.
