package no.nordicbit.railtrack.avvik;

import no.nordicbit.railtrack.bruker.Rolle;
import no.nordicbit.railtrack.felles.DomeneUnntak.ValideringsException;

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

    /**
     * Håndhever på tjeneren hvilke roller som har myndighet til å registrere hver vurderingstype.
     * Hindrer at andre roller kan forfalske kvalitetsgodkjenning eller omgå oppdragsbeskrivelse.
     */
    public boolean erTillattFor(Rolle rolle) {
        if (rolle == null) {
            return false;
        }
        return switch (this) {
            case KVALITETSKONTROLL -> rolle == Rolle.KVALITETSINGENIOR;
            case GEOLOGISK_RISIKO -> rolle == Rolle.GEOLOG;
            case TEKNISK_TILTAK -> rolle == Rolle.FELTINGENIOR || rolle == Rolle.GEOLOG || rolle == Rolle.DRIFTSKOORDINATOR;
            case UTFORT_ARBEID -> rolle == Rolle.FELTTEKNIKER || rolle == Rolle.FELTINGENIOR || rolle == Rolle.DRIFTSKOORDINATOR;
            case KOORDINERING -> rolle == Rolle.DRIFTSKOORDINATOR;
        };
    }

    public static Vurderingstype fraTekst(String verdi) {
        if (verdi == null || verdi.isBlank()) {
            throw new ValideringsException("Vurderingstype må velges.");
        }
        String ren = verdi.trim();
        for (Vurderingstype v : values()) {
            if (v.dbVerdi.equalsIgnoreCase(ren) || v.name().equalsIgnoreCase(ren)) {
                return v;
            }
        }
        throw new ValideringsException("Ugyldig vurderingstype: " + verdi);
    }
}
