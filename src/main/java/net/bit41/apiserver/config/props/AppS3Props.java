package net.bit41.apiserver.config.props;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.NestedConfigurationProperty;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.regions.Region;

import java.net.URI;

@Getter
@Setter
public class AppS3Props {
    private URI endpoint;
    private boolean forcePathStyle;
    private String region;

    private String key;
    private String secret;

    @NestedConfigurationProperty
    private AppS3BucketsProps buckets;

    public Region getAwsRegion() {
        return Region.of(region);
    }

    public StaticCredentialsProvider getAwsCredentials() {
        if (key == null || secret == null) {
            return null;
        }

        return StaticCredentialsProvider.create(
                AwsBasicCredentials.create(key, secret)
        );
    }
}
