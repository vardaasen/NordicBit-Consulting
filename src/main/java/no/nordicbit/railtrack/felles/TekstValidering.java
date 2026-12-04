package no.nordicbit.railtrack.felles;

import no.nordicbit.railtrack.felles.DomeneUnntak.ValideringsException;

public final class TekstValidering {
    private TekstValidering() {}

    public static String krevTekst(String verdi, String feltnavn, int minLen, int maxLen) {
        if (verdi == null || verdi.trim().length() < minLen) {
            throw new ValideringsException(feltnavn + " må inneholde minst " + minLen + " tegn.");
        }
        String trimmet = verdi.trim();
        if (trimmet.length() > maxLen) {
            throw new ValideringsException(feltnavn + " kan ikke overstige " + maxLen + " tegn.");
        }
        return trimmet;
    }

    public static String valgfriTekst(String verdi, String feltnavn, int maxLen) {
        if (verdi == null || verdi.isBlank()) {
            return null;
        }
        String trimmet = verdi.trim();
        if (trimmet.length() > maxLen) {
            throw new ValideringsException(feltnavn + " kan ikke overstige " + maxLen + " tegn.");
        }
        return trimmet;
    }

    public static String kutt(String verdi, int maks) {
        if (verdi == null) {
            return null;
        }
        return verdi.length() <= maks ? verdi : verdi.substring(0, maks - 1) + "…";
    }
}
