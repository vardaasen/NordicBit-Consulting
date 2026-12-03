package no.nordicbit.railtrack.avvik;

import no.nordicbit.railtrack.felles.DomeneUnntak.ValideringsException;

import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

public enum AvvikStatus {
    REGISTRERT("Registrert"),
    TILDELT("Tildelt"),
    UNDER_VURDERING("Under vurdering"),
    UNDER_UTBEDRING("Under utbedring"),
    TIL_KONTROLL("Til kontroll"),
    LUKKET("Lukket");

    private static final Map<AvvikStatus, Set<AvvikStatus>> LOVLIGE_OVERGANGER = new EnumMap<>(AvvikStatus.class);

    static {
        LOVLIGE_OVERGANGER.put(REGISTRERT, EnumSet.of(TILDELT, UNDER_VURDERING));
        LOVLIGE_OVERGANGER.put(TILDELT, EnumSet.of(UNDER_VURDERING, UNDER_UTBEDRING));
        LOVLIGE_OVERGANGER.put(UNDER_VURDERING, EnumSet.of(UNDER_UTBEDRING, TIL_KONTROLL));
        LOVLIGE_OVERGANGER.put(UNDER_UTBEDRING, EnumSet.of(UNDER_VURDERING, TIL_KONTROLL));
        LOVLIGE_OVERGANGER.put(TIL_KONTROLL, EnumSet.of(UNDER_UTBEDRING, LUKKET));
        LOVLIGE_OVERGANGER.put(LUKKET, EnumSet.noneOf(AvvikStatus.class));
    }

    private final String dbVerdi;

    AvvikStatus(String dbVerdi) {
        this.dbVerdi = dbVerdi;
    }

    public String dbVerdi() {
        return dbVerdi;
    }

    public boolean kanGaTil(AvvikStatus neste) {
        return neste != null && LOVLIGE_OVERGANGER.getOrDefault(this, Set.of()).contains(neste);
    }

    public Set<AvvikStatus> lovligeNeste() {
        return Set.copyOf(LOVLIGE_OVERGANGER.getOrDefault(this, Set.of()));
    }

    public static AvvikStatus fraTekst(String verdi) {
        if (verdi == null || verdi.isBlank()) {
            throw new ValideringsException("Status må oppgis.");
        }
        String ren = verdi.trim();
        for (AvvikStatus s : values()) {
            if (s.dbVerdi.equalsIgnoreCase(ren) || s.name().equalsIgnoreCase(ren)) {
                return s;
            }
        }
        throw new ValideringsException("Ugyldig status: " + verdi);
    }
}
