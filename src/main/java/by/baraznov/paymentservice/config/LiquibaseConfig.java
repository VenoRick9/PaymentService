package by.baraznov.paymentservice.config;

import liquibase.Contexts;
import liquibase.Liquibase;
import liquibase.database.Database;
import liquibase.database.DatabaseFactory;
import liquibase.exception.LiquibaseException;
import liquibase.resource.ClassLoaderResourceAccessor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;


@Configuration
@Profile("!test")
public class LiquibaseConfig {
    @Value("${connection.db.url}")
    private String connectionString;
    @Value("${change.log.file}")
    private String changeLog;

    @Bean
    public Liquibase liquibase() throws LiquibaseException {
        Database database = DatabaseFactory.getInstance()
                .openDatabase(connectionString, null, null, null, null);
        Liquibase liquibase = new Liquibase(
                changeLog,
                new ClassLoaderResourceAccessor(),
                database
        );
        liquibase.update(new Contexts());
        return liquibase;
    }
}