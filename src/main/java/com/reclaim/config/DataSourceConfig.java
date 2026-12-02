package com.reclaim.config;

import org.springframework.boot.jdbc.DataSourceBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.DriverManager;

@Configuration
public class DataSourceConfig {

    @Bean
    @Primary
    public DataSource dataSource() {
        // 1. Check if Cloud Database URL was explicitly set in environment
        String envDbUrl = System.getenv("SPRING_DATASOURCE_URL");
        if (envDbUrl == null || envDbUrl.trim().isEmpty()) {
            envDbUrl = System.getenv("DATABASE_URL");
        }

        if (envDbUrl != null && !envDbUrl.trim().isEmpty()) {
            String user = System.getenv("SPRING_DATASOURCE_USERNAME");
            if (user == null) user = System.getenv("DATABASE_USER");
            String pass = System.getenv("SPRING_DATASOURCE_PASSWORD");
            if (pass == null) pass = System.getenv("DATABASE_PASSWORD");

            System.out.println("ReClaim: Using configured cloud database.");
            return DataSourceBuilder.create()
                    .url(envDbUrl)
                    .username(user != null ? user : "root")
                    .password(pass != null ? pass : "")
                    .driverClassName(envDbUrl.contains("postgresql") ? "org.postgresql.Driver" : "com.mysql.cj.jdbc.Driver")
                    .build();
        }

        // 2. Check if local MySQL 8.0 is running
        String localMysqlUrl = "jdbc:mysql://localhost:3306/reclaim_db?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true&createDatabaseIfNotExist=true";
        String localMysqlUser = System.getenv("SPRING_DATASOURCE_USERNAME");
        if (localMysqlUser == null) localMysqlUser = System.getenv("DATABASE_USERNAME");
        if (localMysqlUser == null) localMysqlUser = System.getenv("DATABASE_USER");
        if (localMysqlUser == null) localMysqlUser = "root";

        String localMysqlPassword = System.getenv("SPRING_DATASOURCE_PASSWORD");
        if (localMysqlPassword == null) localMysqlPassword = System.getenv("DATABASE_PASSWORD");
        if (localMysqlPassword == null) localMysqlPassword = "";

        try (Connection conn = DriverManager.getConnection(localMysqlUrl, localMysqlUser, localMysqlPassword)) {
            System.out.println("ReClaim: Connected to local MySQL 8.0 instance successfully.");
            return DataSourceBuilder.create()
                    .url(localMysqlUrl)
                    .username(localMysqlUser)
                    .password(localMysqlPassword)
                    .driverClassName("com.mysql.cj.jdbc.Driver")
                    .build();
        } catch (Exception e) {
            System.out.println("ReClaim: Local MySQL not available (" + e.getMessage() + ").");
            System.out.println("ReClaim: Automatically activating Embedded H2 Database (Zero-Config Cloud Mode)!");
        }

        // 3. Fallback: Embedded H2 Database (persists locally in ./data/reclaim_db with MySQL compatibility)
        String h2Url = "jdbc:h2:file:./data/reclaim_db;MODE=MySQL;DATABASE_TO_LOWER=TRUE;DEFAULT_NULL_ORDERING=HIGH;DB_CLOSE_DELAY=-1";
        return DataSourceBuilder.create()
                .url(h2Url)
                .username("sa")
                .password("")
                .driverClassName("org.h2.Driver")
                .build();
    }
}
