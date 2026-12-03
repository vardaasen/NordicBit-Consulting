---
name: improve-codebase-architecture
description: Revider kodebasen for grunne moduler, God-klasser, anemic domene, laglekkasjer og manglende komposisjon. Brukes ved arkitekturgjennomgang og før/etter større moduler.
---

# Arkitekturforbedring (`improve-codebase-architecture`)

Bygger på prinsippene om dype moduler (*A Philosophy of Software Design*), ren objektorientering (*The Object-Oriented Way*) og domene-/type-drevet design (*Domain Modeling Made Functional*).

## Hva som undersøkes
1. **God-klasser og monolittiske visninger:** Klasser > ~300 linjer eller med flere ortogonale ansvarsområder (f.eks. én Vaadin-klasse som både styrer routing, filtre, tabell og tre dialoger) skal deles i små, sammensatte komponenter.
2. **Package-by-feature vs. flate lag:** Samle domene, port, adapter og kontrollere per forretningsområde (`komponent`, `inspeksjon`, `avvik`, `vedlegg`, `statistikk`, `bruker`).
3. **Anemic domene & primitive obsession:** Flytt forretningsregler og invarianter fra prosedurale servicer inn i verdityper (`record`) og algebraiske tilstander (`sealed interface`) — *Make Illegal States Unrepresentable*.
4. **Dependency Inversion:** Domenekjernen skal avhenge av smale lagringsporter (`interface`), aldri direkte av `JdbcClient` eller HTTP-klasser.
5. **Raske domenester + dype integrasjonstester:** Rene enhetstester på domeneobjekter/tilstandsmaskin uten Spring-kontekst, pluss integrasjonstester på API/DB-sømmen.
