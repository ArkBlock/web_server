package net.bit41.apiserver.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import io.swagger.v3.oas.models.info.Info;
import net.bit41.blockintellisense.modelerrorv2.ErrorManager;
import net.bit41.modelcodegenerator.ModelCodeGenerator;
import org.springdoc.core.models.GroupedOpenApi;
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
    @Scope("prototype")
    public ErrorManager errorManager() {
        return new ErrorManager();
    }

    @Bean
    public ObjectMapper jsonMapper() {
        return new ObjectMapper()
                .setPropertyNamingStrategy(PropertyNamingStrategies.SNAKE_CASE);
    }

    @Bean
    public GroupedOpenApi openApiGroupV1Train() {
        return GroupedOpenApi.builder()
                .group("train")
                .addOpenApiCustomizer(openApi -> openApi.info(new Info().title("학습 관련 API")))
                .packagesToScan("net.bit41.apiserver.controller.v1.train")
                .pathsToMatch("/v1/train/**")
                .build();
    }

    @Bean
    public GroupedOpenApi openApiGroupTest() {
        return GroupedOpenApi.builder()
                .group("test")
                .addOpenApiCustomizer(openApi -> openApi.info(new Info().title("테스트 API")))
                .packagesToScan("net.bit41.apiserver.controller.test")
                .pathsToMatch("/test/**")
                .build();
    }
}
