package net.bit41.apiserver.config;

import lombok.RequiredArgsConstructor;
import net.bit41.apiserver.config.props.AppProps;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
@RequiredArgsConstructor
public class WebConfig implements WebMvcConfigurer {

    private final AppProps appProps;

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**")
                .allowedOrigins(appProps.getCors().getOrigins())
                .allowCredentials(true)
                .allowedMethods(appProps.getCors().getMethods())
                .allowedHeaders("Content-Type")
                .exposedHeaders("Set-Cookie")
                .maxAge(appProps.getCors().getMaxAge());
    }
}
