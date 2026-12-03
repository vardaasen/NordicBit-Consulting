package no.nordicbit.railtrack.avvik;

import no.nordicbit.railtrack.bruker.BrukerInfo;
import no.nordicbit.railtrack.bruker.Rolle;
import no.nordicbit.railtrack.felles.DomeneUnntak.ValideringsException;
import no.nordicbit.railtrack.inspeksjon.Oppdragsbeskrivelse;

/**
 * Type-drevet verditype (Parse, Don't Validate):
 * En {@code Tildeling} til en Felttekniker kan aldri konstrueres uten en gyldig {@link Oppdragsbeskrivelse}
 * (eller eksisterende Teknisk tiltak-vurdering).
 */
public record Tildeling(
        BrukerInfo ansvarlig,
        Oppdragsbeskrivelse oppdragsbeskrivelse,
        boolean harTekniskTiltak) {

    public Tildeling {
        if (ansvarlig == null) {
            throw new ValideringsException("Ansvarlig må oppgis ved tildeling.");
        }
        if (ansvarlig.rolle() == Rolle.FELTTEKNIKER && oppdragsbeskrivelse == null && !harTekniskTiltak) {
            throw new ValideringsException(
                    "Felttekniker kan ikke tildeles oppdrag uten oppdragsbeskrivelse. "
                            + "Beskriv hva som skal utføres på komponenten før tildeling.");
        }
    }

    public static Tildeling til(
            BrukerInfo ansvarlig,
            Oppdragsbeskrivelse beskrivelse,
            boolean harTekniskTiltak) {
        return new Tildeling(ansvarlig, beskrivelse, harTekniskTiltak);
    }
}
