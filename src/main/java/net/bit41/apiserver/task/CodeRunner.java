package net.bit41.apiserver.task;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import net.bit41.apiserver.manager.FileManager;
import net.bit41.codemaker.ModelCode;
import org.testcontainers.containers.BindMode;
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
    private final Path sockPath;

    @Getter(AccessLevel.NONE)
    private final FileManager fileManager;

    public CodeRunner(FileManager fileManager, ModelCode code) {
        this.fileManager = fileManager;

        this.runId = UUID.randomUUID();
        this.code = code;

        this.codePath = fileManager.getTmpCodePath(runId);
        this.sockPath = fileManager.getTmpCodeSockPath(runId);
    }

    public void init() {
        try (var writer = new FileWriter(codePath.toFile())) {
            writer.write(code.getCode());

            // Temp code for test!!
            writer.write("""
                    \nfrom api_sender import ApiSender
                    sender = ApiSender()
                    sender.send_end([1.0], [0.4], [0.5, 0.6], [0.3])
                    """);
        } catch (Exception ex) {
            log.error("Failed to create the python code file.", ex);
        }
    }

    public Container.ExecResult run() {
        try (var container = new GenericContainer<>(DOCKER_IMAGE_TENSORFLOW)) {
            container
                    // To prevent the container stop.
                    .withCommand("sleep 1800") // Max 30 mins
                    // Python codes
                    .withCopyFileToContainer(
                            MountableFile.forHostPath(codePath),
                            "/app/run.py"
                    )
                    .withCopyFileToContainer(
                            MountableFile.forClasspathResource("assets/api_sender.py"),
                            "/app/api_sender.py"
                    )
                    // UNIX socket for internal communication
                    .withFileSystemBind(
                            sockPath.toString(),
                            "/var/run/bit41.sock",
                            BindMode.READ_WRITE
                    )
                    .start();

            var result = container.execInContainer("python", "/app/run.py");

            log.debug("The container({}) is ended.", runId);
            log.debug("- Exit Code: {}", result.getExitCode());
            log.debug("- STDOUT: {}", result.getStdout());
            log.debug("- STDERR: {}", result.getStderr());

            return result;
        } catch (Exception ex) {
            log.error("Failed to run the container: {}", ex.getMessage());
            return null;
        }
    }
}
