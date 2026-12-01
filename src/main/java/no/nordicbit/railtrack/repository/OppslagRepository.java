package no.nordicbit.railtrack.repository;

import no.nordicbit.railtrack.domain.RailTrackModels.Kategori;
import no.nordicbit.railtrack.domain.RailTrackModels.Omrade;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class OppslagRepository {

    private final JdbcClient jdbc;

    public OppslagRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    public List<Omrade> hentOmrader() {
        return jdbc.sql("SELECT omrade_id, navn, beskrivelse FROM omrader ORDER BY omrade_id ASC")
                .query((rs, rowNum) -> new Omrade(
                        rs.getLong("omrade_id"),
                        rs.getString("navn"),
                        rs.getString("beskrivelse")))
                .list();
    }

    public List<Kategori> hentKategorier() {
        return jdbc.sql("SELECT kategori_id, navn FROM kategorier ORDER BY kategori_id ASC")
                .query((rs, rowNum) -> new Kategori(
                        rs.getLong("kategori_id"),
                        rs.getString("navn")))
                .list();
    }

    public boolean finnesOmrade(long omradeId) {
        Integer count = jdbc.sql("SELECT COUNT(*) FROM omrader WHERE omrade_id = :id")
                .param("id", omradeId)
                .query(Integer.class)
                .single();
        return count != null && count > 0;
    }

    public boolean finnesKategori(long kategoriId) {
        Integer count = jdbc.sql("SELECT COUNT(*) FROM kategorier WHERE kategori_id = :id")
                .param("id", kategoriId)
                .query(Integer.class)
                .single();
        return count != null && count > 0;
    }
}
