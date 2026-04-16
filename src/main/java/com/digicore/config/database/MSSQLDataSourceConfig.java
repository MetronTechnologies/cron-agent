package com.digicore.config.database;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.jdbc.DataSourceBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import javax.sql.DataSource;

@Configuration
public class MSSQLDataSourceConfig {

    @Value("${datasource.mssql.url}")
    private String url;

    @Value("${datasource.mssql.username}")
    private String username;

    @Value("${datasource.mssql.password}")
    private String password;

    @Value("${datasource.mssql.driver-class-name}")
    private String driverClassName;

    @Bean(name = "mssqlDataSource")
    public DataSource mssqlDataSource() {
        return DataSourceBuilder.create()
                .driverClassName(driverClassName)
                .url(url)
                .username(username)
                .password(password)
                .build();
    }
}
