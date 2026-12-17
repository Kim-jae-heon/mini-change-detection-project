package com.innopam.appmain;

import java.util.stream.Stream;

import javax.sql.DataSource;

import org.apache.ibatis.session.SqlSessionFactory;
import org.mybatis.spring.SqlSessionFactoryBean;
import org.mybatis.spring.SqlSessionTemplate;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.jdbc.DataSourceBuilder;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.Resource;
import org.springframework.transaction.annotation.EnableTransactionManagement;

@Configuration
@MapperScan(
    sqlSessionFactoryRef = "postgresSqlSessionFactory",
    value = {
        "com.innopam.kcd.cdi.mapper.postgres"
    }
)
@EnableTransactionManagement
public class DataSourcePostgresConfig {

    @Bean(name = "dataSourcePostgres")
    @ConfigurationProperties(prefix = "spring.datasource.postgres17")
    public DataSource dataSourcePostgres() {
        return DataSourceBuilder.create().build();
    }

    @Bean(name = "postgresSqlSessionFactory")
    public SqlSessionFactory postgresSqlSessionFactory(@Qualifier("dataSourcePostgres") DataSource dataSource, ApplicationContext applicationContext) throws Exception {
        Resource[] allMapperLocations = Stream.of(
                applicationContext.getResources("classpath:mybatis/kcd/cdi/postgres/**/*.xml")
        ).flatMap(Stream::of).toArray(Resource[]::new);
        SqlSessionFactoryBean sqlSessionFactoryBean = new SqlSessionFactoryBean();
        sqlSessionFactoryBean.setDataSource(dataSource);
        sqlSessionFactoryBean.setMapperLocations(allMapperLocations);
        return sqlSessionFactoryBean.getObject();
    }

    @Bean(name = "postgresSqlSessionTemplate")
    public SqlSessionTemplate postgresSqlSessionTemplate(@Qualifier("postgresSqlSessionFactory") SqlSessionFactory sqlSessionFactory) throws Exception {
        return new SqlSessionTemplate(sqlSessionFactory);
    }

    @org.springframework.context.annotation.Primary
    @Bean(name = "postgresTransactionManager")
    public org.springframework.transaction.PlatformTransactionManager postgresTransactionManager(@Qualifier("dataSourcePostgres") DataSource dataSource) {
        if (dataSource == null) {
            throw new IllegalArgumentException("DataSource must not be null");
        }
        return new org.springframework.jdbc.datasource.DataSourceTransactionManager(dataSource);
    }

}
