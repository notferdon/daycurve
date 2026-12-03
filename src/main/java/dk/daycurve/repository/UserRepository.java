package dk.daycurve.repository;

import dk.daycurve.model.Role;
import dk.daycurve.model.User;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public class UserRepository {

    private final JdbcTemplate jdbcTemplate;

    public UserRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public Optional<User> findByUsername(String username) {
        return jdbcTemplate.query(
                        "SELECT id, username, password_hash, role FROM app_user WHERE username = ?",
                        (rs, rowNum) -> new User(
                                rs.getInt("id"),
                                rs.getString("username"),
                                rs.getString("password_hash"),
                                Role.valueOf(rs.getString("role"))),
                        username)
                .stream()
                .findFirst();
    }
}
