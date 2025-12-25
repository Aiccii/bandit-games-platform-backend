package be.kdg.int5.banditbackend.common.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.util.StreamUtils;

import java.nio.charset.StandardCharsets;

@Component
@Profile("dev")
@Slf4j
public class DataSeeder implements ApplicationRunner {

    private final JdbcTemplate jdbcTemplate;

    public DataSeeder(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public void run(ApplicationArguments args) throws Exception {
        log.info("Starting data seeding...");

        try {
            // Check if data already exists (to avoid duplicate inserts on restart without schema recreation)
            Integer gameCount = jdbcTemplate.queryForObject(
                    "SELECT COUNT(*) FROM bandit_game.games", Integer.class);

            if (gameCount != null && gameCount > 0) {
                log.info("Data already seeded, skipping...");
                return;
            }

            // Load and execute seed SQL
            ClassPathResource resource = new ClassPathResource("seed-data.sql");
            String sql = StreamUtils.copyToString(resource.getInputStream(), StandardCharsets.UTF_8);
            log.info("Loaded seed SQL file, length: {} chars", sql.length());

            // Execute each statement separately
            String[] statements = sql.split(";");
            int executed = 0;
            for (String statement : statements) {
                String trimmed = statement.trim();
                // Skip empty statements and comment-only blocks
                if (!trimmed.isEmpty() && trimmed.contains("INSERT")) {
                    jdbcTemplate.execute(trimmed);
                    executed++;
                }
            }

            log.info("Data seeding completed successfully! Executed {} statements", executed);
        } catch (Exception e) {
            log.error("Error during data seeding: {}", e.getMessage());
            throw e;
        }
    }
}
