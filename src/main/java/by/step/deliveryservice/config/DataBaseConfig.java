package by.step.deliveryservice.config;

import org.flywaydb.core.Flyway;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.data.repository.query.QueryLookupStrategy;

public class DataBaseConfig {

    @Configuration
    @EnableJpaRepositories(
            basePackages = "by.step.deliveryservice",
            queryLookupStrategy = QueryLookupStrategy.Key.USE_DECLARED_QUERY
    )
    @Profile("!test")
    public class DatabaseConfig {

        @Value("${spring.datasource.url}")
        private String url;
        @Value("${spring.datasource.username}")
        private String username;
        @Value("${spring.datasource.password}")
        private String password;

        @Bean
        public Flyway flyway() {
            Flyway flyway = Flyway.configure()
                    .baselineOnMigrate(true)
                    .dataSource(url, username, password)
                    .locations("classpath:db/migration/flyway")
                    .baselineOnMigrate(true)
                    .validateOnMigrate(false)
                    .load();

            flyway.migrate();
            return flyway;
        }
    }
}
