package com.edura.database;

import javax.naming.Context;
import javax.naming.InitialContext;
import javax.naming.NamingException;
import javax.sql.DataSource;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.jdbc.DataSourceBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;

@Configuration
@ComponentScan("ivfrt.frt.database")
public class SpringJdbcConfig {
  
	/*@Bean
    public DataSource getDataSource() {
    	
    	InitialContext ctx;
		try {
			ctx = new InitialContext();
			Context initCtx  = (Context) ctx.lookup("java:/comp/env");
			DataSource dataSource = (DataSource) initCtx.lookup("jdbc/eservicePool");
			return dataSource;
		} catch (NamingException e) {
			e.printStackTrace();
			return null;
		}

    }
    
*/
	
	 @Bean(name = "jdbcViis")
	 public JdbcTemplate jdbcViis(@Qualifier("viis") DataSource ds) {
	  return new JdbcTemplate(ds);
	 }
	
	 @Bean(name = "viis")
	 @ConfigurationProperties(prefix = "spring.datasource.viis")
	 public DataSource dataSource3() {
	  return DataSourceBuilder.create().build();
	 }


}
