---
name: java-ddd-vaadin
description: Tekniske standarder og mønstre for RailTrack i Java 25, Spring Boot 4, Vaadin 25, Mobil-PWA og PostgreSQL 17 — med domene- og type-drevet design, sikkerhet og 3NF-SQL.
---

# Java 25 + DDD/Typedrevet + Vaadin 25 + PostgreSQL 17 (`java-ddd-vaadin`)

## 1. Java 25 & Domene-/Typedrevet design
- **Package-by-feature:** Organiser kildekoden etter domene (`komponent`, `inspeksjon`, `avvik`, `vedlegg`, `statistikk`, `bruker`, `web`).
- **Parse, Don't Validate:** Valider ved systemgrensen inn i sterke verdityper (`KomponentKode`, `Oppdragsbeskrivelse`, `VedleggFil` med MIME + magic-bytes + ≤ 5 MB). Ugyldige objekter skal ikke kunne konstrueres.
- **Make Illegal States Unrepresentable:** Bruk `sealed interface` + `record` + exhaustive `switch` for tilstandsmaskiner og domenehendelser (f.eks. kan ikke et utbedringsoppdrag tildeles felttekniker uten en gyldig `Oppdragsbeskrivelse`).
- **Smale porter (`interface`):** Domenekjernen har ingen avhengighet til Spring JDBC, Vaadin eller Servlet API.

## 2. Vaadin 25 Flow (`/web/*`)
- **Vaadin Core først:** Kun åpne Core-komponenter (ingen kommersielle Pro-komponenter).
- **Komposisjon over monolitter:** Hold hver view-klasse slank; skill ut dialoger, kort, grafer og filterlinjer i egne, fokuserte komponenter.
- **Vaadin 25 sikkerhetsregel:** Enhver parent-layout (`MainLayout`) **må** ha eksplisitt sikkerhetsannotasjon (`@PermitAll`), ellers blokkerer Vaadin 25 alle child-views.
- **Vaadin 25 opplasting:** Bruk `UploadHandler.inMemory(...)`, `setAcceptedMimeTypes(...)` og `setAcceptedFileExtensions(...)` (ikke utdaterte `MemoryBuffer`/`setAcceptedFileTypes`).
- **Bane NOR fargeprofil & UU:** `#142B49`, `#005EB8`, `#E8F2FC`, `#FFFFFF`, `#F3F5F7`, `#202B38`, WCAG AA ≥ 4,5:1, eksplisitte etiketter, `box-sizing: border-box` på kort og tekst/symbol i tillegg til farge.

## 3. PostgreSQL 17, Flyway & SQL (`JdbcClient`)
- **3NF & strenge typer:** Ingen transitivt avhengige kolonner, `CHECK`-begrensninger, `FOREIGN KEY ... ON DELETE RESTRICT`, uforanderlighetstrigger (`BEFORE UPDATE OR DELETE`) på `avvik_historikk`.
- **100 % parameterisert SQL:** Aldri strengkonkatenering med brukerinput.
- **Ingen kartesisk duplisering:** Alle tidsserie- og fler-JOIN-aggregeringer må bruke `COUNT(DISTINCT ...)` og verifiseres med SQL-regresjonstest.
- **Sikker vedleggshåndtering:** MIME-hviteliste, magic-bytes-sjekk, sanitert filnavn, autentisert nedlasting med `X-Content-Type-Options: nosniff`.
