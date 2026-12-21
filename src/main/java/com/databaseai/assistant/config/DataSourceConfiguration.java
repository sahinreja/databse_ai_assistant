package com.databaseai.assistant.config;

import com.zaxxer.hikari.HikariDataSource;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;

import javax.sql.DataSource;

@Configuration
public class DataSourceConfiguration {

    @Bean(name = "dataSource")
    @Primary
    public HikariDataSource dataSource(
            @Value("${spring.datasource.url}")
            String url,
            @Value("${spring.datasource.username}")
            String username,
            @Value("${spring.datasource.password}")
            String password
    ){
        HikariDataSource dataSource = new HikariDataSource();
        dataSource.setJdbcUrl(url);
        dataSource.setUsername(username);
        dataSource.setPassword(password);

        dataSource.setDriverClassName("org.postgresql.Driver");

        dataSource.setPoolName("QueryDatabasePool");
        dataSource.setMaximumPoolSize(10);
        dataSource.setMinimumIdle(2);
        dataSource.setReadOnly(true);

        return dataSource;
    }

    @Bean(name = "vectorDataSource")
    public HikariDataSource vectorDatasource(
            @Value("${app.vector.datasource.url}")
            String url,
            @Value("${app.vector.datasource.username}")
            String username,
            @Value("${app.vector.datasource.password}")
            String password
    ){
        HikariDataSource dataSource = new HikariDataSource();
        dataSource.setJdbcUrl(url);
        dataSource.setUsername(username);
        dataSource.setPassword(password);

        dataSource.setDriverClassName("org.postgresql.Driver");
        dataSource.setMaximumPoolSize(5);
        dataSource.setMinimumIdle(1);
        dataSource.setReadOnly(false);

        return dataSource;
    }

    @Bean(name = "jdbcTemplate")
    @Primary
    public JdbcTemplate jdbcTemplate(
            @Qualifier("dataSource")
            DataSource dataSource
    ){
        return new JdbcTemplate(dataSource);
    }

    @Bean(name = "vectorJdbcTemplate")
    public JdbcTemplate vectorJdbcTemplate(
            @Qualifier("vectorDataSource")
            DataSource dataSource
    ){
        return new JdbcTemplate(dataSource);
    }

    @Bean(name = "transactionManager")
    @Primary
    public DataSourceTransactionManager transactionManager(
            @Qualifier("dataSource")
            DataSource dataSource
    ){
        DataSourceTransactionManager transactionManager =
                new DataSourceTransactionManager(dataSource);
        transactionManager.setEnforceReadOnly(true);
        return transactionManager;
    }
}
