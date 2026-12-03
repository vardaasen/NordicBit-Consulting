package no.nordicbit.railtrack.bruker;

public record BrukerMedHash(long id, String navn, String epost, String passordHash, Rolle rolle, boolean aktiv) {
    public BrukerInfo utenHash() {
        return new BrukerInfo(id, navn, epost, rolle);
    }
}
