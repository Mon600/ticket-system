package db.migration;

import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.SingleConnectionDataSource;
import org.springframework.security.crypto.argon2.Argon2PasswordEncoder;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.UUID;

import static org.springframework.security.crypto.argon2.Argon2PasswordEncoder.defaultsForSpringSecurity_v5_8;

public class V3__Create_Admin_User extends BaseJavaMigration {

    @Override
    public void migrate(Context context) {
        String email = System.getenv("ADMIN_EMAIL");
        String rawPassword = System.getenv("ADMIN_PASSWORD");

        if (email == null || rawPassword == null || rawPassword.isBlank()) {
            return;
        }


        Argon2PasswordEncoder encoder = defaultsForSpringSecurity_v5_8();
        String hashedPassword = encoder.encode(rawPassword);

        JdbcTemplate jdbcTemplate = new JdbcTemplate(
                new SingleConnectionDataSource(context.getConnection(), true)
        );
        UUID id = UUID.randomUUID();
        Timestamp now = Timestamp.from(Instant.now());

        String sql = """
                INSERT INTO employee (id, first_name, last_name, email, hashed_password, role, created_at, updated_at, version)
                VALUES (?, 'admin', 'admin', ?, ?, 'ADMIN', ?, ?, 0)
                ON CONFLICT (email) DO NOTHING
                """;

        jdbcTemplate.update(sql, id, email, hashedPassword, now, now);
    }
}