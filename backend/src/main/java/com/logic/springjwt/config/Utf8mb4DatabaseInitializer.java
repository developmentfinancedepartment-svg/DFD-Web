package com.logic.springjwt.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.List;
import java.util.Locale;

/**
 * Ensures MySQL / MariaDB trilingual tables use utf8mb4_unicode_ci so Sinhala (සිංහල)
 * and Tamil (தமிழ்) Unicode characters persist cleanly without turning into '???'.
 * Safe no-op on non-MySQL/MariaDB databases (e.g. H2 in unit tests).
 */
@Component
public class Utf8mb4DatabaseInitializer implements ApplicationRunner {

    private static final Logger logger = LoggerFactory.getLogger(Utf8mb4DatabaseInitializer.class);

    private static final List<String> TRILINGUAL_TABLES = List.of(
            "schemes",
            "news_items",
            "publications",
            "gallery_items",
            "team_members",
            "site_settings",
            "home_stats",
            "field_visits"
    );

    private final DataSource dataSource;

    public Utf8mb4DatabaseInitializer(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (dataSource == null) {
            return;
        }
        try (Connection conn = dataSource.getConnection()) {
            DatabaseMetaData meta = conn.getMetaData();
            String productName = meta.getDatabaseProductName();
            if (productName == null) {
                return;
            }
            String lowerProduct = productName.toLowerCase(Locale.ROOT);
            if (!lowerProduct.contains("mysql") && !lowerProduct.contains("mariadb")) {
                return;
            }

            String schema = conn.getCatalog();
            if (schema == null || schema.trim().isEmpty()) {
                return;
            }

            // Ensure database default charset is utf8mb4
            try (Statement stmt = conn.createStatement()) {
                stmt.execute("ALTER DATABASE `" + schema + "` CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci");
            } catch (Exception e) {
                logger.debug("Skipped ALTER DATABASE utf8mb4 for schema '{}': {}", schema, e.getMessage());
            }

            // Convert any trilingual table not yet using utf8mb4 collation
            String checkSql = "SELECT TABLE_COLLATION FROM INFORMATION_SCHEMA.TABLES WHERE TABLE_SCHEMA = ? AND TABLE_NAME = ?";
            for (String table : TRILINGUAL_TABLES) {
                try (PreparedStatement ps = conn.prepareStatement(checkSql)) {
                    ps.setString(1, schema);
                    ps.setString(2, table);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            String collation = rs.getString("TABLE_COLLATION");
                            if (collation == null || !collation.toLowerCase(Locale.ROOT).startsWith("utf8mb4")) {
                                logger.info("Converting table '{}' from '{}' to utf8mb4_unicode_ci for Sinhala/Tamil Unicode support", table, collation);
                                try (Statement alterStmt = conn.createStatement()) {
                                    alterStmt.execute("ALTER TABLE `" + table + "` CONVERT TO CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci");
                                }
                            }
                        }
                    }
                } catch (Exception e) {
                    logger.warn("Could not verify/convert table '{}' to utf8mb4: {}", table, e.getMessage());
                }
            }
        } catch (Exception e) {
            logger.warn("UTF-8MB4 schema verification skipped: {}", e.getMessage());
        }
    }
}
