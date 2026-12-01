package no.nordicbit.railtrack.domain;

import java.util.Arrays;
import java.util.EnumMap;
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
        LOVLIGE_OVERGANGER.put(REGISTRERT, Set.of(TILDELT, UNDER_VURDERING));
        LOVLIGE_OVERGANGER.put(TILDELT, Set.of(UNDER_VURDERING, UNDER_UTBEDRING));
        LOVLIGE_OVERGANGER.put(UNDER_VURDERING, Set.of(UNDER_UTBEDRING, TIL_KONTROLL));
        LOVLIGE_OVERGANGER.put(UNDER_UTBEDRING, Set.of(UNDER_VURDERING, TIL_KONTROLL));
        LOVLIGE_OVERGANGER.put(TIL_KONTROLL, Set.of(UNDER_UTBEDRING, LUKKET));
        LOVLIGE_OVERGANGER.put(LUKKET, Set.of());
    }

    private final String dbVerdi;

    AvvikStatus(String dbVerdi) {
        this.dbVerdi = dbVerdi;
    }

    public String dbVerdi() {
        return dbVerdi;
    }

    public boolean kanGaTil(AvvikStatus nyStatus) {
        if (this == nyStatus) {
            return true;
        }
        return LOVLIGE_OVERGANGER.getOrDefault(this, Set.of()).contains(nyStatus);
    }

    public Set<AvvikStatus> lovligeNeste() {
        return LOVLIGE_OVERGANGER.getOrDefault(this, Set.of());
    }

    public static AvvikStatus fraTekst(String verdi) {
        if (verdi == null || verdi.isBlank()) {
            throw new DomeneUnntak.ValideringsException("Status er påkrevd.");
        }
        return Arrays.stream(values())
                .filter(s -> s.dbVerdi.equalsIgnoreCase(verdi.trim()) || s.name().equalsIgnoreCase(verdi.trim()))
                .findFirst()
                .orElseThrow(() -> new DomeneUnntak.ValideringsException("Ugyldig status: '" + verdi + "'."));
    }
}
