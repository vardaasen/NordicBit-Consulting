package no.nordicbit.railtrack.komponent;

public record Komponent(
        long id,
        String kode,
        String navn,
        long omradeId,
        String omradeNavn,
        long kategoriId,
        String kategoriNavn,
        String sted,
        double breddegrad,
        double lengdegrad,
        double kmPosisjon,
        String beskrivelse
) {
    public String visningsnavn() {
        return kode + " — " + navn;
    }
}
