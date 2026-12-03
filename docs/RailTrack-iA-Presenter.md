# RailTrack
## Digitalt system for teknisk avvikshåndtering i Bane NOR

NordicBit Consulting · Samlingsuke 49 · 3. desember 2026

	God dag! Jeg representerer NordicBit Consulting, og i dag viser vi RailTrack — en samlet digital plattform for teknisk avvikshåndtering i Bane NORs driftsavdeling.
	Løsningen kobler sammen alle 45 ansatte på tvers av Område 1, 2 og 3 og alle 6 samarbeidende roller — fra felttekniker ute i sporet til driftskoordinator, fagspesialister og ledelse.

---

# Utfordringsbildet
## Hva vi hørte i kundemøtene

- **Fragmenterte kanaler:** E-post, telefon, papir og lokale skjemaer
- **Dobbeltarbeid i felt:** Samme komponent meldes flere ganger; uklare oppdrag
- **Fagsiloer:** Feltingeniør, geolog og kvalitetsingeniør mister bilde- og vurderingstråden
- **Svakt styringsbilde:** Hvor stopper avvikene, og hva skiller Kritisk fra Høy?

	I kundemøtene ble fire smertepunkter tydelige: fragmentering, dobbeltarbeid, fagsiloer og manglende styringsbilde. I tillegg løftet dere et viktig poeng om hvordan vi objektivt skiller mellom Kritisk, Høy, Middels og Lav.

---

# Løsningsforslag
## Én plattform — tilpasset alle 6 roller

| Rolle | Arbeidsflate | Fokus i hverdagen |
| :--- | :--- | :--- |
| **Felttekniker** | Mobil-PWA (`/felt/`) | Ett oppdrag av gangen, Kartverket-minikart + km-posisjon, foto/PDF |
| **Driftskoordinator** | Banekart (`/web/`) | 15 komponenter i Område 1–3, `!`-utildelte, Hurtigtildeling + 3-stegs veileder |
| **Feltingeniør & Geolog** | Fagkø (`/web/`) | Rett inn i fagavvik og faglige vurderinger på samme avvik |
| **Kvalitetsingeniør** | Kontrollkø (`/web/`) | Verifiserer foto/målinger → `✓ Godkjent av kvalitet` |
| **Ledelse** | Situasjonsbilde (`/web/ledelse`) | Koblet Banekart, arbeidsflyt-veikart, 3×3 risikomatrise & 12-mnd sesonggraf |

	Hver rolle møter en arbeidsflate tilpasset sine beslutninger — uten database-støy og uten individovervåking.

---

# Svar på oppfølgingsmøtet
## Kundestyrte endringer bygget rett inn

- **100 % beskrevet anleggsregister:** 15 komponenter (`SPV-104`, `SKJ-204`, `BRU-318` m.fl.) med eksakt duplikatkontroll
- **Beskrevne oppdrag & 3-stegs veileder:** Sperrer tildeling uten instruks + live sjekk (`Handling → Komponent → Dokumentasjon`)
- **Bilder og PDF-vedlegg:** Opplasting og visning på både mobil og web med filsignaturkontroll (*magic bytes*)
- **Konfigurerbar ansvarsdeling:** Veksle live mellom *Koordinatorstyrt* og *Utvidet feltingeniør-fullmakt* uten kodeendring

	På onsdagens oppfølgingsmøte bekreftet dere retningen og presiserte anleggsregister, beskrevne oppdrag og vedlegg. Alt er inne — pluss live driftsmodell-bryter.

---

# 3×3 Risikomatrise
## Objektivt skille mellom Kritisk, Høy, Middels og Lav

| Konsekvens \ Sannsynlighet | Lav | Middels | Høy |
| :--- | :---: | :---: | :---: |
| **Alvorlig** *(sikkerhet / trafikkstans)* | ▲ Høy | ■ Kritisk | ■ Kritisk |
| **Moderat** *(sikkerhetsmargin / forsinkelse)* | ◆ Middels | ▲ Høy | ■ Kritisk |
| **Begrenset** *(lokal slitasje)* | ● Lav | ◆ Middels | ▲ Høy |

	Treffer direkte på spørsmålet fra kundemøtet: alle fire alvorlighetsgrader er forankret i Konsekvens × Sannsynlighet — synlig både ved innmelding på mobil/web, ved tildeling og live i ledelsesoversikten.

---

# Live demonstrasjon
## Fra spor til styring (6–7 min)

1. **Felttekniker (`/felt/`):** Fokuskort + Kartverket-minikart + meld avvik på `SPV-104`
2. **Driftskoordinator (`/web/`):** Banekart, `!`-utildelt, Hurtigtildeling + 3-stegs veileder, Flyttavle & live Driftsmodell
3. **Geolog & Kvalitetsingeniør (`/web/`):** Fagvurdering + `✓ Godkjent av kvalitet`
4. **Ledelse (`/web/ledelse`):** Koblet Banekart + Arbeidsflyt-veikart med liggetid + 3×3 Risikomatrise + 12-mnd sesonggraf

	BYTT NÅ TIL CHROME PÅ LERRETET (Passord alle demokontoer: railtrack2026).
	1) felttekniker@railtrack.example på /felt/
	2) koordinator@railtrack.example på /web/
	3) geolog@railtrack.example & kvalitet@railtrack.example
	4) ledelse@railtrack.example på /web/ledelse

---

# Teknisk løsning & arkitektur
## Én kilde til sannhet

- **Klienter:** Vaadin 25 Web (Kartverket NLOD + lokalt vendoret Leaflet 1.9.4) + modulær Mobil-PWA (`/felt/`)
- **Tjener & API:** Java 25 / Spring Boot 4.2 · domenebaserte pakker · konfigurerbar driftsmodell
- **Database:** PostgreSQL 17 · 9 tabeller i 3. normalform · databasetrigger som gjør endringshistorikk fysisk uforanderlig

	Web og mobil snakker mot samme REST API og samme PostgreSQL 17-database. Åpne kartdata fra Kartverket (NLOD) gir null lisenslås.

---

# Sikkerhet, testing og universell utforming

- **Sikkerhet:** BCrypt, sesjonsrotasjon, server-side RBAC + IDOR-vern, parameterisert SQL, magic-bytes vedleggskontroll
- **Verifisering:** **20 / 20 grønne tester** mot ekte PostgreSQL 17 (begge driftsmodeller)
- **Automatisk sikkerhetsskanning:** Trivy (0 høye/kritiske CVE), Semgrep (0 funn), Gitleaks (0 lekkasjer)
- **Universell utforming:** Bane NORs fargeprofil (WCAG AA) + tydelige symboler (`■ ▲ ◆ ●`) i tillegg til farge

	Sikkerhet håndheves alltid på tjeneren, og all testdata er 100 % fiktiv.

---

# Kundeverdi
## Konkrete gevinster i hverdagen

- **Mindre dobbeltarbeid:** Eksakt duplikatkontroll på beskrevet komponent
- **Færre bomturer i felt:** Ett fokusert oppdrag med minikart, km-posisjon og kvalitetssikret instruksjon
- **Tverrfaglig flyt & sporbarhet:** 6 roller i én tråd med uforanderlig revisjonshistorikk
- **Proaktiv ledelse:** Koblet kart, arbeidsflyt-veikart med liggetid og 12-mnd sesonggraf uten individovervåking

	Fire dokumenterbare gevinster som følger direkte av det dere akkurat så i live-demoen.

---

# Oppsummering og veien videre
## Klart i dag — bygget for videreutvikling etter uke 49

- **Ferdig i dag:** Komplett Web + Mobil-PWA + PostgreSQL 17, 6 roller, 3 områder, 15 komponenter, Banekart, veikart, risikomatrise og 20/20 tester
- **Neste steg med Bane NOR:**
  1. Velge ønsket driftsmodell (*Koordinatorstyrt* vs. *Utvidet feltingeniør*)
  2. Offline-kø (IndexedDB) for tunnel- og fjellstrekninger
  3. Bane NOR SSO (Entra ID / OIDC), skylagring og PostGIS / Banedata
  4. Automatiske varsler ved kritiske utildelte avvik

	«RailTrack er ikke bare en skisse — det er en testet, sikker og tilpasningsdyktig grunnmur klar for Bane NORs driftshverdag. Tusen takk — spørsmål?»
