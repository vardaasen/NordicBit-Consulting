package no.nordicbit.railtrack.domain;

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
}
