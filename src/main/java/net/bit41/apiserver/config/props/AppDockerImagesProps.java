package net.bit41.apiserver.config.props;

import lombok.Getter;
import lombok.Setter;
import org.testcontainers.utility.DockerImageName;

@Getter
@Setter
public class AppDockerImagesProps {

    private String aiTrain;

    public DockerImageName getAiTrainImage() {
        return DockerImageName.parse(aiTrain);
    }
}
