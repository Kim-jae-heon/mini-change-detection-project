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
    sqlSessionFactoryRef = "oracleLrmSqlSessionFactory",
    value = {
        "com.innopam.kcd.cdi.mapper.oracle_lrm"
    }
)
@EnableTransactionManagement
public class DataSourceOracleLrmConfig {

    @Bean(name = "dataSourceOracleLrm")
    @ConfigurationProperties(prefix = "spring.datasource.oracle19c-lrm")
    public DataSource dataSourceOracleLrm() {
        return DataSourceBuilder.create().build();
    }

    @Bean(name = "oracleLrmSqlSessionFactory")
    public SqlSessionFactory oracleLrmSqlSessionFactory(@Qualifier("dataSourceOracleLrm") DataSource dataSource, ApplicationContext applicationContext) throws Exception {
        Resource[] allMapperLocations = Stream.of(
                applicationContext.getResources("classpath:mybatis/kcd/cdi/oracle_lrm/**/*.xml")
        ).flatMap(Stream::of).toArray(Resource[]::new);
        SqlSessionFactoryBean sqlSessionFactoryBean = new SqlSessionFactoryBean();
        sqlSessionFactoryBean.setDataSource(dataSource);
        sqlSessionFactoryBean.setMapperLocations(allMapperLocations);
        return sqlSessionFactoryBean.getObject();
    }

    @Bean(name = "oracleLrmSqlSessionTemplate")
    public SqlSessionTemplate oracleLrmSqlSessionTemplate(@Qualifier("oracleLrmSqlSessionFactory") SqlSessionFactory sqlSessionFactory) throws Exception {
        return new SqlSessionTemplate(sqlSessionFactory);
    }

}
