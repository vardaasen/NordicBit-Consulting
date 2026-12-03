package no.nordicbit.railtrack.komponent;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

@Repository
public class KomponentRepository {

    private static final String KOMPONENT_SELECT = """
            SELECT c.komponent_id, c.kode, c.navn,
                   c.omrade_id, o.navn AS omrade_navn,
                   c.kategori_id, k.navn AS kategori_navn,
                   c.sted, c.breddegrad, c.lengdegrad, c.km_posisjon, c.beskrivelse
            FROM komponenter c
            INNER JOIN omrader o ON o.omrade_id = c.omrade_id
            INNER JOIN kategorier k ON k.kategori_id = c.kategori_id
            """;

    private final JdbcClient jdbc;

    public KomponentRepository(JdbcClient jdbc) {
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

    public List<Komponent> hentKomponenter() {
        return jdbc.sql(KOMPONENT_SELECT + " WHERE c.aktiv = TRUE ORDER BY c.omrade_id ASC, c.kode ASC")
                .query(this::mapKomponent)
                .list();
    }

    public Optional<Komponent> finnKomponent(long komponentId) {
        return jdbc.sql(KOMPONENT_SELECT + " WHERE c.komponent_id = :id AND c.aktiv = TRUE")
                .param("id", komponentId)
                .query(this::mapKomponent)
                .optional();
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

    private Komponent mapKomponent(ResultSet rs, int rowNum) throws SQLException {
        return new Komponent(
                rs.getLong("komponent_id"),
                KomponentKode.fra(rs.getString("kode")).verdi(),
                rs.getString("navn"),
                rs.getLong("omrade_id"),
                rs.getString("omrade_navn"),
                rs.getLong("kategori_id"),
                rs.getString("kategori_navn"),
                rs.getString("sted"),
                rs.getDouble("breddegrad"),
                rs.getDouble("lengdegrad"),
                rs.getDouble("km_posisjon"),
                rs.getString("beskrivelse")
        );
    }
}
