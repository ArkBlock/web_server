package net.bit41.apiserver.task;

import com.github.dockerjava.api.model.DeviceRequest;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import net.bit41.apiserver.manager.FileManager;
import net.bit41.blockdata.modelcode.ModelCode;
import org.testcontainers.containers.BindMode;
import org.testcontainers.containers.Container;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.containers.output.Slf4jLogConsumer;
import org.testcontainers.utility.DockerImageName;
import org.testcontainers.utility.MountableFile;

import java.io.FileWriter;
import java.nio.file.Path;
import java.util.Collections;
import java.util.Map;
import java.util.UUID;

@Getter
@Slf4j
public class CodeRunner {
    public static final DockerImageName DOCKER_IMAGE_AI_TRAIN =
            DockerImageName.parse("gitlab-registry.bit41.net/bit41/apiserver/ai-train:0.4.0");

    private final UUID runId;
    private final ModelCode code;
    private final Map<Integer, Path> datasetPaths;

    private final Path codePath;
    private final Path sockPath;
    private GenericContainer<?> container;

    @Getter(AccessLevel.NONE)
    private final FileManager fileManager;

    public CodeRunner(FileManager fileManager, ModelCode code, Map<Integer, Path> datasetPaths) {
        this.fileManager = fileManager;

        this.runId = UUID.randomUUID();
        this.code = code;
        this.datasetPaths = datasetPaths;

        this.codePath = fileManager.getTmpCodePath(runId);
        this.sockPath = fileManager.getTmpCodeSockPath(runId);
    }

    public void init() {
        try (var writer = new FileWriter(codePath.toFile())) {
            writer.write(code.getCode());
        } catch (Exception ex) {
            log.error("Failed to create the python code file.", ex);
        }
    }

    public void exit() {
        if (container != null) {
            container.close();
        }
    }

    public Container.ExecResult run() throws Exception {
        try {
            container = new GenericContainer<>(DOCKER_IMAGE_AI_TRAIN);

            // GPU runtime if available.
            try (var info = container.getDockerClient().infoCmd()) {
                var runtimes = info.exec().getRuntimes();
                if (runtimes != null && runtimes.containsKey("nvidia")) {
                    log.debug("Docker nvidia runtime is detected. Using the nvidia runtime.");

                    container.withCreateContainerCmdModifier(cmd -> cmd
                            .getHostConfig()
                            .withDeviceRequests(
                                    Collections.singletonList(
                                            new DeviceRequest()
                                                    .withCapabilities(Collections.singletonList(Collections.singletonList("gpu")))
                                                    .withCount(-1)
                                    )
                            ));
                }
            }

            container
                    // To prevent the container stop.
                    .withCommand("sleep 1800") // Max 30 mins
                    // Python codes
                    .withCopyFileToContainer(
                            MountableFile.forHostPath(codePath),
                            "/app/train.py"
                    )
                    .withCopyFileToContainer(
                            MountableFile.forHostPath(fileManager.getTmpPythonModulePath()),
                            "/app/modules/"
                    )
                    // UNIX socket for internal communication
                    .withFileSystemBind(
                            sockPath.toString(),
                            "/var/run/bit41.sock",
                            BindMode.READ_WRITE
                    );

            // Datasets
            for (var dataset : datasetPaths.entrySet()) {
                container.withFileSystemBind(
                        dataset.getValue().toString(),
                        String.format("/app/datasets/%d/", dataset.getKey()),
                        BindMode.READ_ONLY
                );
            }

            container.start();

            // Logger streaming
            var logConsumer = new Slf4jLogConsumer(log)
                    .withSeparateOutputStreams();
            container.followOutput(logConsumer);

            var result = container.execInContainer("python", "/app/train.py");

            log.debug("The container({}) is ended.", runId);
            log.debug("- Exit Code: {}", result.getExitCode());
            log.debug("- STDOUT: {}", result.getStdout());
            log.debug("- STDERR: {}", result.getStderr());

            if (result.getExitCode() != 0 && result.getExitCode() != 137) {
                throw new RuntimeException(String.format("The train is not finished successfully!\n\nExit Code: %d\nError log: %s", result.getExitCode(), result.getStderr()));
            }

            return result;
        } catch (Exception ex) {
            log.error("Failed to run the container: {}", ex.getMessage());
            throw ex;
        } finally {
            if (container != null) {
                container.close();
            }
        }
    }
}
