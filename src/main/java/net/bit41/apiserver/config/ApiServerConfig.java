package net.bit41.apiserver.config;

import net.bit41.modelcodegenerator.ModelCodeGenerator;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ApiServerConfig {
    @Bean
    public ModelCodeGenerator codeMaker() {
        return new ModelCodeGenerator();
    }
}
