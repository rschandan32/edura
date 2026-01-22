package com.edura;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@SpringBootApplication
@EnableScheduling
public class EduraConsultingMainApp {

    @Value("${cors.allowedOriginPattern}")
    private String allowedOriginPattern;
	
	public static void main(String[] args) {
		SpringApplication.run(EduraConsultingMainApp.class, args);
	}
	
	@Bean
	public WebMvcConfigurer corsConfigurer() {
		return new WebMvcConfigurer() {
			// @Override
			/* public void addCorsMappings(CorsRegistry registry) {
			     registry.addMapping("/**")
			             .allowedOrigins("*")
			             //.allowedOrigins("http://localhost:8080")
			             .allowedMethods("GET", "POST", "PUT", "DELETE")
			             .allowedHeaders("*");
			 }*/
			 
			    @Override
			    	public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**")
                 .allowedOriginPatterns("*")
        		//.allowedOriginPatterns(allowedOriginPattern)
                .allowedMethods("GET", "POST", "PUT", "DELETE")
                .allowedHeaders("*")
                .allowCredentials(true);
    }

		};
	} 

}
     