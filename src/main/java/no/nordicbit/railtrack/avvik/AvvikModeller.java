package no.nordicbit.railtrack.avvik;

import no.nordicbit.railtrack.bruker.Rolle;
import no.nordicbit.railtrack.vedlegg.VedleggInfo;

import java.time.OffsetDateTime;
import java.util.List;

public final class AvvikModeller {
    private AvvikModeller() {}

    public record AvvikOversikt(
            long id,
            long omradeId,
            String omradeNavn,
            long kategoriId,
            String kategoriNavn,
            Long komponentId,
            String komponentKode,
            String komponentNavn,
            Long inspeksjonsoppdragId,
            long innmelderId,
            String innmelderNavn,
            Long ansvarligId,
            String ansvarligNavn,
            String tittel,
            String sted,
            String beskrivelse,
            String oppdragsbeskrivelse,
            Alvorlighetsgrad alvorlighetsgrad,
            AvvikStatus status,
            boolean arkivert,
            String vedleggRef,
            long antallVedlegg,
            boolean godkjentAvKvalitet,
            OffsetDateTime opprettetTid,
            OffsetDateTime oppdatertTid,
            OffsetDateTime lukketTid
    ) {}

    public record FagligVurdering(
            long id,
            long avvikId,
            long forfatterId,
            String forfatterNavn,
            Rolle forfatterRolle,
            Vurderingstype vurderingstype,
            String innhold,
            OffsetDateTime opprettetTid
    ) {}

    public record HistorikkInnslag(
            long id,
            long avvikId,
            long endretAvId,
            String endretAvNavn,
            String felt,
            String gammelVerdi,
            String nyVerdi,
            String kommentar,
            OffsetDateTime endretTid
    ) {}

    public record AvvikDetalj(
            AvvikOversikt avvik,
            List<FagligVurdering> vurderinger,
            List<HistorikkInnslag> historikk,
            List<VedleggInfo> vedlegg
    ) {}

    public record DuplikatTreff(
            long id,
            String tittel,
            String sted,
            String beskrivelse,
            String omradeNavn,
            long kategoriId,
            String kategoriNavn,
            Long komponentId,
            String komponentKode,
            String komponentNavn,
            AvvikStatus status,
            Alvorlighetsgrad alvorlighetsgrad,
            OffsetDateTime opprettetTid
    ) {}

    public record StedForslag(long omradeId, String sted) {}

    public record AvvikFilter(
            Long omradeId,
            Long kategoriId,
            AvvikStatus status,
            Alvorlighetsgrad alvorlighetsgrad,
            String sok,
            String sortering,
            Long kunForBrukerId,
            Boolean kunAapne,
            Boolean kunUtildelte
    ) {
        public static AvvikFilter tomt() {
            return new AvvikFilter(null, null, null, null, null, "alvorlighet", null, null, null);
        }
    }

    public record OpprettAvvikKommando(
            Long omradeId,
            Long kategoriId,
            Long komponentId,
            Long inspeksjonsoppdragId,
            String tittel,
            String sted,
            String beskrivelse,
            String alvorlighetsgrad,
            String vedleggRef
    ) {}

    public record OppdaterAvvikKommando(
            String status,
            String alvorlighetsgrad,
            Long ansvarligId,
            Boolean fjernAnsvarlig,
            String oppdragsbeskrivelse,
            String kommentar
    ) {}

    public record OpprettVurderingKommando(
            String vurderingstype,
            String innhold
    ) {}
}
