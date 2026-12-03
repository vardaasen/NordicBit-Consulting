package no.nordicbit.railtrack.repository;

import no.nordicbit.railtrack.domain.Alvorlighetsgrad;
import no.nordicbit.railtrack.domain.AvvikStatus;
import no.nordicbit.railtrack.domain.RailTrackModels.AntallRad;
import no.nordicbit.railtrack.domain.RailTrackModels.AvvikFilter;
import no.nordicbit.railtrack.domain.RailTrackModels.AvvikOversikt;
import no.nordicbit.railtrack.domain.RailTrackModels.DagTrend;
import no.nordicbit.railtrack.domain.RailTrackModels.DuplikatTreff;
import no.nordicbit.railtrack.domain.RailTrackModels.FagligVurdering;
import no.nordicbit.railtrack.domain.RailTrackModels.HistorikkInnslag;
import no.nordicbit.railtrack.domain.RailTrackModels.MaanedKategoriRad;
import no.nordicbit.railtrack.domain.RailTrackModels.MaanedTrend;
import no.nordicbit.railtrack.domain.RailTrackModels.OmradeStatistikk;
import no.nordicbit.railtrack.domain.RailTrackModels.PeriodeSammenligning;
import no.nordicbit.railtrack.domain.RailTrackModels.StedForslag;
import no.nordicbit.railtrack.domain.RailTrackModels.UkeTrend;
import no.nordicbit.railtrack.domain.Rolle;
import no.nordicbit.railtrack.domain.Vurderingstype;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.OffsetDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Repository
public class AvvikRepository {

    private static final String BASE_SELECT = """
            SELECT a.avvik_id,
                   a.omrade_id, o.navn AS omrade_navn,
                   a.kategori_id, k.navn AS kategori_navn,
                   a.komponent_id, komp.kode AS komponent_kode, komp.navn AS komponent_navn,
                   a.inspeksjonsoppdrag_id,
                   a.innmelder_id, inn.navn AS innmelder_navn,
                   a.ansvarlig_id, ans.navn AS ansvarlig_navn,
                   a.tittel, a.sted, a.beskrivelse, a.oppdragsbeskrivelse,
                   a.alvorlighetsgrad, a.status, a.arkivert, a.vedlegg_ref,
                   (SELECT COUNT(*) FROM avvik_vedlegg av WHERE av.avvik_id = a.avvik_id) AS antall_vedlegg,
                   a.opprettet_tid, a.oppdatert_tid, a.lukket_tid
            FROM avvik a
            INNER JOIN omrader o ON o.omrade_id = a.omrade_id
            INNER JOIN kategorier k ON k.kategori_id = a.kategori_id
            LEFT JOIN komponenter komp ON komp.komponent_id = a.komponent_id
            INNER JOIN brukere inn ON inn.bruker_id = a.innmelder_id
            LEFT JOIN brukere ans ON ans.bruker_id = a.ansvarlig_id
            """;

    private final JdbcClient jdbc;

    public AvvikRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    public List<AvvikOversikt> sok(AvvikFilter filter) {
        var sql = new StringBuilder(BASE_SELECT).append(" WHERE a.arkivert = FALSE ");
        Map<String, Object> params = new LinkedHashMap<>();

        if (filter.omradeId() != null) {
            sql.append(" AND a.omrade_id = :omradeId ");
            params.put("omradeId", filter.omradeId());
        }
        if (filter.kategoriId() != null) {
            sql.append(" AND a.kategori_id = :kategoriId ");
            params.put("kategoriId", filter.kategoriId());
        }
        if (filter.status() != null) {
            sql.append(" AND a.status = :status ");
            params.put("status", filter.status().dbVerdi());
        }
        if (filter.alvorlighetsgrad() != null) {
            sql.append(" AND a.alvorlighetsgrad = :alvorlighet ");
            params.put("alvorlighet", filter.alvorlighetsgrad().dbVerdi());
        }
        if (filter.kunForBrukerId() != null) {
            sql.append(" AND (a.innmelder_id = :kunForBrukerId OR a.ansvarlig_id = :kunForBrukerId) ");
            params.put("kunForBrukerId", filter.kunForBrukerId());
        }
        if (Boolean.TRUE.equals(filter.kunAapne())) {
            sql.append(" AND a.status <> 'Lukket' ");
        }
        if (Boolean.TRUE.equals(filter.kunUtildelte())) {
            sql.append(" AND a.ansvarlig_id IS NULL AND a.status <> 'Lukket' ");
        }
        if (filter.sok() != null && !filter.sok().isBlank()) {
            sql.append("""
                     AND (a.tittel ILIKE :sok OR a.sted ILIKE :sok OR a.beskrivelse ILIKE :sok
                          OR komp.kode ILIKE :sok OR komp.navn ILIKE :sok)
                    """);
            params.put("sok", "%" + filter.sok().trim() + "%");
        }

        // Ekte 3NF: numerisk rangering skjer deterministisk i SQL CASE uten redundant kolonne
        String sortering = filter.sortering() == null ? "alvorlighet" : filter.sortering().toLowerCase();
        switch (sortering) {
            case "nyeste" -> sql.append(" ORDER BY a.opprettet_tid DESC, a.avvik_id DESC ");
            case "eldste" -> sql.append(" ORDER BY a.opprettet_tid ASC, a.avvik_id ASC ");
            default -> sql.append("""
                     ORDER BY
                       CASE a.alvorlighetsgrad
                         WHEN 'Kritisk' THEN 4
                         WHEN 'Høy'     THEN 3
                         WHEN 'Middels' THEN 2
                         ELSE 1
                       END DESC,
                       a.opprettet_tid DESC,
                       a.avvik_id DESC
                    """);
        }

        JdbcClient.StatementSpec stmt = jdbc.sql(sql.toString());
        for (var entry : params.entrySet()) {
            stmt = stmt.param(entry.getKey(), entry.getValue());
        }
        return stmt.query(this::mapAvvik).list();
    }

    public Optional<AvvikOversikt> finnMedId(long avvikId) {
        return jdbc.sql(BASE_SELECT + " WHERE a.avvik_id = :id ")
                .param("id", avvikId)
                .query(this::mapAvvik)
                .optional();
    }

    public long opprett(
            long omradeId,
            long kategoriId,
            Long komponentId,
            Long inspeksjonsoppdragId,
            long innmelderId,
            String tittel,
            String sted,
            String beskrivelse,
            Alvorlighetsgrad alvorlighetsgrad,
            String vedleggRef) {
        return jdbc.sql("""
                INSERT INTO avvik (omrade_id, kategori_id, komponent_id, inspeksjonsoppdrag_id, innmelder_id,
                                   tittel, sted, beskrivelse, alvorlighetsgrad, status, vedlegg_ref)
                VALUES (:omradeId, :kategoriId, :komponentId, :inspeksjonsoppdragId, :innmelderId,
                        :tittel, :sted, :beskrivelse, :alvorlighet, 'Registrert', :vedleggRef)
                RETURNING avvik_id
                """)
                .param("omradeId", omradeId)
                .param("kategoriId", kategoriId)
                .param("komponentId", komponentId)
                .param("inspeksjonsoppdragId", inspeksjonsoppdragId)
                .param("innmelderId", innmelderId)
                .param("tittel", tittel)
                .param("sted", sted)
                .param("beskrivelse", beskrivelse)
                .param("alvorlighet", alvorlighetsgrad.dbVerdi())
                .param("vedleggRef", vedleggRef)
                .query(Long.class)
                .single();
    }

    public void oppdater(
            long avvikId,
            AvvikStatus status,
            Alvorlighetsgrad alvorlighetsgrad,
            Long ansvarligId,
            String oppdragsbeskrivelse,
            boolean lukkesNa) {
        jdbc.sql("""
                UPDATE avvik
                SET status = :status,
                    alvorlighetsgrad = :alvorlighet,
                    ansvarlig_id = :ansvarligId,
                    oppdragsbeskrivelse = :oppdragsbeskrivelse,
                    oppdatert_tid = NOW(),
                    lukket_tid = CASE WHEN :lukkesNa THEN NOW() ELSE lukket_tid END
                WHERE avvik_id = :id
                """)
                .param("status", status.dbVerdi())
                .param("alvorlighet", alvorlighetsgrad.dbVerdi())
                .param("ansvarligId", ansvarligId)
                .param("oppdragsbeskrivelse", oppdragsbeskrivelse)
                .param("lukkesNa", lukkesNa)
                .param("id", avvikId)
                .update();
    }

    public void arkiver(long avvikId) {
        jdbc.sql("UPDATE avvik SET arkivert = TRUE, oppdatert_tid = NOW() WHERE avvik_id = :id")
                .param("id", avvikId)
                .update();
    }

    public long leggTilVurdering(long avvikId, long forfatterId, Vurderingstype type, String innhold) {
        return jdbc.sql("""
                INSERT INTO faglige_vurderinger (avvik_id, forfatter_id, vurderingstype, innhold)
                VALUES (:avvikId, :forfatterId, :type, :innhold)
                RETURNING vurdering_id
                """)
                .param("avvikId", avvikId)
                .param("forfatterId", forfatterId)
                .param("type", type.dbVerdi())
                .param("innhold", innhold)
                .query(Long.class)
                .single();
    }

    public List<FagligVurdering> hentVurderinger(long avvikId) {
        return jdbc.sql("""
                SELECT v.vurdering_id, v.avvik_id, v.forfatter_id,
                       b.navn AS forfatter_navn, b.rolle AS forfatter_rolle,
                       v.vurderingstype, v.innhold, v.opprettet_tid
                FROM faglige_vurderinger v
                INNER JOIN brukere b ON b.bruker_id = v.forfatter_id
                WHERE v.avvik_id = :avvikId
                ORDER BY v.opprettet_tid ASC, v.vurdering_id ASC
                """)
                .param("avvikId", avvikId)
                .query((rs, rowNum) -> new FagligVurdering(
                        rs.getLong("vurdering_id"),
                        rs.getLong("avvik_id"),
                        rs.getLong("forfatter_id"),
                        rs.getString("forfatter_navn"),
                        Rolle.valueOf(rs.getString("forfatter_rolle")),
                        Vurderingstype.fraTekst(rs.getString("vurderingstype")),
                        rs.getString("innhold"),
                        rs.getObject("opprettet_tid", OffsetDateTime.class)))
                .list();
    }

    public void leggTilHistorikk(long avvikId, long endretAvId, String felt, String gammelVerdi, String nyVerdi, String kommentar) {
        jdbc.sql("""
                INSERT INTO avvik_historikk (avvik_id, endret_av_id, felt, gammel_verdi, ny_verdi, kommentar)
                VALUES (:avvikId, :endretAvId, :felt, :gammelVerdi, :nyVerdi, :kommentar)
                """)
                .param("avvikId", avvikId)
                .param("endretAvId", endretAvId)
                .param("felt", felt)
                .param("gammelVerdi", gammelVerdi)
                .param("nyVerdi", nyVerdi)
                .param("kommentar", kommentar)
                .update();
    }

    public List<HistorikkInnslag> hentHistorikk(long avvikId) {
        return jdbc.sql("""
                SELECT h.historikk_id, h.avvik_id, h.endret_av_id,
                       b.navn AS endret_av_navn,
                       h.felt, h.gammel_verdi, h.ny_verdi, h.kommentar, h.endret_tid
                FROM avvik_historikk h
                INNER JOIN brukere b ON b.bruker_id = h.endret_av_id
                WHERE h.avvik_id = :avvikId
                ORDER BY h.endret_tid ASC, h.historikk_id ASC
                """)
                .param("avvikId", avvikId)
                .query((rs, rowNum) -> new HistorikkInnslag(
                        rs.getLong("historikk_id"),
                        rs.getLong("avvik_id"),
                        rs.getLong("endret_av_id"),
                        rs.getString("endret_av_navn"),
                        rs.getString("felt"),
                        rs.getString("gammel_verdi"),
                        rs.getString("ny_verdi"),
                        rs.getString("kommentar"),
                        rs.getObject("endret_tid", OffsetDateTime.class)))
                .list();
    }

    public List<DuplikatTreff> finnMuligeDuplikater(Long omradeId, Long kategoriId, Long komponentId, String sted) {
        String stedSok = (sted == null || sted.trim().length() < 3) ? null : "%" + sted.trim() + "%";
        var sql = new StringBuilder("""
                SELECT a.avvik_id, a.tittel, a.sted, a.beskrivelse,
                       o.navn AS omrade_navn, a.kategori_id, k.navn AS kategori_navn,
                       a.komponent_id, komp.kode AS komponent_kode, komp.navn AS komponent_navn,
                       a.status, a.alvorlighetsgrad, a.opprettet_tid
                FROM avvik a
                INNER JOIN omrader o ON o.omrade_id = a.omrade_id
                INNER JOIN kategorier k ON k.kategori_id = a.kategori_id
                LEFT JOIN komponenter komp ON komp.komponent_id = a.komponent_id
                WHERE a.arkivert = FALSE
                  AND a.status <> 'Lukket'
                """);
        Map<String, Object> params = new LinkedHashMap<>();

        if (omradeId != null) {
            sql.append(" AND a.omrade_id = :omradeId ");
            params.put("omradeId", omradeId);
        }

        var orParts = new java.util.ArrayList<String>();
        if (komponentId != null) {
            orParts.add("a.komponent_id = :komponentId");
            params.put("komponentId", komponentId);
        }
        if (stedSok != null) {
            orParts.add("a.sted ILIKE :stedSok");
            params.put("stedSok", stedSok);
        }
        if (kategoriId != null) {
            orParts.add("(a.kategori_id = :kategoriId AND a.opprettet_tid >= NOW() - INTERVAL '14 days')");
            params.put("kategoriId", kategoriId);
        }
        if (orParts.isEmpty()) {
            return List.of();
        }
        sql.append(" AND (").append(String.join(" OR ", orParts)).append(") ");

        if (komponentId != null) {
            sql.append(" ORDER BY CASE WHEN a.komponent_id = :komponentId THEN 0 ELSE 1 END ASC, a.opprettet_tid DESC LIMIT 5 ");
        } else {
            sql.append(" ORDER BY a.opprettet_tid DESC LIMIT 5 ");
        }

        JdbcClient.StatementSpec stmt = jdbc.sql(sql.toString());
        for (var entry : params.entrySet()) {
            stmt = stmt.param(entry.getKey(), entry.getValue());
        }
        return stmt.query((rs, rowNum) -> {
            long kompIdRaw = rs.getLong("komponent_id");
            Long kompId = rs.wasNull() ? null : kompIdRaw;
            return new DuplikatTreff(
                    rs.getLong("avvik_id"),
                    rs.getString("tittel"),
                    rs.getString("sted"),
                    rs.getString("beskrivelse"),
                    rs.getString("omrade_navn"),
                    rs.getLong("kategori_id"),
                    rs.getString("kategori_navn"),
                    kompId,
                    rs.getString("komponent_kode"),
                    rs.getString("komponent_navn"),
                    AvvikStatus.fraTekst(rs.getString("status")),
                    Alvorlighetsgrad.fraTekst(rs.getString("alvorlighetsgrad")),
                    rs.getObject("opprettet_tid", OffsetDateTime.class));
        }).list();
    }

    public List<StedForslag> hentKjenteSteder() {
        return jdbc.sql("""
                SELECT DISTINCT omrade_id, sted
                FROM avvik
                WHERE arkivert = FALSE
                ORDER BY omrade_id ASC, sted ASC
                """)
                .query((rs, rowNum) -> new StedForslag(
                        rs.getLong("omrade_id"),
                        rs.getString("sted")))
                .list();
    }

    public long hentIkkeTildelteAapne() {
        Long antall = jdbc.sql("""
                SELECT COUNT(*)
                FROM avvik
                WHERE arkivert = FALSE AND status <> 'Lukket' AND ansvarlig_id IS NULL
                """)
                .query(Long.class)
                .single();
        return antall == null ? 0L : antall;
    }

    public long hentTilKontroll() {
        Long antall = jdbc.sql("""
                SELECT COUNT(*)
                FROM avvik
                WHERE arkivert = FALSE AND status = 'Til kontroll'
                """)
                .query(Long.class)
                .single();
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

    private AvvikOversikt mapAvvik(ResultSet rs, int rowNum) throws SQLException {
        long ansIdRaw = rs.getLong("ansvarlig_id");
        Long ansvarligId = rs.wasNull() ? null : ansIdRaw;
        long kompIdRaw = rs.getLong("komponent_id");
        Long komponentId = rs.wasNull() ? null : kompIdRaw;
        long inspIdRaw = rs.getLong("inspeksjonsoppdrag_id");
        Long inspeksjonsoppdragId = rs.wasNull() ? null : inspIdRaw;
        return new AvvikOversikt(
                rs.getLong("avvik_id"),
                rs.getLong("omrade_id"),
                rs.getString("omrade_navn"),
                rs.getLong("kategori_id"),
                rs.getString("kategori_navn"),
                komponentId,
                rs.getString("komponent_kode"),
                rs.getString("komponent_navn"),
                inspeksjonsoppdragId,
                rs.getLong("innmelder_id"),
                rs.getString("innmelder_navn"),
                ansvarligId,
                rs.getString("ansvarlig_navn"),
                rs.getString("tittel"),
                rs.getString("sted"),
                rs.getString("beskrivelse"),
                rs.getString("oppdragsbeskrivelse"),
                Alvorlighetsgrad.fraTekst(rs.getString("alvorlighetsgrad")),
                AvvikStatus.fraTekst(rs.getString("status")),
                rs.getBoolean("arkivert"),
                rs.getString("vedlegg_ref"),
                rs.getLong("antall_vedlegg"),
                rs.getObject("opprettet_tid", OffsetDateTime.class),
                rs.getObject("oppdatert_tid", OffsetDateTime.class),
                rs.getObject("lukket_tid", OffsetDateTime.class)
        );
    }
}
