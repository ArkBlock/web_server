package net.bit41.apiserver.manager;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import net.bit41.codemaker.ModelCode;
import org.testcontainers.containers.Container;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.utility.DockerImageName;
import org.testcontainers.utility.MountableFile;

import java.io.FileWriter;
import java.nio.file.Path;
import java.util.UUID;

@Getter
@Slf4j
public class CodeRunner {
    public static final DockerImageName DOCKER_IMAGE_TENSORFLOW = DockerImageName.parse("tensorflow/tensorflow:2.19.0");

    private final UUID runId;
    private final ModelCode code;
    private final Path codePath;

    @Getter(AccessLevel.NONE)
    private final FileManager fileManager;

    public CodeRunner(FileManager fileManager, ModelCode code) {
        this.fileManager = fileManager;

        this.runId = UUID.randomUUID();
        this.code = code;
        this.codePath = fileManager.getTmpCodePath(runId);
    }

    public void init() {
        try (var writer = new FileWriter(codePath.toFile())) {
            writer.write(code.getCode());
        } catch (Exception ex) {
            log.error("Failed to create the python code file.", ex);
        }
    }

    public Container.ExecResult run() {
        try (var container = new GenericContainer<>(DOCKER_IMAGE_TENSORFLOW)) {
            container
                    .withCommand("sleep 1800") // Max 30 mins
                    .withCopyFileToContainer(
                            MountableFile.forHostPath(codePath),
                            "/app/run.py"
                    )
                    .start();

            var result = container.execInContainer("python", "/app/run.py");

            log.debug("EXIT: {}", result.getExitCode());
            log.debug("OUT: {}", result.getStdout());
            log.debug("ERR: {}", result.getStderr());

            return result;
        } catch (Exception ex) {
            log.error("Failed to run the container: {}", ex.getMessage());
            return null;
        }
    }
}
