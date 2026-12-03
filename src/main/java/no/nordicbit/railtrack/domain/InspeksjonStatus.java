package no.nordicbit.railtrack.domain;

import no.nordicbit.railtrack.domain.DomeneUnntak.ValideringsException;

public enum InspeksjonStatus {
    PLANLAGT("Planlagt"),
    PAGAAR("Pågår"),
    FULLFORT("Fullført");

    private final String dbVerdi;

    InspeksjonStatus(String dbVerdi) {
        this.dbVerdi = dbVerdi;
    }

    public String dbVerdi() {
        return dbVerdi;
    }

    public static InspeksjonStatus fraTekst(String verdi) {
        if (verdi == null || verdi.isBlank()) {
            throw new ValideringsException("Status for inspeksjonsoppdrag må oppgis.");
        }
        String ren = verdi.trim();
        for (InspeksjonStatus s : values()) {
            if (s.dbVerdi.equalsIgnoreCase(ren) || s.name().equalsIgnoreCase(ren)) {
                return s;
            }
        }
        throw new ValideringsException("Ugyldig status for inspeksjonsoppdrag: " + verdi);
    }
}
