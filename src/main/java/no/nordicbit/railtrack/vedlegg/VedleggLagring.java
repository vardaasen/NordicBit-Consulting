package no.nordicbit.railtrack.vedlegg;

import java.util.List;
import java.util.Optional;

/**
 * Smal lagringsport (Dependency Inversion — ADR-008).
 * Implementert med PostgreSQL BYTEA i v2; kan byttes mot kryptert objektlagring (S3/Azure Blob)
 * uten å endre tjenestelag, API eller brukergrensesnitt.
 */
public interface VedleggLagring {
    List<VedleggInfo> hentForAvvik(long avvikId);

    Optional<VedleggInnhold> hentInnhold(long avvikId, long vedleggId);

    long lagre(long avvikId, long opplastetAvId, VedleggFil fil);
}
