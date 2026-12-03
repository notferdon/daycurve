package dk.daycurve.repository;

import dk.daycurve.model.Subproject;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public class SubprojectRepository {

    private static final RowMapper<Subproject> ROW_MAPPER = (rs, rowNum) -> new Subproject(
            rs.getInt("id"),
            rs.getInt("project_id"),
            rs.getString("name"),
            rs.getObject("start_date", LocalDate.class),
            rs.getObject("end_date", LocalDate.class));

    private final JdbcTemplate jdbcTemplate;

    public SubprojectRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<Subproject> findByProjectId(int projectId) {
        return jdbcTemplate.query(
                "SELECT id, project_id, name, start_date, end_date FROM subproject "
                        + "WHERE project_id = ? ORDER BY start_date, name",
                ROW_MAPPER, projectId);
    }

    public Optional<Subproject> findById(int id) {
        return jdbcTemplate.query(
                        "SELECT id, project_id, name, start_date, end_date FROM subproject WHERE id = ?",
                        ROW_MAPPER, id)
                .stream()
                .findFirst();
    }

    public void insert(Subproject subproject) {
        jdbcTemplate.update(
                "INSERT INTO subproject (project_id, name, start_date, end_date) VALUES (?, ?, ?, ?)",
                subproject.getProjectId(), subproject.getName(),
                subproject.getStartDate(), subproject.getEndDate());
    }

    public void update(Subproject subproject) {
        jdbcTemplate.update(
                "UPDATE subproject SET name = ?, start_date = ?, end_date = ? WHERE id = ?",
                subproject.getName(), subproject.getStartDate(), subproject.getEndDate(),
                subproject.getId());
    }

    public void delete(int id) {
        jdbcTemplate.update("DELETE FROM subproject WHERE id = ?", id);
    }
}
