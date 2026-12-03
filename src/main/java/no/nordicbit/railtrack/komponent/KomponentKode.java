package no.nordicbit.railtrack.komponent;

import no.nordicbit.railtrack.felles.DomeneUnntak.ValideringsException;

import java.util.Locale;
import java.util.regex.Pattern;

/**
 * Verditype (Parse, Don't Validate) for unik komponentkode i anleggsregisteret (f.eks. SPV-104).
 */
public record KomponentKode(String verdi) {

    private static final Pattern GYLDIG = Pattern.compile("^[A-ZÆØÅ0-9][A-ZÆØÅ0-9-]{1,31}$");

    public KomponentKode {
        if (verdi == null || verdi.isBlank()) {
            throw new ValideringsException("Komponentkode må oppgis.");
        }
        verdi = verdi.trim().toUpperCase(Locale.ROOT);
        if (!GYLDIG.matcher(verdi).matches()) {
            throw new ValideringsException("Ugyldig komponentkode: " + verdi);
        }
    }

    public static KomponentKode fra(String verdi) {
        return new KomponentKode(verdi);
    }
}
