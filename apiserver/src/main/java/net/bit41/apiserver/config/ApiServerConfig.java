package net.bit41.apiserver.config;

import com.fasterxml.jackson.core.json.JsonReadFeature;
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
import net.bit41.apiserver.config.props.AppProps;
import net.bit41.arkmanager.ArkManager;
import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.S3Configuration;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;

@Configuration
@SecurityScheme(
        name = "securityCookie",
        type = SecuritySchemeType.APIKEY,
        in = SecuritySchemeIn.COOKIE,
        paramName = "JSESSIONID"
)
public class ApiServerConfig {

    @Bean
    public ArkManager codeMaker() {
        return new ArkManager();
    }

    @Bean
    public ObjectMapper jsonMapper() {
        return JsonMapper.builder()
                .addModule(new JavaTimeModule())
                .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS)
                .enable(JsonReadFeature.ALLOW_NON_NUMERIC_NUMBERS)
                .enable(JsonReadFeature.ALLOW_UNESCAPED_CONTROL_CHARS)
                .propertyNamingStrategy(PropertyNamingStrategies.SNAKE_CASE)
                .build();
    }

    @Bean
    public ModelResolver modelResolver(ObjectMapper objectMapper) {
        return new ModelResolver(objectMapper);
    }

    @Bean
    public S3Client s3Client(AppProps appProps) {
        return S3Client.builder()
                .endpointOverride(appProps.getS3().getEndpoint())
                .forcePathStyle(appProps.getS3().isForcePathStyle())
                .region(appProps.getS3().getAwsRegion())
                .credentialsProvider(appProps.getS3().getAwsCredentials())
                .build();
    }

    @Bean
    public S3Presigner s3Presigner(AppProps appProps) {
        return S3Presigner.builder()
                .endpointOverride(appProps.getS3().getEndpoint())
                .serviceConfiguration(
                        S3Configuration.builder().pathStyleAccessEnabled(appProps.getS3().isForcePathStyle()).build()
                )
                .region(appProps.getS3().getAwsRegion())
                .credentialsProvider(appProps.getS3().getAwsCredentials())
                .build();
    }

    @Bean
    public GroupedOpenApi openApiGroupV1Dataset() {
        return GroupedOpenApi.builder()
                .group("datasets")
                .addOpenApiCustomizer(openApi -> openApi.info(new Info().title("프로젝트 관련 API")))
                .packagesToScan("net.bit41.apiserver.controller.v1")
                .pathsToMatch("/v1/datasets/**")
                .build();
    }

    @Bean
    public GroupedOpenApi openApiGroupV1Model() {
        return GroupedOpenApi.builder()
                .group("models")
                .addOpenApiCustomizer(openApi -> openApi.info(new Info().title("모델 관련 API")))
                .packagesToScan("net.bit41.apiserver.controller.v1")
                .pathsToMatch("/v1/models/**")
                .build();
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
