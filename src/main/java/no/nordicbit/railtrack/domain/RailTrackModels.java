package no.nordicbit.railtrack.domain;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;

public final class RailTrackModels {
    private RailTrackModels() {}

    public record Omrade(long id, String navn, String beskrivelse) {}

    public record Kategori(long id, String navn) {}

    public record Komponent(
            long id,
            String kode,
            String navn,
            long omradeId,
            String omradeNavn,
            long kategoriId,
            String kategoriNavn,
            String sted,
            String beskrivelse
    ) {
        public String visningsnavn() {
            return kode + " — " + navn;
        }
    }

    public record BrukerInfo(long id, String navn, String epost, Rolle rolle) {}

    public record BrukerMedHash(long id, String navn, String epost, String passordHash, Rolle rolle, boolean aktiv) {
        public BrukerInfo utenHash() {
            return new BrukerInfo(id, navn, epost, rolle);
        }
    }

    public record Inspeksjonsoppdrag(
            long id,
            long komponentId,
            String komponentKode,
            String komponentNavn,
            long omradeId,
            String omradeNavn,
            long kategoriId,
            String kategoriNavn,
            String sted,
            long tildeltTilId,
            String tildeltTilNavn,
            long opprettetAvId,
            String opprettetAvNavn,
            String tittel,
            String beskrivelse,
            InspeksjonStatus status,
            LocalDate planlagtDato,
            OffsetDateTime opprettetTid,
            long antallAvvik
    ) {}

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

    public record VedleggInnhold(VedleggInfo info, byte[] data) {}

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
        public AvvikFilter(
                Long omradeId,
                Long kategoriId,
                AvvikStatus status,
                Alvorlighetsgrad alvorlighetsgrad,
                String sok,
                String sortering) {
            this(omradeId, kategoriId, status, alvorlighetsgrad, sok, sortering, null, null, null);
        }

        public AvvikFilter medKunForBruker(Long brukerId) {
            return new AvvikFilter(
                    omradeId, kategoriId, status, alvorlighetsgrad, sok, sortering, brukerId, kunAapne, kunUtildelte);
        }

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
    ) {
        public OpprettAvvikKommando(
                Long omradeId,
                Long kategoriId,
                String tittel,
                String sted,
                String beskrivelse,
                String alvorlighetsgrad,
                String vedleggRef) {
            this(omradeId, kategoriId, null, null, tittel, sted, beskrivelse, alvorlighetsgrad, vedleggRef);
        }
    }

    public record OppdaterAvvikKommando(
            String status,
            String alvorlighetsgrad,
            Long ansvarligId,
            Boolean fjernAnsvarlig,
            String oppdragsbeskrivelse,
            String kommentar
    ) {
        public OppdaterAvvikKommando(
                String status,
                String alvorlighetsgrad,
                Long ansvarligId,
                Boolean fjernAnsvarlig,
                String kommentar) {
            this(status, alvorlighetsgrad, ansvarligId, fjernAnsvarlig, null, kommentar);
        }
    }

    public record OpprettVurderingKommando(
            String vurderingstype,
            String innhold
    ) {}

    public record OpprettInspeksjonsoppdragKommando(
            Long komponentId,
            Long tildeltTilId,
            String tittel,
            String beskrivelse,
            String planlagtDato
    ) {}

    public record OppdaterInspeksjonsoppdragKommando(
            String status
    ) {}

    public record OmradeStatistikk(
            long omradeId,
            String omradeNavn,
            long totaltAktive,
            long aapne,
            long kritiskeAapne,
            long hoyeAapne,
            long middelsAapne,
            long laveAapne,
            long lukkede
    ) {}

    public record AntallRad(String navn, long antall) {}

    public record DagTrend(String dato, long innmeldte, long lukkede) {}

    public record UkeTrend(String ukeEtikett, long innmeldte, long lukkede) {}

    public record MaanedTrend(String maanedEtikett, long innmeldte, long lukkede) {}

    public record MaanedKategoriRad(String maanedEtikett, String kategoriNavn, long antall) {}

    public record PeriodeSammenligning(
            long innmeldteNaa30d,
            long innmeldteFjor30d,
            long lukkedeNaa30d,
            long lukkedeFjor30d,
            long kritiskeNaa30d,
            long kritiskeFjor30d,
            double snittBehandlingTimerNaa,
            double snittBehandlingTimerAar
    ) {}

    public record StatistikkOversikt(
            long totaltAapne,
            long totaltKritiskeAapne,
            long totaltLukkede,
            long ikkeTildelteAapne,
            long tilKontroll,
            List<OmradeStatistikk> perOmrade,
            List<AntallRad> perStatus,
            List<AntallRad> perKategori,
            List<DagTrend> trendSiste7Dager,
            List<UkeTrend> trendSiste4Uker,
            List<MaanedTrend> trendSiste12Maaneder,
            List<MaanedKategoriRad> sesongPerKategori,
            PeriodeSammenligning periodeSammenligning
    ) {}
}
