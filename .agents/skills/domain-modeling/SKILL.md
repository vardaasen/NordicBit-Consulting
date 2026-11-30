---
name: domain-modeling
description: >-
  Bygg og spiss domenemodellen for RailTrack (Bane NOR). Brukes når
  domenebegreper diskuteres, før og etter kundemøter, når CONTEXT.md eller
  ER-modellen utarbeides/endres, og når ADR-er registreres i docs/decisions.md.
---

# Domain Modeling — RailTrack (Bane NOR)

Aktiv disiplin for å utfordre terminologi, stressteste grensetilfeller med konkrete driftsscenarioer og forankre domenespråket før kode og database bygges.

## Filstruktur i dette repoet
- **Domeneordliste (én kontekst):** `CONTEXT.md` — kun kanoniske domenebegreper og `_Avoid_`-lister, fullstendig fri for implementasjonsdetaljer.
- **Beslutninger (ADR):** `docs/decisions.md` — nummererte seksjoner `## ADR-NNN: Tittel` på norsk (bokmål).
- **Avvik og risiko (AVV):** `docs/deviations.md` — dokumenterte antakelser, begrensninger og avvik.

## Regler i arbeidsøkten

1. **Utfordre mot ordlisten:** Når et begrep strider mot `CONTEXT.md` eller bruker et `_Avoid_`-ord (f.eks. *sak*, *ticket*, *admin*, *sone*), påpek det umiddelbart og avklar hvilket begrep som gjelder.
2. **Spiss vage begreper:** Erstatt upresise ord (*«bruker»*, *«sted»*, *«feil»*) med presise domenetermer (*Felttekniker*, *Driftskoordinator*, *Leder*, *Område*, *Lokasjon*, *Avvik*).
3. **Skille antakelser fra kundebekreftede fakta:** Før kundemøte 1 skal antakelser merkes eksplisitt som foreløpige — aldri presenter dem som låste krav. Etter kundemøtet skal `CONTEXT.md` synkroniseres mot kundens faktiske språk.
4. **Stresstest med konkrete scenarioer:** Prøv domenemodellen mot realistiske kanttilfeller:
   - *To feltteknikere oppdager samme feil på samme lokasjon innen 10 minutter — hvordan hindrer eller håndterer vi dobbeltregistrering?*
   - *En driftskoordinator endrer prioritet fra «Middels» til «Kritisk» og bytter ansvarlig felttekniker — hvordan bevares historikk uten dataduplisering?*
   - *En felttekniker er tilknyttet ett område, men bistår midlertidig i et annet — hva bør hen se og kunne registrere?*
   - *Kan et lukket avvik gjenåpnes, eller opprettes nytt avvik med historisk kobling?*
5. **Oppdater `CONTEXT.md` løpende:** Når et begrep er avklart, oppdater `CONTEXT.md` med en gang i formatet:
   ```markdown
   **Kanonisk begrep**:
   Kort, presis definisjon i domenet uten tekniske detaljer.
   _Avoid_: synonym1, synonym2
   ```
6. **Bruk ADR sparsomt og presist:** Opprett ny `ADR-NNN` i `docs/decisions.md` kun når valget er **vanskelig å reversere**, **overraskende uten kontekst** og **resultat av en reell avveining mellom alternativer**.
