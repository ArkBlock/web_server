package net.bit41.apiserver.config.props;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.NestedConfigurationProperty;

@Getter
@Setter
public class AppDockerProps {

    @NestedConfigurationProperty
    private AppDockerImagesProps images;
}
