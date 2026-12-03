package dk.daycurve.repository;

import dk.daycurve.model.Task;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public class TaskRepository {

    private static final RowMapper<Task> ROW_MAPPER = (rs, rowNum) -> new Task(
            rs.getInt("id"),
            rs.getInt("subproject_id"),
            rs.getInt("competency_id"),
            rs.getString("name"),
            rs.getBigDecimal("estimated_hours"),
            rs.getObject("start_date", LocalDate.class),
            rs.getObject("end_date", LocalDate.class));

    private static final String SELECT =
            "SELECT t.id, t.subproject_id, t.competency_id, t.name, t.estimated_hours, "
                    + "t.start_date, t.end_date FROM task t ";

    private final JdbcTemplate jdbcTemplate;

    public TaskRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<Task> findByProjectId(int projectId) {
        return jdbcTemplate.query(
                SELECT + "JOIN subproject s ON s.id = t.subproject_id "
                        + "WHERE s.project_id = ? ORDER BY t.start_date, t.id",
                ROW_MAPPER, projectId);
    }

    public List<Task> findBySubprojectId(int subprojectId) {
        return jdbcTemplate.query(
                SELECT + "WHERE t.subproject_id = ? ORDER BY t.start_date, t.id",
                ROW_MAPPER, subprojectId);
    }

    public Optional<Task> findById(int id) {
        return jdbcTemplate.query(SELECT + "WHERE t.id = ?", ROW_MAPPER, id)
                .stream()
                .findFirst();
    }

    public void insert(Task task) {
        jdbcTemplate.update(
                "INSERT INTO task (subproject_id, competency_id, name, estimated_hours, start_date, end_date) "
                        + "VALUES (?, ?, ?, ?, ?, ?)",
                task.getSubprojectId(), task.getCompetencyId(), task.getName(),
                task.getEstimatedHours(), task.getStartDate(), task.getEndDate());
    }

    public void update(Task task) {
        jdbcTemplate.update(
                "UPDATE task SET competency_id = ?, name = ?, estimated_hours = ?, start_date = ?, "
                        + "end_date = ? WHERE id = ?",
                task.getCompetencyId(), task.getName(), task.getEstimatedHours(),
                task.getStartDate(), task.getEndDate(), task.getId());
    }

    public void delete(int id) {
        jdbcTemplate.update("DELETE FROM task WHERE id = ?", id);
    }
}
