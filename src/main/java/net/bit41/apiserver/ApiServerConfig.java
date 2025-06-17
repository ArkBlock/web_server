package net.bit41.apiserver;

import net.bit41.codemaker.CodeManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ApiServerConfig {
    @Bean
    public CodeManager codeMaker() {
        return new CodeManager();
    }
}
