package no.nordicbit.railtrack.domain;

import java.util.Arrays;

public enum Alvorlighetsgrad {
    LAV("Lav", "●"),
    MIDDELS("Middels", "◆"),
    HOY("Høy", "▲"),
    KRITISK("Kritisk", "■");

    private final String dbVerdi;
    private final String symbol;

    Alvorlighetsgrad(String dbVerdi, String symbol) {
        this.dbVerdi = dbVerdi;
        this.symbol = symbol;
    }

    public String dbVerdi() {
        return dbVerdi;
    }

    public String symbol() {
        return symbol;
    }

    public String etikettMedSymbol() {
        return symbol + " " + dbVerdi;
    }

    public static Alvorlighetsgrad fraTekst(String verdi) {
        if (verdi == null || verdi.isBlank()) {
            throw new DomeneUnntak.ValideringsException("Alvorlighetsgrad er påkrevd.");
        }
        return Arrays.stream(values())
                .filter(v -> v.dbVerdi.equalsIgnoreCase(verdi.trim()) || v.name().equalsIgnoreCase(verdi.trim()))
                .findFirst()
                .orElseThrow(() -> new DomeneUnntak.ValideringsException(
                        "Ugyldig alvorlighetsgrad: '" + verdi + "'. Tillatte verdier er Lav, Middels, Høy, Kritisk."));
    }
}
