package no.nordicbit.railtrack.statistikk;

import no.nordicbit.railtrack.statistikk.StatistikkModeller.AntallRad;
import no.nordicbit.railtrack.statistikk.StatistikkModeller.DagTrend;
import no.nordicbit.railtrack.statistikk.StatistikkModeller.MaanedKategoriRad;
import no.nordicbit.railtrack.statistikk.StatistikkModeller.MaanedTrend;
import no.nordicbit.railtrack.statistikk.StatistikkModeller.OmradeStatistikk;
import no.nordicbit.railtrack.statistikk.StatistikkModeller.PeriodeSammenligning;
import no.nordicbit.railtrack.statistikk.StatistikkModeller.UkeTrend;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Dedikert SQL-aggregeringsmodul for styringsoversikten (/web/ledelse).
 * Bruker alltid COUNT(DISTINCT ...) ved fler-JOIN mot tidsserier for å utelukke kartesisk duplisering.
 */
@Repository
public class StatistikkRepository {

    private final JdbcClient jdbc;

    public StatistikkRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    public long hentIkkeTildelteAapne() {
        Long antall = jdbc.sql("""
                SELECT COUNT(*) FROM avvik
                WHERE arkivert = FALSE AND status <> 'Lukket' AND ansvarlig_id IS NULL
                """).query(Long.class).single();
        return antall == null ? 0L : antall;
    }

    public long hentTilKontroll() {
        Long antall = jdbc.sql("""
                SELECT COUNT(*) FROM avvik
                WHERE arkivert = FALSE AND status = 'Til kontroll'
                """).query(Long.class).single();
        return antall == null ? 0L : antall;
    }

    public List<DagTrend> hentTrendSiste7Dager() {
        return jdbc.sql("""
                SELECT TO_CHAR(d.dag, 'DD.MM') AS dato,
                       COUNT(DISTINCT a_inn.avvik_id) AS innmeldte,
                       COUNT(DISTINCT a_luk.avvik_id) AS lukkede
                FROM generate_series(CURRENT_DATE - INTERVAL '6 days', CURRENT_DATE, INTERVAL '1 day') AS d(dag)
                LEFT JOIN avvik a_inn
                       ON a_inn.arkivert = FALSE
                      AND (a_inn.opprettet_tid AT TIME ZONE 'Europe/Oslo')::date = d.dag::date
                LEFT JOIN avvik a_luk
                       ON a_luk.arkivert = FALSE
                      AND a_luk.lukket_tid IS NOT NULL
                      AND (a_luk.lukket_tid AT TIME ZONE 'Europe/Oslo')::date = d.dag::date
                GROUP BY d.dag
                ORDER BY d.dag ASC
                """)
                .query((rs, rowNum) -> new DagTrend(
                        rs.getString("dato"),
                        rs.getLong("innmeldte"),
                        rs.getLong("lukkede")))
                .list();
    }

    public List<UkeTrend> hentTrendSiste4Uker() {
        return jdbc.sql("""
                WITH uker AS (
                    SELECT u AS idx,
                           NOW() - ((4 - u) * INTERVAL '7 days') AS start_tid,
                           NOW() - ((3 - u) * INTERVAL '7 days') AS slutt_tid,
                           CASE u
                             WHEN 0 THEN 'Uke -3'
                             WHEN 1 THEN 'Uke -2'
                             WHEN 2 THEN 'Forrige uke'
                             ELSE 'Siste 7 d'
                           END AS etikett
                    FROM generate_series(0, 3) AS u
                )
                SELECT u.etikett,
                       COUNT(DISTINCT a_inn.avvik_id) AS innmeldte,
                       COUNT(DISTINCT a_luk.avvik_id) AS lukkede
                FROM uker u
                LEFT JOIN avvik a_inn
                       ON a_inn.arkivert = FALSE
                      AND a_inn.opprettet_tid >= u.start_tid
                      AND a_inn.opprettet_tid <  u.slutt_tid
                LEFT JOIN avvik a_luk
                       ON a_luk.arkivert = FALSE
                      AND a_luk.lukket_tid IS NOT NULL
                      AND a_luk.lukket_tid >= u.start_tid
                      AND a_luk.lukket_tid <  u.slutt_tid
                GROUP BY u.idx, u.etikett
                ORDER BY u.idx ASC
                """)
                .query((rs, rowNum) -> new UkeTrend(
                        rs.getString("etikett"),
                        rs.getLong("innmeldte"),
                        rs.getLong("lukkede")))
                .list();
    }

    public List<MaanedTrend> hentTrendSiste12Maaneder() {
        return jdbc.sql("""
                WITH maaneder AS (
                    SELECT date_trunc('month', NOW() AT TIME ZONE 'Europe/Oslo') - (m * INTERVAL '1 month') AS mnd
                    FROM generate_series(11, 0, -1) AS m
                )
                SELECT CASE EXTRACT(MONTH FROM m.mnd)::int
                         WHEN 1 THEN 'Jan' WHEN 2 THEN 'Feb' WHEN 3 THEN 'Mar' WHEN 4 THEN 'Apr'
                         WHEN 5 THEN 'Mai' WHEN 6 THEN 'Jun' WHEN 7 THEN 'Jul' WHEN 8 THEN 'Aug'
                         WHEN 9 THEN 'Sep' WHEN 10 THEN 'Okt' WHEN 11 THEN 'Nov' ELSE 'Des'
                       END AS etikett,
                       COUNT(DISTINCT a_inn.avvik_id) AS innmeldte,
                       COUNT(DISTINCT a_luk.avvik_id) AS lukkede
                FROM maaneder m
                LEFT JOIN avvik a_inn
                       ON a_inn.arkivert = FALSE
                      AND date_trunc('month', a_inn.opprettet_tid AT TIME ZONE 'Europe/Oslo') = m.mnd
                LEFT JOIN avvik a_luk
                       ON a_luk.arkivert = FALSE
                      AND a_luk.lukket_tid IS NOT NULL
                      AND date_trunc('month', a_luk.lukket_tid AT TIME ZONE 'Europe/Oslo') = m.mnd
                GROUP BY m.mnd
                ORDER BY m.mnd ASC
                """)
                .query((rs, rowNum) -> new MaanedTrend(
                        rs.getString("etikett"),
                        rs.getLong("innmeldte"),
                        rs.getLong("lukkede")))
                .list();
    }

    public List<MaanedKategoriRad> hentSesongPerKategori() {
        return jdbc.sql("""
                WITH maaneder AS (
                    SELECT date_trunc('month', NOW() AT TIME ZONE 'Europe/Oslo') - (m * INTERVAL '1 month') AS mnd
                    FROM generate_series(11, 0, -1) AS m
                )
                SELECT CASE EXTRACT(MONTH FROM m.mnd)::int
                         WHEN 1 THEN 'Jan' WHEN 2 THEN 'Feb' WHEN 3 THEN 'Mar' WHEN 4 THEN 'Apr'
                         WHEN 5 THEN 'Mai' WHEN 6 THEN 'Jun' WHEN 7 THEN 'Jul' WHEN 8 THEN 'Aug'
                         WHEN 9 THEN 'Sep' WHEN 10 THEN 'Okt' WHEN 11 THEN 'Nov' ELSE 'Des'
                       END AS maaned,
                       k.navn AS kategori,
                       COUNT(a.avvik_id) AS antall
                FROM maaneder m
                CROSS JOIN kategorier k
                LEFT JOIN avvik a
                       ON a.arkivert = FALSE
                      AND a.kategori_id = k.kategori_id
                      AND date_trunc('month', a.opprettet_tid AT TIME ZONE 'Europe/Oslo') = m.mnd
                GROUP BY m.mnd, k.kategori_id, k.navn
                ORDER BY m.mnd ASC, k.kategori_id ASC
                """)
                .query((rs, rowNum) -> new MaanedKategoriRad(
                        rs.getString("maaned"),
                        rs.getString("kategori"),
                        rs.getLong("antall")))
                .list();
    }

    public PeriodeSammenligning hentPeriodeSammenligning() {
        return jdbc.sql("""
                SELECT
                    COUNT(*) FILTER (WHERE opprettet_tid >= NOW() - INTERVAL '30 days') AS inn_naa,
                    COUNT(*) FILTER (WHERE opprettet_tid >= NOW() - INTERVAL '395 days' AND opprettet_tid < NOW() - INTERVAL '335 days') AS inn_fjor,
                    COUNT(*) FILTER (WHERE lukket_tid IS NOT NULL AND lukket_tid >= NOW() - INTERVAL '30 days') AS lukk_naa,
                    COUNT(*) FILTER (WHERE lukket_tid IS NOT NULL AND lukket_tid >= NOW() - INTERVAL '395 days' AND lukket_tid < NOW() - INTERVAL '335 days') AS lukk_fjor,
                    COUNT(*) FILTER (WHERE alvorlighetsgrad = 'Kritisk' AND opprettet_tid >= NOW() - INTERVAL '30 days') AS krit_naa,
                    COUNT(*) FILTER (WHERE alvorlighetsgrad = 'Kritisk' AND opprettet_tid >= NOW() - INTERVAL '395 days' AND opprettet_tid < NOW() - INTERVAL '335 days') AS krit_fjor,
                    COALESCE(AVG(EXTRACT(EPOCH FROM (lukket_tid - opprettet_tid)) / 3600.0)
                        FILTER (WHERE lukket_tid IS NOT NULL AND lukket_tid >= NOW() - INTERVAL '90 days'), 0) AS snitt_naa,
                    COALESCE(AVG(EXTRACT(EPOCH FROM (lukket_tid - opprettet_tid)) / 3600.0)
                        FILTER (WHERE lukket_tid IS NOT NULL AND lukket_tid >= NOW() - INTERVAL '395 days'), 0) AS snitt_aar
                FROM avvik
                WHERE arkivert = FALSE
                """)
                .query((rs, rowNum) -> new PeriodeSammenligning(
                        rs.getLong("inn_naa"),
                        rs.getLong("inn_fjor"),
                        rs.getLong("lukk_naa"),
                        rs.getLong("lukk_fjor"),
                        rs.getLong("krit_naa"),
                        rs.getLong("krit_fjor"),
                        rs.getDouble("snitt_naa"),
                        rs.getDouble("snitt_aar")))
                .single();
    }

    public List<OmradeStatistikk> hentStatistikkPerOmrade() {
        return jdbc.sql("""
                SELECT o.omrade_id,
                       o.navn AS omrade_navn,
                       COUNT(a.avvik_id) FILTER (WHERE a.arkivert = FALSE) AS totalt_aktive,
                       COUNT(a.avvik_id) FILTER (WHERE a.arkivert = FALSE AND a.status <> 'Lukket') AS aapne,
                       COUNT(a.avvik_id) FILTER (WHERE a.arkivert = FALSE AND a.status <> 'Lukket' AND a.alvorlighetsgrad = 'Kritisk') AS kritiske_aapne,
                       COUNT(a.avvik_id) FILTER (WHERE a.arkivert = FALSE AND a.status <> 'Lukket' AND a.alvorlighetsgrad = 'Høy') AS hoye_aapne,
                       COUNT(a.avvik_id) FILTER (WHERE a.arkivert = FALSE AND a.status <> 'Lukket' AND a.alvorlighetsgrad = 'Middels') AS middels_aapne,
                       COUNT(a.avvik_id) FILTER (WHERE a.arkivert = FALSE AND a.status <> 'Lukket' AND a.alvorlighetsgrad = 'Lav') AS lave_aapne,
                       COUNT(a.avvik_id) FILTER (WHERE a.arkivert = FALSE AND a.status = 'Lukket') AS lukkede
                FROM omrader o
                LEFT JOIN avvik a ON a.omrade_id = o.omrade_id
                GROUP BY o.omrade_id, o.navn
                ORDER BY o.omrade_id ASC
                """)
                .query((rs, rowNum) -> new OmradeStatistikk(
                        rs.getLong("omrade_id"),
                        rs.getString("omrade_navn"),
                        rs.getLong("totalt_aktive"),
                        rs.getLong("aapne"),
                        rs.getLong("kritiske_aapne"),
                        rs.getLong("hoye_aapne"),
                        rs.getLong("middels_aapne"),
                        rs.getLong("lave_aapne"),
                        rs.getLong("lukkede")))
                .list();
    }

    public List<AntallRad> hentStatistikkPerStatus() {
        return jdbc.sql("""
                SELECT status AS navn, COUNT(*) AS antall
                FROM avvik
                WHERE arkivert = FALSE
                GROUP BY status
                ORDER BY antall DESC, status ASC
                """)
                .query((rs, rowNum) -> new AntallRad(rs.getString("navn"), rs.getLong("antall")))
                .list();
    }

    public List<AntallRad> hentStatistikkPerKategori() {
        return jdbc.sql("""
                SELECT k.navn AS navn, COUNT(a.avvik_id) AS antall
                FROM kategorier k
                LEFT JOIN avvik a ON a.kategori_id = k.kategori_id AND a.arkivert = FALSE
                GROUP BY k.kategori_id, k.navn
                ORDER BY antall DESC, k.navn ASC
                """)
                .query((rs, rowNum) -> new AntallRad(rs.getString("navn"), rs.getLong("antall")))
                .list();
    }
}
