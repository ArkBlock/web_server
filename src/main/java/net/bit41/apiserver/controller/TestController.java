package net.bit41.apiserver.controller;

import net.bit41.apiserver.dto.TestRunRequest;
import net.bit41.apiserver.dto.TestRunResponse;
import net.bit41.apiserver.manager.FileManager;
import net.bit41.codemaker.CodeManager;
import net.bit41.codemaker.ModelCode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.*;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.utility.DockerImageName;
import org.testcontainers.utility.MountableFile;

import java.io.FileWriter;
import java.util.UUID;

@RestController
@RequestMapping("/test")
public class TestController {

    public static final DockerImageName DOCKER_IMAGE_TENSORFLOW = DockerImageName.parse("tensorflow/tensorflow:2.19.0");

    private final Logger logger = LoggerFactory.getLogger(getClass());

    private final CodeManager codeManager;
    private final FileManager fileManager;

    public TestController(CodeManager codeManager, FileManager fileManager) {
        this.codeManager = codeManager;
        this.fileManager = fileManager;
    }

    @GetMapping("/hello")
    public String hello() {
        logger.info("!!!!!!!!!!!!!!!!!!!!! Hello World !!!!!!!!!!!!!!!!!!");

        return "Hello, World!";
    }

    @PostMapping("/code")
    public ModelCode code(@RequestBody TestRunRequest body) {
        return codeManager.createCodeData(body.data(), body.lang());
    }

    @PostMapping("/run")
    public TestRunResponse run(@RequestBody TestRunRequest body) {
        var runId = UUID.randomUUID();
        var codePath = fileManager.getTmpCodePath(runId);

        var code = codeManager.createCodeData(body.data(), body.lang());

        try (var writer = new FileWriter(codePath.toFile())) {
            writer.write(code.getCode());
        } catch (Exception ex) {
            logger.error("Failed to create the python code file.", ex);
        }

        try (var container = new GenericContainer<>(DOCKER_IMAGE_TENSORFLOW)) {
            container
                    .withCommand("sleep 1800") // Max 30 mins
                    .withCopyFileToContainer(
                            MountableFile.forHostPath(codePath),
                            "/app/run.py"
                    )
                    .start();

            var result = container.execInContainer("python", "/app/run.py");

            logger.info("EXIT: {}", result.getExitCode());
            logger.info("OUT: {}", result.getStdout());
            logger.info("ERR: {}", result.getStderr());

            return new TestRunResponse(result.getExitCode(), result.getStdout(), result.getStderr());
        } catch (Exception ex) {
            logger.error("Failed to run the container.", ex);
            return null;
        }
    }
}
