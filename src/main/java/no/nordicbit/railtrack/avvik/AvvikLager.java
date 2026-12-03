package no.nordicbit.railtrack.avvik;

import no.nordicbit.railtrack.avvik.AvvikModeller.AvvikFilter;
import no.nordicbit.railtrack.avvik.AvvikModeller.AvvikOversikt;
import no.nordicbit.railtrack.avvik.AvvikModeller.DuplikatTreff;
import no.nordicbit.railtrack.avvik.AvvikModeller.FagligVurdering;
import no.nordicbit.railtrack.avvik.AvvikModeller.HistorikkInnslag;
import no.nordicbit.railtrack.avvik.AvvikModeller.StedForslag;

import java.util.List;
import java.util.Optional;

/**
 * Smal lagringsport for avvik (ADR-008): muliggjør raske domene-enhetstester uten Spring/DB.
 */
public interface AvvikLager {
    List<AvvikOversikt> sok(AvvikFilter filter);

    Optional<AvvikOversikt> finnMedId(long avvikId);

    long opprett(
            long omradeId,
            long kategoriId,
            Long komponentId,
            Long inspeksjonsoppdragId,
            long innmelderId,
            String tittel,
            String sted,
            String beskrivelse,
            Alvorlighetsgrad alvorlighetsgrad,
            String vedleggRef);

    void oppdater(
            long avvikId,
            AvvikStatus status,
            Alvorlighetsgrad alvorlighetsgrad,
            Long ansvarligId,
            String oppdragsbeskrivelse,
            boolean lukkesNa);

    void arkiver(long avvikId);

    long leggTilVurdering(long avvikId, long forfatterId, Vurderingstype type, String innhold);

    List<FagligVurdering> hentVurderinger(long avvikId);

    void leggTilHistorikk(long avvikId, long endretAvId, String felt, String gammelVerdi, String nyVerdi, String kommentar);

    List<HistorikkInnslag> hentHistorikk(long avvikId);

    List<DuplikatTreff> finnMuligeDuplikater(Long omradeId, Long kategoriId, Long komponentId, String sted);

    List<StedForslag> hentKjenteSteder();
}
