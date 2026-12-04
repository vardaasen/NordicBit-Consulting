package no.nordicbit.railtrack.avvik;

import no.nordicbit.railtrack.bruker.Handling;
import no.nordicbit.railtrack.bruker.Rolle;
import no.nordicbit.railtrack.bruker.TilgangsKontroll;
import no.nordicbit.railtrack.felles.DomeneUnntak.TilgangNektetException;
import no.nordicbit.railtrack.felles.DomeneUnntak.ValideringsException;

/**
 * Ren domeneregel for lovlige statusoverganger kombinert med rollebasert tilgang (ADR-008).
 * Enkel å enhetsteste uten Spring eller database.
 */
public final class Statusovergang {
    private Statusovergang() {}

    public static AvvikStatus valider(AvvikStatus fra, AvvikStatus til, Rolle rolle, TilgangsKontroll tilgang) {
        if (fra == null || til == null) {
            throw new ValideringsException("Både nåværende og ønsket status må oppgis.");
        }
        krevRettighetForOvergang(fra, til, rolle, tilgang);
        if (!fra.kanGaTil(til)) {
            throw new ValideringsException(
                    "Ulovlig statusovergang fra '" + fra.dbVerdi() + "' til '" + til.dbVerdi() + "'.");
        }
        return til;
    }

    public static boolean kanRolleUtfore(AvvikStatus fra, AvvikStatus til, Rolle rolle, TilgangsKontroll tilgang) {
        if (fra == null || til == null || !fra.kanGaTil(til)) {
            return false;
        }
        try {
            krevRettighetForOvergang(fra, til, rolle, tilgang);
            return true;
        } catch (TilgangNektetException ex) {
            return false;
        }
    }

    private static void krevRettighetForOvergang(
            AvvikStatus fra, AvvikStatus til, Rolle rolle, TilgangsKontroll tilgang) {
        switch (til) {
            case LUKKET -> tilgang.krevTilgang(rolle, Handling.LUKK_AVVIK);
            case TILDELT -> tilgang.krevTilgang(rolle, Handling.TILDEL_OG_PRIORITER);
            case TIL_KONTROLL -> tilgang.krevTilgang(rolle, Handling.OPPDATER_UTBEDRINGSSTATUS);
            case UNDER_UTBEDRING -> {
                if (fra == AvvikStatus.TIL_KONTROLL) {
                    if (!tilgang.harTilgang(rolle, Handling.RETURNER_FRA_KONTROLL)
                            && !tilgang.harTilgang(rolle, Handling.OPPDATER_UTBEDRINGSSTATUS)) {
                        throw new TilgangNektetException("Rollen " + rolle.visningsnavn()
                                + " har ikke tilgang til å returnere avvik fra Til kontroll.");
                    }
                } else {
                    tilgang.krevTilgang(rolle, Handling.OPPDATER_UTBEDRINGSSTATUS);
                }
            }
            case UNDER_VURDERING -> {
                if (!tilgang.harTilgang(rolle, Handling.OPPDATER_VURDERINGSSTATUS)
                        && !tilgang.harTilgang(rolle, Handling.OPPDATER_UTBEDRINGSSTATUS)) {
                    throw new TilgangNektetException("Rollen " + rolle.visningsnavn()
                            + " har ikke tilgang til å sette status Under vurdering.");
                }
            }
            case REGISTRERT -> throw new ValideringsException("Kan ikke flytte et avvik tilbake til Registrert.");
        }
    }
}
