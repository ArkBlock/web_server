package net.bit41.apiserver.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.DispatcherType;
import lombok.RequiredArgsConstructor;
import net.bit41.apiserver.config.props.AppProps;
import net.bit41.apiserver.security.exception.ApiAccessDeniedHandler;
import net.bit41.apiserver.security.exception.ApiAuthenticationEntryPoint;
import net.bit41.apiserver.security.filter.ApiAuthenticationFailureHandler;
import net.bit41.apiserver.security.filter.ApiAuthenticationProcessingFilter;
import net.bit41.apiserver.security.filter.ApiAuthenticationSuccessHandler;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.context.DelegatingSecurityContextRepository;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.context.RequestAttributeSecurityContextRepository;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Arrays;
import java.util.List;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final AppProps appProps;
    private final ObjectMapper objectMapper;

    private final AuthenticationConfiguration authenticationConfiguration;
    private final ApiAuthenticationSuccessHandler apiAuthenticationSuccessHandler;
    private final ApiAuthenticationFailureHandler apiAuthenticationFailureHandler;

    private final ApiAuthenticationEntryPoint apiAuthenticationEntryPoint;
    private final ApiAccessDeniedHandler apiAccessDeniedHandler;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http.authorizeHttpRequests((req) -> req
                // API Docs
                .requestMatchers("/docs", "/swagger-ui/**", "/v3/api-docs/**").permitAll()
                // Test
                .requestMatchers("/test/**").permitAll()
                // Sessions Login
                .requestMatchers(HttpMethod.POST, "/v1/sessions").permitAll()
                // Sessions Logout
                .requestMatchers(HttpMethod.POST, "/v1/sessions/logout").permitAll()
                // Users Me
                .requestMatchers(HttpMethod.GET, "/v1/users/me").authenticated()
                // Users Search
                .requestMatchers(HttpMethod.GET, "/v1/users/*").permitAll()
                // Users Register
                .requestMatchers(HttpMethod.POST, "/v1/users").permitAll()
                // Train API
                .requestMatchers("/v1/train/**").permitAll()
                // WebSocket
                .requestMatchers("/v1/ws/train").permitAll()
                .requestMatchers("/v1/ws/optimize").permitAll()
                // Models API
                .requestMatchers("/v1/models/**").permitAll()
                // Error
                .dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()
                // Others
                .anyRequest().authenticated()
        );

        http.csrf(AbstractHttpConfigurer::disable);

        http.exceptionHandling(ex -> ex
                .authenticationEntryPoint(apiAuthenticationEntryPoint)
                .accessDeniedHandler(apiAccessDeniedHandler));

        http.logout((logout) -> logout
                .logoutUrl("/v1/sessions/logout")
                .logoutSuccessHandler((req, res, auth)
                        -> res.getWriter().write("The session is successfully logged out.")));

        return http.build();
    }

    @Bean
    public BCryptPasswordEncoder bCryptPasswordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public ApiAuthenticationProcessingFilter apiAuthenticationProcessingFilter() throws Exception {
        var filter = new ApiAuthenticationProcessingFilter(objectMapper);
        filter.setAuthenticationManager(authenticationManager());
        filter.setAuthenticationSuccessHandler(apiAuthenticationSuccessHandler);
        filter.setAuthenticationFailureHandler(apiAuthenticationFailureHandler);
        filter.setSecurityContextRepository(
                new DelegatingSecurityContextRepository(
                        new RequestAttributeSecurityContextRepository(),
                        new HttpSessionSecurityContextRepository()
                ));

        return filter;
    }

    @Bean
    public AuthenticationManager authenticationManager() throws Exception {
        return authenticationConfiguration.getAuthenticationManager();
    }

    @Bean
    public UrlBasedCorsConfigurationSource corsConfigurationSource() {
        var config = new CorsConfiguration();
        config.setAllowedOrigins(Arrays.asList(appProps.getCors().getOrigins()));
        config.setAllowCredentials(true);
        config.setAllowedMethods(Arrays.asList(appProps.getCors().getMethods()));
        config.setAllowedHeaders(List.of("Content-Type"));
        config.setExposedHeaders(List.of("Set-Cookie"));
        config.setMaxAge(appProps.getCors().getMaxAge());

        var source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);

        return source;
    }
}
