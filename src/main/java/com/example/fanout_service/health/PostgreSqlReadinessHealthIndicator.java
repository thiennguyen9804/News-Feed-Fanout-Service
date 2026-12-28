package com.example.fanout_service.health;

import lombok.RequiredArgsConstructor;
import org.springframework.boot.health.contributor.Health;
import org.springframework.boot.health.contributor.HealthIndicator;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.sql.Connection;

@Component("fanoutPostgreSql")
@RequiredArgsConstructor
public class PostgreSqlReadinessHealthIndicator implements HealthIndicator {
    private final DataSource dataSource;


    @Override
    public Health health() {
        try (Connection connection = dataSource.getConnection()) {
            return connection.isValid(2)
                    ? Health.up().withDetail("database", "connected").build()
                    : Health.down().withDetail("database", "connection invalid").build();
        } catch (Exception exception) {
            return Health.down(exception).withDetail("database", "unavailable").build();
        }
    }
}
