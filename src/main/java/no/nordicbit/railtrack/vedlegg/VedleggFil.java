package no.nordicbit.railtrack.vedlegg;

import no.nordicbit.railtrack.felles.DomeneUnntak.ValideringsException;
import no.nordicbit.railtrack.felles.TekstValidering;

import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.Set;

/**
 * Verditype (Parse, Don't Validate):
 * Validerer størrelse (<= 5 MB), MIME-hviteliste, faktisk filsignatur (magic bytes), saniterer filnavn
 * og gjør defensiv kopi i den kompakte konstruktøren. En ugyldig fil kan aldri eksistere som domeneobjekt.
 */
public record VedleggFil(String filnavn, String innholdstype, byte[] data) {

    public static final int MAKS_BYTES = 5 * 1024 * 1024;
    private static final Set<String> TILLATTE_MIME = Set.of(
            "image/jpeg",
            "image/png",
            "image/webp",
            "application/pdf"
    );

    public VedleggFil {
        if (data == null || data.length == 0) {
            throw new ValideringsException("Filen kan ikke være tom.");
        }
        if (data.length > MAKS_BYTES) {
            throw new ValideringsException("Filen overstiger maksgrensen på 5 MB.");
        }
        String normalisertMime = innholdstype == null
                ? "" : innholdstype.toLowerCase(Locale.ROOT).split(";")[0].trim();
        if (!TILLATTE_MIME.contains(normalisertMime)) {
            throw new ValideringsException("Ugyldig filtype. Kun JPG, PNG, WebP og PDF er tillatt.");
        }
        if (!matcherFilsignatur(normalisertMime, data)) {
            throw new ValideringsException("Filinnholdet samsvarer ikke med oppgitt filtype (" + normalisertMime + ").");
        }
        filnavn = saniterFilnavn(filnavn, normalisertMime);
        innholdstype = normalisertMime;
        data = data.clone();
    }

    public static VedleggFil parse(String originalFilnavn, String innholdstype, byte[] data) {
        return new VedleggFil(originalFilnavn, innholdstype, data);
    }

    @Override
    public byte[] data() {
        return data.clone();
    }

    public boolean erPdf() {
        return "application/pdf".equals(innholdstype);
    }

    private static boolean matcherFilsignatur(String mime, byte[] data) {
        return switch (mime) {
            case "image/png" -> data.length >= 8
                    && (data[0] & 0xFF) == 0x89
                    && data[1] == 0x50 && data[2] == 0x4E && data[3] == 0x47
                    && data[4] == 0x0D && data[5] == 0x0A && data[6] == 0x1A && data[7] == 0x0A;
            case "image/jpeg" -> data.length >= 3
                    && (data[0] & 0xFF) == 0xFF
                    && (data[1] & 0xFF) == 0xD8
                    && (data[2] & 0xFF) == 0xFF;
            case "image/webp" -> data.length >= 12
                    && new String(data, 0, 4, StandardCharsets.US_ASCII).equals("RIFF")
                    && new String(data, 8, 4, StandardCharsets.US_ASCII).equals("WEBP");
            case "application/pdf" -> data.length >= 5
                    && new String(data, 0, 5, StandardCharsets.US_ASCII).equals("%PDF-");
            default -> false;
        };
    }

    private static String saniterFilnavn(String original, String mime) {
        String base = original == null ? "" : original.replace('\\', '/');
        int sisteSlash = base.lastIndexOf('/');
        if (sisteSlash >= 0) {
            base = base.substring(sisteSlash + 1);
        }
        base = base.replaceAll("[^a-zA-Z0-9._æøåÆØÅ-]", "_").trim();
        if (base.isEmpty() || base.equals(".") || base.equals("..")) {
            String ext = switch (mime) {
                case "image/png" -> ".png";
                case "image/jpeg" -> ".jpg";
                case "image/webp" -> ".webp";
                default -> ".pdf";
            };
            base = "vedlegg" + ext;
        }
        return TekstValidering.kutt(base, 180);
    }
}
