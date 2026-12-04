package no.nordicbit.railtrack.avvik;

import no.nordicbit.railtrack.felles.DomeneUnntak.ValideringsException;

public enum Alvorlighetsgrad {
    LAV("Lav", "● Lav"),
    MIDDELS("Middels", "◆ Middels"),
    HOY("Høy", "▲ Høy"),
    KRITISK("Kritisk", "■ Kritisk");

    private final String dbVerdi;
    private final String etikettMedSymbol;

    Alvorlighetsgrad(String dbVerdi, String etikettMedSymbol) {
        this.dbVerdi = dbVerdi;
        this.etikettMedSymbol = etikettMedSymbol;
    }

    public String dbVerdi() {
        return dbVerdi;
    }

    public String etikettMedSymbol() {
        return etikettMedSymbol;
    }

    /** 1 = Kritisk (høyest prioritet) ned til 4 = Lav. */
    public int prioritetsRang() {
        return 4 - ordinal();
    }

    public static Alvorlighetsgrad fraTekst(String verdi) {
        if (verdi == null || verdi.isBlank()) {
            throw new ValideringsException("Alvorlighetsgrad må velges.");
        }
        String ren = verdi.trim();
        for (Alvorlighetsgrad g : values()) {
            if (g.dbVerdi.equalsIgnoreCase(ren) || g.name().equalsIgnoreCase(ren)) {
                return g;
            }
        }
        throw new ValideringsException("Ugyldig alvorlighetsgrad: " + verdi);
    }
}
