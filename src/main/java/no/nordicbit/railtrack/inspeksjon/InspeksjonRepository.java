package no.nordicbit.railtrack.inspeksjon;

import no.nordicbit.railtrack.bruker.Rolle;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Repository
public class InspeksjonRepository {

    private static final String BASE_SELECT = """
            SELECT i.oppdrag_id,
                   i.komponent_id, c.kode AS komponent_kode, c.navn AS komponent_navn,
                   c.omrade_id, o.navn AS omrade_navn,
                   c.kategori_id, k.navn AS kategori_navn,
                   c.sted,
                   i.tildelt_til_id, t.navn AS tildelt_til_navn, t.rolle AS tildelt_til_rolle,
                   i.opprettet_av_id, op.navn AS opprettet_av_navn, op.rolle AS opprettet_av_rolle,
                   i.tittel, i.beskrivelse, i.status, i.planlagt_dato, i.opprettet_tid,
                   (SELECT COUNT(*) FROM avvik a WHERE a.inspeksjonsoppdrag_id = i.oppdrag_id AND a.arkivert = FALSE) AS antall_avvik
            FROM inspeksjonsoppdrag i
            INNER JOIN komponenter c ON c.komponent_id = i.komponent_id
            INNER JOIN omrader o ON o.omrade_id = c.omrade_id
            INNER JOIN kategorier k ON k.kategori_id = c.kategori_id
            INNER JOIN brukere t ON t.bruker_id = i.tildelt_til_id
            INNER JOIN brukere op ON op.bruker_id = i.opprettet_av_id
            """;

    private final JdbcClient jdbc;

    public InspeksjonRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    public List<Inspeksjonsoppdrag> finnOppdrag(Long kunForTildeltId, InspeksjonStatus status) {
        var sql = new StringBuilder(BASE_SELECT).append(" WHERE 1 = 1 ");
        Map<String, Object> params = new LinkedHashMap<>();

        if (kunForTildeltId != null) {
            sql.append(" AND i.tildelt_til_id = :tildeltId ");
            params.put("tildeltId", kunForTildeltId);
        }
        if (status != null) {
            sql.append(" AND i.status = :status ");
            params.put("status", status.dbVerdi());
        }

        sql.append("""
                 ORDER BY
                   CASE i.status
                     WHEN 'Pågår'    THEN 1
                     WHEN 'Planlagt' THEN 2
                     ELSE 3
                   END ASC,
                   i.planlagt_dato ASC,
                   i.oppdrag_id DESC
                """);

        JdbcClient.StatementSpec stmt = jdbc.sql(sql.toString());
        for (var entry : params.entrySet()) {
            stmt = stmt.param(entry.getKey(), entry.getValue());
        }
        return stmt.query(this::mapOppdrag).list();
    }

    public Optional<Inspeksjonsoppdrag> finnMedId(long oppdragId) {
        return jdbc.sql(BASE_SELECT + " WHERE i.oppdrag_id = :id")
                .param("id", oppdragId)
                .query(this::mapOppdrag)
                .optional();
    }

    public long opprett(
            long komponentId,
            long tildeltTilId,
            long opprettetAvId,
            String tittel,
            Oppdragsbeskrivelse beskrivelse,
            LocalDate planlagtDato) {
        return jdbc.sql("""
                INSERT INTO inspeksjonsoppdrag (komponent_id, tildelt_til_id, opprettet_av_id, tittel, beskrivelse, status, planlagt_dato)
                VALUES (:komponentId, :tildeltTilId, :opprettetAvId, :tittel, :beskrivelse, 'Planlagt', :planlagtDato)
                RETURNING oppdrag_id
                """)
                .param("komponentId", komponentId)
                .param("tildeltTilId", tildeltTilId)
                .param("opprettetAvId", opprettetAvId)
                .param("tittel", tittel)
                .param("beskrivelse", beskrivelse.tekst())
                .param("planlagtDato", planlagtDato)
                .query(Long.class)
                .single();
    }

    public void oppdaterStatus(long oppdragId, InspeksjonStatus status) {
        jdbc.sql("UPDATE inspeksjonsoppdrag SET status = :status WHERE oppdrag_id = :id")
                .param("status", status.dbVerdi())
                .param("id", oppdragId)
                .update();
    }

    private Inspeksjonsoppdrag mapOppdrag(ResultSet rs, int rowNum) throws SQLException {
        return new Inspeksjonsoppdrag(
                rs.getLong("oppdrag_id"),
                rs.getLong("komponent_id"),
                rs.getString("komponent_kode"),
                rs.getString("komponent_navn"),
                rs.getLong("omrade_id"),
                rs.getString("omrade_navn"),
                rs.getLong("kategori_id"),
                rs.getString("kategori_navn"),
                rs.getString("sted"),
                rs.getLong("tildelt_til_id"),
                Rolle.formaterNavnMedStilling(rs.getString("tildelt_til_navn"), rs.getString("tildelt_til_rolle")),
                rs.getLong("opprettet_av_id"),
                Rolle.formaterNavnMedStilling(rs.getString("opprettet_av_navn"), rs.getString("opprettet_av_rolle")),
                rs.getString("tittel"),
                rs.getString("beskrivelse"),
                InspeksjonStatus.fraTekst(rs.getString("status")),
                rs.getObject("planlagt_dato", LocalDate.class),
                rs.getObject("opprettet_tid", OffsetDateTime.class),
                rs.getLong("antall_avvik")
        );
    }
}
