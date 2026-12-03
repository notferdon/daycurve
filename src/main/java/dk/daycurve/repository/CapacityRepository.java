package dk.daycurve.repository;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowCallbackHandler;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;

@Repository
public class CapacityRepository {

    private final JdbcTemplate jdbcTemplate;

    public CapacityRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public Map<Integer, BigDecimal> findByProjectId(int projectId) {
        Map<Integer, BigDecimal> capacities = new LinkedHashMap<>();
        RowCallbackHandler addRow = rs ->
                capacities.put(rs.getInt("competency_id"), rs.getBigDecimal("hours_per_day"));
        jdbcTemplate.query(
                "SELECT competency_id, hours_per_day FROM project_capacity "
                        + "WHERE project_id = ? ORDER BY competency_id",
                addRow, projectId);
        return capacities;
    }

    public void insert(int projectId, int competencyId, BigDecimal hoursPerDay) {
        jdbcTemplate.update(
                "INSERT INTO project_capacity (project_id, competency_id, hours_per_day) VALUES (?, ?, ?)",
                projectId, competencyId, hoursPerDay);
    }

    public void deleteByProjectId(int projectId) {
        jdbcTemplate.update("DELETE FROM project_capacity WHERE project_id = ?", projectId);
    }
}
