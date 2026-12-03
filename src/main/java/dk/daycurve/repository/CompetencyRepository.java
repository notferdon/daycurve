package dk.daycurve.repository;

import dk.daycurve.model.Competency;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class CompetencyRepository {

    private final JdbcTemplate jdbcTemplate;

    public CompetencyRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<Competency> findAll() {
        return jdbcTemplate.query("SELECT id, name FROM competency ORDER BY id",
                (rs, rowNum) -> new Competency(rs.getInt("id"), rs.getString("name")));
    }
}
