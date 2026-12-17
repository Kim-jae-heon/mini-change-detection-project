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
    sqlSessionFactoryRef = "kamcoCdsSqlSessionFactory",
    value = {
        "com.innopam.kcd.cdi.mapper.kamcocds"
    }
)
@EnableTransactionManagement
public class DataSourceKamcoCdsConfig {

    @Bean(name = "dataSourceKamcoCds")
    @ConfigurationProperties(prefix = "spring.datasource.kamco-cds")
    public DataSource dataSourceKamcoCds() {
        return DataSourceBuilder.create().build();
    }

    @Bean(name = "kamcoCdsSqlSessionFactory")
    public SqlSessionFactory kamcoCdsSqlSessionFactory(@Qualifier("dataSourceKamcoCds") DataSource dataSource, ApplicationContext applicationContext) throws Exception {
        Resource[] allMapperLocations = Stream.of(
                applicationContext.getResources("classpath:mybatis/kcd/cdi/kamcocds/**/*.xml")
        ).flatMap(Stream::of).toArray(Resource[]::new);
        SqlSessionFactoryBean sqlSessionFactoryBean = new SqlSessionFactoryBean();
        sqlSessionFactoryBean.setDataSource(dataSource);
        sqlSessionFactoryBean.setMapperLocations(allMapperLocations);
        return sqlSessionFactoryBean.getObject();
    }

    @Bean(name = "kamcoCdsSqlSessionTemplate")
    public SqlSessionTemplate kamcoCdsSqlSessionTemplate(@Qualifier("kamcoCdsSqlSessionFactory") SqlSessionFactory sqlSessionFactory) throws Exception {
        return new SqlSessionTemplate(sqlSessionFactory);
    }

    @Bean(name = "kamcoCdsTransactionManager")
    public org.springframework.transaction.PlatformTransactionManager kamcoCdsTransactionManager(@Qualifier("dataSourceKamcoCds") DataSource dataSource) {
        if (dataSource == null) {
            throw new IllegalArgumentException("DataSource must not be null");
        }
        return new org.springframework.jdbc.datasource.DataSourceTransactionManager(dataSource);
    }

}
