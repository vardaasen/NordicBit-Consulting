package no.nordicbit.railtrack.vedlegg;

import no.nordicbit.railtrack.bruker.Rolle;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public class PostgresVedleggLagring implements VedleggLagring {

    private final JdbcClient jdbc;

    public PostgresVedleggLagring(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public List<VedleggInfo> hentForAvvik(long avvikId) {
        return jdbc.sql("""
                SELECT v.vedlegg_id, v.avvik_id, v.opplastet_av_id,
                       b.navn AS opplastet_av_navn, b.rolle AS opplastet_av_rolle,
                       v.filnavn, v.innholdstype, v.storrelse_bytes, v.opprettet_tid
                FROM avvik_vedlegg v
                INNER JOIN brukere b ON b.bruker_id = v.opplastet_av_id
                WHERE v.avvik_id = :avvikId
                ORDER BY v.opprettet_tid ASC, v.vedlegg_id ASC
                """)
                .param("avvikId", avvikId)
                .query(this::mapInfo)
                .list();
    }

    @Override
    public Optional<VedleggInnhold> hentInnhold(long avvikId, long vedleggId) {
        return jdbc.sql("""
                SELECT v.vedlegg_id, v.avvik_id, v.opplastet_av_id,
                       b.navn AS opplastet_av_navn, b.rolle AS opplastet_av_rolle,
                       v.filnavn, v.innholdstype, v.storrelse_bytes, v.opprettet_tid, v.data
                FROM avvik_vedlegg v
                INNER JOIN brukere b ON b.bruker_id = v.opplastet_av_id
                WHERE v.avvik_id = :avvikId AND v.vedlegg_id = :vedleggId
                """)
                .param("avvikId", avvikId)
                .param("vedleggId", vedleggId)
                .query((rs, rowNum) -> new VedleggInnhold(mapInfo(rs, rowNum), rs.getBytes("data")))
                .optional();
    }

    @Override
    public long lagre(long avvikId, long opplastetAvId, VedleggFil fil) {
        return jdbc.sql("""
                INSERT INTO avvik_vedlegg (avvik_id, opplastet_av_id, filnavn, innholdstype, storrelse_bytes, data)
                VALUES (:avvikId, :opplastetAvId, :filnavn, :innholdstype, :storrelse, :data)
                RETURNING vedlegg_id
                """)
                .param("avvikId", avvikId)
                .param("opplastetAvId", opplastetAvId)
                .param("filnavn", fil.filnavn())
                .param("innholdstype", fil.innholdstype())
                .param("storrelse", fil.data().length)
                .param("data", fil.data())
                .query(Long.class)
                .single();
    }

    private VedleggInfo mapInfo(ResultSet rs, int rowNum) throws SQLException {
        return new VedleggInfo(
                rs.getLong("vedlegg_id"),
                rs.getLong("avvik_id"),
                rs.getLong("opplastet_av_id"),
                Rolle.formaterNavnMedStilling(rs.getString("opplastet_av_navn"), rs.getString("opplastet_av_rolle")),
                rs.getString("filnavn"),
                rs.getString("innholdstype"),
                rs.getInt("storrelse_bytes"),
                rs.getObject("opprettet_tid", OffsetDateTime.class)
        );
    }
}
