package no.nordicbit.railtrack.statistikk;

import java.util.List;

public final class StatistikkModeller {
    private StatistikkModeller() {}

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
