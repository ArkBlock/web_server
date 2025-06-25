package net.bit41.apiserver.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import net.bit41.modelcodegenerator.ModelCodeGenerator;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Scope;

@Configuration
public class ApiServerConfig {

    @Bean
    @Scope("prototype")
    public ModelCodeGenerator codeMaker() {
        return new ModelCodeGenerator();
    }

    @Bean
    public ObjectMapper jsonMapper() {
        return new ObjectMapper()
                .setPropertyNamingStrategy(PropertyNamingStrategies.SNAKE_CASE);
    }
}
