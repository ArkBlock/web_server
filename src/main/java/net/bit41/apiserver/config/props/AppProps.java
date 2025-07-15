package net.bit41.apiserver.config.props;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "app")
@Getter
@Setter
public class AppProps {
    private boolean debug;

    private AppCorsProps cors;

    private AppS3Props s3;
}
