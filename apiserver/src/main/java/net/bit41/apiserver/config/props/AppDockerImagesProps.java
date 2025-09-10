package net.bit41.apiserver.config.props;

import lombok.Getter;
import lombok.Setter;
import org.testcontainers.utility.DockerImageName;

@Getter
@Setter
public class AppDockerImagesProps {

    private String aiTrain;
    private String aiTrainTest;
    private String aiOptimize;

    public DockerImageName getAiTrainImage() {
        return DockerImageName.parse(aiTrain);
    }

    public DockerImageName getAiTrainTestImage() {
        return DockerImageName.parse(aiTrainTest);
    }

    public DockerImageName getAiOptimizeImage() {
        return DockerImageName.parse(aiOptimize);
    }
}
