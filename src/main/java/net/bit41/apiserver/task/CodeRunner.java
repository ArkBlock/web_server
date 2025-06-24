package net.bit41.apiserver.task;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import net.bit41.apiserver.manager.FileManager;
import net.bit41.modelcodegenerator.ModelCode;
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
                    import time
                    sender = ApiSender()
                    sender.send_progress(3, 5, [235, 235, 142, None, None], 235, [5032, 5001, 3204, None, None], [5, 4, 4, None, None], [0.129, 0.0333, 0.0201, None, None], [0.9607, 0.98, 0.993, None, None], [1.5187, 0.1008, 0.0385, None, None], [0.5319, 0.969, 0.9885, None, None])
                    time.sleep(1.23)
                    sender.send_end([1.0, 0.4], [0.4, 0.55], [0.5, 0.6], [0.3, 0.44])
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
                            "/app/train.py"
                    )
                    .withCopyFileToContainer(
                            MountableFile.forHostPath(fileManager.getTmpPythonModulePath()),
                            "/app/api_sender.py"
                    )
                    // UNIX socket for internal communication
                    .withFileSystemBind(
                            sockPath.toString(),
                            "/var/run/bit41.sock",
                            BindMode.READ_WRITE
                    )
                    .start();

            var result = container.execInContainer("python", "/app/train.py");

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
