package no.nordicbit.railtrack.avvik;

import no.nordicbit.railtrack.avvik.AvvikModeller.AvvikFilter;
import no.nordicbit.railtrack.avvik.AvvikModeller.AvvikOversikt;
import no.nordicbit.railtrack.avvik.AvvikModeller.DuplikatTreff;
import no.nordicbit.railtrack.avvik.AvvikModeller.FagligVurdering;
import no.nordicbit.railtrack.avvik.AvvikModeller.HistorikkInnslag;
import no.nordicbit.railtrack.avvik.AvvikModeller.StedForslag;
import no.nordicbit.railtrack.bruker.Rolle;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Repository
public class PostgresAvvikLager implements AvvikLager {

    private static final String BASE_SELECT = """
            SELECT a.avvik_id,
                   a.omrade_id, o.navn AS omrade_navn,
                   a.kategori_id, k.navn AS kategori_navn,
                   a.komponent_id, komp.kode AS komponent_kode, komp.navn AS komponent_navn,
                   a.inspeksjonsoppdrag_id,
                   a.innmelder_id, inn.navn AS innmelder_navn, inn.rolle AS innmelder_rolle,
                   a.ansvarlig_id, ans.navn AS ansvarlig_navn, ans.rolle AS ansvarlig_rolle,
                   a.tittel, a.sted, a.beskrivelse, a.oppdragsbeskrivelse,
                   a.alvorlighetsgrad, a.status, a.arkivert, a.vedlegg_ref,
                   (SELECT COUNT(*) FROM avvik_vedlegg av WHERE av.avvik_id = a.avvik_id) AS antall_vedlegg,
                   EXISTS (
                       SELECT 1 FROM faglige_vurderinger kv
                       INNER JOIN brukere kvb ON kvb.bruker_id = kv.forfatter_id
                       WHERE kv.avvik_id = a.avvik_id
                         AND kv.vurderingstype = 'Kvalitetskontroll'
                         AND kvb.rolle = 'KVALITETSINGENIOR'
                         AND kv.opprettet_tid >= COALESCE(
                             (SELECT MAX(h.endret_tid) FROM avvik_historikk h
                              WHERE h.avvik_id = a.avvik_id AND h.felt = 'status' AND h.ny_verdi = 'Til kontroll'),
                             a.opprettet_tid)
                   ) AS godkjent_av_kvalitet,
                   a.opprettet_tid, a.oppdatert_tid, a.lukket_tid
            FROM avvik a
            INNER JOIN omrader o ON o.omrade_id = a.omrade_id
            INNER JOIN kategorier k ON k.kategori_id = a.kategori_id
            LEFT JOIN komponenter komp ON komp.komponent_id = a.komponent_id
            INNER JOIN brukere inn ON inn.bruker_id = a.innmelder_id
            LEFT JOIN brukere ans ON ans.bruker_id = a.ansvarlig_id
            """;

    private final JdbcClient jdbc;

    public PostgresAvvikLager(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    @Override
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

    @Override
    public Optional<AvvikOversikt> finnMedId(long avvikId) {
        return jdbc.sql(BASE_SELECT + " WHERE a.avvik_id = :id ")
                .param("id", avvikId)
                .query(this::mapAvvik)
                .optional();
    }

    @Override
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

    @Override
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

    @Override
    public void arkiver(long avvikId) {
        jdbc.sql("UPDATE avvik SET arkivert = TRUE, oppdatert_tid = NOW() WHERE avvik_id = :id")
                .param("id", avvikId)
                .update();
    }

    @Override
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

    @Override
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

    @Override
    public void leggTilHistorikk(
            long avvikId, long endretAvId, String felt, String gammelVerdi, String nyVerdi, String kommentar) {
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

    @Override
    public List<HistorikkInnslag> hentHistorikk(long avvikId) {
        return jdbc.sql("""
                SELECT h.historikk_id, h.avvik_id, h.endret_av_id,
                       b.navn AS endret_av_navn, b.rolle AS endret_av_rolle,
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
                        Rolle.formaterNavnMedStilling(rs.getString("endret_av_navn"), rs.getString("endret_av_rolle")),
                        rs.getString("felt"),
                        rs.getString("gammel_verdi"),
                        rs.getString("ny_verdi"),
                        rs.getString("kommentar"),
                        rs.getObject("endret_tid", OffsetDateTime.class)))
                .list();
    }

    @Override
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

        var orParts = new ArrayList<String>();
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

    @Override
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
                Rolle.formaterNavnMedStilling(rs.getString("innmelder_navn"), rs.getString("innmelder_rolle")),
                ansvarligId,
                Rolle.formaterNavnMedStilling(rs.getString("ansvarlig_navn"), rs.getString("ansvarlig_rolle")),
                rs.getString("tittel"),
                rs.getString("sted"),
                rs.getString("beskrivelse"),
                rs.getString("oppdragsbeskrivelse"),
                Alvorlighetsgrad.fraTekst(rs.getString("alvorlighetsgrad")),
                AvvikStatus.fraTekst(rs.getString("status")),
                rs.getBoolean("arkivert"),
                rs.getString("vedlegg_ref"),
                rs.getLong("antall_vedlegg"),
                rs.getBoolean("godkjent_av_kvalitet"),
                rs.getObject("opprettet_tid", OffsetDateTime.class),
                rs.getObject("oppdatert_tid", OffsetDateTime.class),
                rs.getObject("lukket_tid", OffsetDateTime.class)
        );
    }
}
