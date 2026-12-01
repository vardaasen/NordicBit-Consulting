package no.nordicbit.railtrack.repository;

import no.nordicbit.railtrack.domain.RailTrackModels.BrukerInfo;
import no.nordicbit.railtrack.domain.RailTrackModels.BrukerMedHash;
import no.nordicbit.railtrack.domain.Rolle;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class BrukerRepository {

    private final JdbcClient jdbc;

    public BrukerRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    public Optional<BrukerMedHash> finnMedEpost(String epost) {
        return jdbc.sql("""
                SELECT bruker_id, navn, epost, passord_hash, rolle, aktiv
                FROM brukere
                WHERE lower(epost) = lower(:epost)
                """)
                .param("epost", epost)
                .query((rs, rowNum) -> new BrukerMedHash(
                        rs.getLong("bruker_id"),
                        rs.getString("navn"),
                        rs.getString("epost"),
                        rs.getString("passord_hash"),
                        Rolle.valueOf(rs.getString("rolle")),
                        rs.getBoolean("aktiv")
                ))
                .optional();
    }

    public Optional<BrukerInfo> finnMedId(long brukerId) {
        return jdbc.sql("""
                SELECT bruker_id, navn, epost, rolle
                FROM brukere
                WHERE bruker_id = :id AND aktiv = TRUE
                """)
                .param("id", brukerId)
                .query((rs, rowNum) -> new BrukerInfo(
                        rs.getLong("bruker_id"),
                        rs.getString("navn"),
                        rs.getString("epost"),
                        Rolle.valueOf(rs.getString("rolle"))
                ))
                .optional();
    }

    public List<BrukerInfo> hentAlleAktive() {
        return jdbc.sql("""
                SELECT bruker_id, navn, epost, rolle
                FROM brukere
                WHERE aktiv = TRUE
                ORDER BY navn ASC
                """)
                .query((rs, rowNum) -> new BrukerInfo(
                        rs.getLong("bruker_id"),
                        rs.getString("navn"),
                        rs.getString("epost"),
                        Rolle.valueOf(rs.getString("rolle"))
                ))
                .list();
    }
}
