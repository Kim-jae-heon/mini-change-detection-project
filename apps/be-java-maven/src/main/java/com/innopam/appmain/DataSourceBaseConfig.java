package com.innopam.appmain;

import java.util.stream.Stream;

import javax.sql.DataSource;

import org.apache.ibatis.session.SqlSessionFactory;
import org.mybatis.spring.SqlSessionFactoryBean;
import org.mybatis.spring.SqlSessionTemplate;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.jdbc.DataSourceBuilder;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.core.io.Resource;
import org.springframework.context.annotation.Configuration;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.transaction.annotation.EnableTransactionManagement;

// @Configuration
// @MapperScan(
//     sqlSessionFactoryRef = "baseSqlSessionFactory",
//     value = {
//         "com.innopam.base.mapper",
//     }
// )
// @EnableTransactionManagement
public class DataSourceBaseConfig {

    @Bean(name = "dataSourceBase")
    @ConfigurationProperties(prefix = "spring.datasource.base")
    public DataSource dataSourceBase() {
        return DataSourceBuilder.create().build();
    }

    @Bean(name = "baseSqlSessionFactory")
    public SqlSessionFactory baseSqlSessionFactory(@Qualifier("dataSourceBase") DataSource dataSource, ApplicationContext applicationContext) throws Exception {
        Resource[] allMapperLocations = Stream.of(
                applicationContext.getResources("classpath:mybatis/base/**/*.xml")
        ).flatMap(Stream::of).toArray(Resource[]::new);
        SqlSessionFactoryBean sqlSessionFactoryBean = new SqlSessionFactoryBean();
        sqlSessionFactoryBean.setDataSource(dataSource);
        sqlSessionFactoryBean.setMapperLocations(allMapperLocations);
        return sqlSessionFactoryBean.getObject();
    }

    @Bean(name = "baseSqlSessionTemplate")
    public SqlSessionTemplate baseSqlSessionTemplate(@Qualifier("baseSqlSessionFactory") SqlSessionFactory sqlSessionFactory) throws Exception {
        return new SqlSessionTemplate(sqlSessionFactory);
    }

}
