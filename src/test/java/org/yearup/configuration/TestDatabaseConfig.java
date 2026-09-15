package org.yearup.configuration;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.datasource.SingleConnectionDataSource;
import org.springframework.jdbc.datasource.init.ScriptUtils;
import javax.sql.DataSource;
import java.sql.SQLException;

@Configuration
public class TestDatabaseConfig {
    @Bean
    public DataSource dataSource() throws SQLException {
        SingleConnectionDataSource source = new SingleConnectionDataSource();
        source.setUrl("jdbc:h2:mem:easyshop_test;MODE=MySQL;DB_CLOSE_DELAY=-1");
        source.setUsername("sa");
        source.setPassword("");
        source.setSuppressClose(true);
        ScriptUtils.executeSqlScript(source.getConnection(), new ClassPathResource("test-data.sql"));
        source.setAutoCommit(false);
        return source;
    }
}
