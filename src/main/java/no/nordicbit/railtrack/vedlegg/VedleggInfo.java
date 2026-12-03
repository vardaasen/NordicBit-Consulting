package no.nordicbit.railtrack.vedlegg;

import java.time.OffsetDateTime;

public record VedleggInfo(
        long id,
        long avvikId,
        long opplastetAvId,
        String opplastetAvNavn,
        String filnavn,
        String innholdstype,
        int storrelseBytes,
        OffsetDateTime opprettetTid
) {
    public boolean erBilde() {
        return innholdstype != null && innholdstype.startsWith("image/");
    }
}
