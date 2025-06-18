package net.bit41.apiserver.config.props;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "app")
public class AppProps {
    private AppCorsProps cors;

    public AppCorsProps getCors() {
        return cors;
    }

    public void setCors(AppCorsProps cors) {
        this.cors = cors;
    }
}
