package dk.daycurve.repository;

import dk.daycurve.model.Project;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public class ProjectRepository {

    private static final RowMapper<Project> ROW_MAPPER = (rs, rowNum) -> new Project(
            rs.getInt("id"),
            rs.getString("name"),
            rs.getObject("start_date", LocalDate.class),
            rs.getObject("end_date", LocalDate.class));

    private final JdbcTemplate jdbcTemplate;

    public ProjectRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<Project> findAll() {
        return jdbcTemplate.query(
                "SELECT id, name, start_date, end_date FROM project ORDER BY start_date, name",
                ROW_MAPPER);
    }

    public Optional<Project> findById(int id) {
        return jdbcTemplate.query(
                        "SELECT id, name, start_date, end_date FROM project WHERE id = ?",
                        ROW_MAPPER, id)
                .stream()
                .findFirst();
    }

    public int insert(Project project) {
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(connection -> {
            PreparedStatement statement = connection.prepareStatement(
                    "INSERT INTO project (name, start_date, end_date) VALUES (?, ?, ?)",
                    Statement.RETURN_GENERATED_KEYS);
            statement.setString(1, project.getName());
            statement.setObject(2, project.getStartDate());
            statement.setObject(3, project.getEndDate());
            return statement;
        }, keyHolder);
        return keyHolder.getKey().intValue();
    }

    public void update(Project project) {
        jdbcTemplate.update(
                "UPDATE project SET name = ?, start_date = ?, end_date = ? WHERE id = ?",
                project.getName(), project.getStartDate(), project.getEndDate(), project.getId());
    }

    public void delete(int id) {
        jdbcTemplate.update("DELETE FROM project WHERE id = ?", id);
    }
}
