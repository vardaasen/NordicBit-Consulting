package no.nordicbit.railtrack.inspeksjon;

public final class InspeksjonKommandoer {
    private InspeksjonKommandoer() {}

    public record OpprettInspeksjonsoppdragKommando(
            Long komponentId,
            Long tildeltTilId,
            String tittel,
            String beskrivelse,
            String planlagtDato
    ) {}

    public record OppdaterInspeksjonsoppdragKommando(String status) {}
}
