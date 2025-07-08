package net.bit41.apiserver.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.databind.json.JsonMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import io.swagger.v3.core.jackson.ModelResolver;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeIn;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import io.swagger.v3.oas.models.info.Info;
import net.bit41.blockintellisense.modelerrorv2.ErrorManager;
import net.bit41.modelcodegenerator.ModelCodeGenerator;
import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Scope;
import org.springframework.context.annotation.ScopedProxyMode;

@Configuration
@SecurityScheme(
        name = "securityCookie",
        type = SecuritySchemeType.APIKEY,
        in = SecuritySchemeIn.COOKIE,
        paramName = "JSESSIONID"
)
public class ApiServerConfig {

    @Bean
    @Scope(value = BeanDefinition.SCOPE_PROTOTYPE, proxyMode = ScopedProxyMode.TARGET_CLASS)
    public ModelCodeGenerator codeMaker() {
        return new ModelCodeGenerator();
    }

    @Bean
    @Scope(value = BeanDefinition.SCOPE_PROTOTYPE, proxyMode = ScopedProxyMode.TARGET_CLASS)
    public ErrorManager errorManager() {
        return new ErrorManager();
    }

    @Bean
    public ObjectMapper jsonMapper() {
        return JsonMapper.builder()
                .addModule(new JavaTimeModule())
                .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS)
                .propertyNamingStrategy(PropertyNamingStrategies.SNAKE_CASE)
                .build();
    }

    @Bean
    public ModelResolver modelResolver(ObjectMapper objectMapper) {
        return new ModelResolver(objectMapper);
    }

    @Bean
    public GroupedOpenApi openApiGroupV1Project() {
        return GroupedOpenApi.builder()
                .group("projects")
                .addOpenApiCustomizer(openApi -> openApi.info(new Info().title("프로젝트 관련 API")))
                .packagesToScan("net.bit41.apiserver.controller.v1")
                .pathsToMatch("/v1/projects/**")
                .build();
    }

    @Bean
    public GroupedOpenApi openApiGroupV1Train() {
        return GroupedOpenApi.builder()
                .group("train")
                .addOpenApiCustomizer(openApi -> openApi.info(new Info().title("학습 관련 API")))
                .packagesToScan("net.bit41.apiserver.controller.v1")
                .pathsToMatch("/v1/train/**")
                .build();
    }

    @Bean
    public GroupedOpenApi openApiGroupV1Users() {
        return GroupedOpenApi.builder()
                .group("users")
                .addOpenApiCustomizer(openApi -> openApi.info(new Info().title("사용자 관련 API")))
                .packagesToScan("net.bit41.apiserver.controller.v1")
                .pathsToMatch("/v1/users/**")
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
