package net.bit41.apiserver.manager;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import lombok.extern.slf4j.Slf4j;
import net.bit41.apiserver.config.props.AppProps;
import org.springframework.stereotype.Component;

import java.io.File;
import java.nio.file.Path;
import java.util.Objects;
import java.util.UUID;

@Component
@Slf4j
public class FileManager {
    public static final Path APP_RUN_DIR = Path.of(System.getProperty("user.dir"), "run");
    public static final Path APP_RUN_TMP_DIR = APP_RUN_DIR.resolve("tmp");

    private final AppProps appProps;

    public FileManager(AppProps appProps) {
        this.appProps = appProps;
    }

    public Path getTmpCodePath(UUID runId) {
        return APP_RUN_TMP_DIR.resolve(runId + ".py");
    }

    @PostConstruct
    public void init() {
        APP_RUN_TMP_DIR.toFile().mkdirs();
    }

    @PreDestroy
    public void close() {
        if (appProps.isDebug()) {
            log.info("The debug mode is enabled. Automatic cleaning files is ignored.");
        } else {
            cleanFiles();
        }
    }

    public void cleanFiles() {
        try {
            for (var file : Objects.requireNonNullElse(APP_RUN_TMP_DIR.toFile().listFiles(), new File[] {})) {
                file.delete();
            }

            log.info("The tmp files are removed.");
        } catch (Exception ex) {
            log.warn("The tmp files cannot be deleted.");
        }
    }
}
