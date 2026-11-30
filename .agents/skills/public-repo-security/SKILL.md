---
name: public-repo-security
description: >-
  Revider det offentlige GitHub-repoet NordicBit-Consulting for hemmeligheter,
  API-nøkler, ekte person- eller driftsdata, maskinspesifikke stier og utilsiktede
  filer før commit/push og leveranse.
---

# Sikkerhet og dataminimering i offentlig repo

`NordicBit-Consulting` ligger offentlig på GitHub og simulerer et system for samfunnskritisk infrastruktur (Bane NOR). Kjør denne sjekklisten før push, når nye maler/konfigurasjoner legges til, og før sluttinnlevering:

1. **Hemmeligheter og nøkler er gitignored:** Kontroller at `.env`, `.env.*` (unntatt `.env.example`), `*.key`, `*.pem`, lokale databasefiler (`*.db`, `*.sqlite*`) og `backlog/` er listet i `.gitignore`.
2. **Ingen sensitive filer sporet i git:**
   `git ls-files | grep -iE '\.env$|\.pem$|\.key$|\.db$|\.sqlite|id_(rsa|ed25519)'` skal ikke gi treff.
3. **Søk etter hardkodede hemmeligheter i sporet kode:**
   `git grep -iE "password\s*=|secret\s*=|api_key|private_key|bearer\s+[a-z0-9]" -- ':!docs' ':!.agents' || true` — gjennomgå eventuelle treff og verifiser at kun fiktive testeksempler/env-oppslag forekommer.
4. **100 % fiktive data (oppgave side 31):** Verifiser at ingen ekte Bane NOR-driftsdata, interne anleggs-ID-er eller ekte personopplysninger forekommer i seed-data, skjermbilder, tester eller dokumentasjon.
5. **Ingen maskinspesifikke absolutte stier:** Sjekk med `git grep -E "/Users/|/home/|C:\\\\"` at ingen lokale hjemmekataloger lekker inn i sporede filer eller `.agents/skills/`.
6. **Trygg feilhåndtering og SQL:** Kontroller at API-feilmeldinger ikke lekker stack traces eller database-skjemaer til klienten, og at alle SQL-spørringer bruker parameteriserte spørringer (vern mot SQL-injection).

Rapporter alle funn tydelig og utbedre før push; omskriv aldri publisert git-historikk uten eksplisitt godkjenning.
