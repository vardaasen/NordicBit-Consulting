package no.nordicbit.railtrack.bruker;

public enum Rolle {
    FELTTEKNIKER("Felttekniker"),
    FELTINGENIOR("Feltingeniør"),
    GEOLOG("Geolog"),
    KVALITETSINGENIOR("Kvalitetsingeniør"),
    DRIFTSKOORDINATOR("Driftskoordinator"),
    LEDELSE("Ledelse");

    private final String visningsnavn;

    Rolle(String visningsnavn) {
        this.visningsnavn = visningsnavn;
    }

    public String visningsnavn() {
        return visningsnavn;
    }

    public static String formaterNavnMedStilling(String navn, Rolle rolle) {
        if (navn == null || navn.isBlank()) {
            return navn;
        }
        return rolle == null ? navn : navn + " (" + rolle.visningsnavn() + ")";
    }

    public static String formaterNavnMedStilling(String navn, String rolleKode) {
        if (navn == null || navn.isBlank() || rolleKode == null || rolleKode.isBlank()) {
            return navn;
        }
        try {
            return formaterNavnMedStilling(navn, Rolle.valueOf(rolleKode));
        } catch (IllegalArgumentException e) {
            return navn;
        }
    }
}
