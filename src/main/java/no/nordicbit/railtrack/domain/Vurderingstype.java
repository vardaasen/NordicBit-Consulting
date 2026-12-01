package no.nordicbit.railtrack.domain;

import java.util.Arrays;

public enum Vurderingstype {
    TEKNISK_TILTAK("Teknisk tiltak"),
    GEOLOGISK_RISIKO("Geologisk risiko"),
    KVALITETSKONTROLL("Kvalitetskontroll"),
    UTFORT_ARBEID("Utført arbeid"),
    KOORDINERING("Koordinering");

    private final String dbVerdi;

    Vurderingstype(String dbVerdi) {
        this.dbVerdi = dbVerdi;
    }

    public String dbVerdi() {
        return dbVerdi;
    }

    public static Vurderingstype fraTekst(String verdi) {
        if (verdi == null || verdi.isBlank()) {
            throw new DomeneUnntak.ValideringsException("Vurderingstype er påkrevd.");
        }
        return Arrays.stream(values())
                .filter(v -> v.dbVerdi.equalsIgnoreCase(verdi.trim()) || v.name().equalsIgnoreCase(verdi.trim()))
                .findFirst()
                .orElseThrow(() -> new DomeneUnntak.ValideringsException("Ugyldig vurderingstype: '" + verdi + "'."));
    }
}
