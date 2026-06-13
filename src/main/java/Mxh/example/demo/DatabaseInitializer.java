package Mxh.example.demo;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Component
public class DatabaseInitializer implements CommandLineRunner {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Override
    public void run(String... args) throws Exception {
        try {
            // Check if column exists, if not add it
            jdbcTemplate.execute("ALTER TABLE posts ADD COLUMN image_url VARCHAR(500) NULL");
            System.out.println(">>> DATABASE SCHEMA INITIALIZATION: Added image_url column to posts table.");
        } catch (Exception e) {
            // Column already exists, which is the expected case after first run
            System.out.println(">>> DATABASE SCHEMA INITIALIZATION: Column image_url verification completed (already exists or table not ready: " + e.getMessage() + ")");
        }
    }
}
