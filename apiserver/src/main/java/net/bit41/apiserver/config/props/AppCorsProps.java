package net.bit41.apiserver.config.props;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AppCorsProps {
    private String[] origins;
    private String[] methods;
    private long maxAge;
}
