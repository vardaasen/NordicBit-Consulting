package no.nordicbit.railtrack.bruker;

/**
 * Konfigurerbar driftsmodell (Strategy Pattern — ADR-008).
 * Lar kunden velge mellom stram koordinatorstyrt utsendelse (anbefalt) og utvidet feltingeniør-styring
 * uten kodeendring — kun via miljøvariabelen RAILTRACK_DRIFTSMODELL.
 */
public enum Driftsmodell {
    KOORDINATOR_STYRT("Koordinatorstyrt flyt (anbefalt — tydelig arbeidsdeling og WIP = 1 i felt)"),
    FELTINGENIOR_UTVIDET("Utvidet feltingeniør-styring (desentralisert utsendelse og lukking i overgangsfase)");

    private final String beskrivelse;

    Driftsmodell(String beskrivelse) {
        this.beskrivelse = beskrivelse;
    }

    public String beskrivelse() {
        return beskrivelse;
    }
}
