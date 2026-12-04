package no.nordicbit.railtrack.inspeksjon;

import no.nordicbit.railtrack.felles.TekstValidering;

/**
 * Verditype (Parse, Don't Validate) for obligatorisk oppdragsbeskrivelse (END-03).
 * Kan ikke konstrueres tom eller under 5 tegn — sikrer at ubeskrevne oppdrag er umulige i typen.
 */
public record Oppdragsbeskrivelse(String tekst) {

    public static final int MIN_LENGDE = 5;
    public static final int MAKS_LENGDE = 2000;

    public Oppdragsbeskrivelse {
        tekst = TekstValidering.krevTekst(tekst, "Oppdragsbeskrivelse", MIN_LENGDE, MAKS_LENGDE);
    }

    public static Oppdragsbeskrivelse fra(String tekst) {
        return new Oppdragsbeskrivelse(tekst);
    }

    public static Oppdragsbeskrivelse valgfri(String tekst) {
        if (tekst == null || tekst.isBlank()) {
            return null;
        }
        return new Oppdragsbeskrivelse(tekst);
    }
}
