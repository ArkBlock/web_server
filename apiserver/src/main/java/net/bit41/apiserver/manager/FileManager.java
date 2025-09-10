package net.bit41.apiserver.manager;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.bit41.apiserver.config.props.AppProps;
import org.springframework.core.io.ResourceLoader;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

@Service
@RequiredArgsConstructor
@Slf4j
public class FileManager {
    public static final Path APP_RUN_DIR = Path.of(System.getProperty("user.dir"), "run");
    public static final Path APP_RUN_TMP_DIR = APP_RUN_DIR.resolve("tmp");
    public static final Path APP_TMP_DIR = Path.of("/tmp", "arkblock-apiserver");

    public static final List<String> ASSETS_MODULES = List.of(
            "api_sender.py",
            "callback.py",
            "optimizer_api_sender.py",
            "train_api_sender.py",
            "util.py"
    );

    private final AppProps appProps;
    private final ResourceLoader resourceLoader;
    private final S3Client s3Client;

    public Path getTmpCodePath(UUID runId) {
        return APP_RUN_TMP_DIR.resolve("code")
                .resolve(runId + ".py");
    }

    public Path getTmpCodeSockPath(UUID runId) {
        // If the socket path is too long, the error will be occurred so...
        return APP_TMP_DIR.resolve(runId + ".sock");
    }

    public Path getTmpPythonModulePath() {
        return APP_RUN_TMP_DIR.resolve("code")
                .resolve("python_modules");
    }

    public Path getTmpSharedPath(UUID runId) {
        return APP_RUN_TMP_DIR.resolve("shared")
                .resolve(runId.toString());
    }

    public Path getTmpDatasetPath(UUID datasetId) {
        return APP_RUN_TMP_DIR.resolve("dataset")
                .resolve(datasetId.toString());
    }

    public String getS3DatasetKey(UUID id) {
        return String.format("%s.zip", id);
    }

    public String getInitialDatabaseModels() throws IOException {
        return resourceLoader.getResource("classpath:assets/database/models.json")
                .getContentAsString(StandardCharsets.UTF_8);
    }

    @PostConstruct
    public void init() {
        APP_RUN_TMP_DIR.resolve("dataset").toFile().mkdirs();
        getTmpPythonModulePath().toFile().mkdirs();
        for (var name : ASSETS_MODULES) {
            saveResource(String.format("assets/modules/%s", name), getTmpPythonModulePath().resolve(name));
        }

        APP_TMP_DIR.toFile().mkdirs();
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
            for (var file : Objects.requireNonNullElse(APP_RUN_TMP_DIR.toFile().listFiles(), new File[]{})) {
                file.delete();
            }

            log.info("The tmp files are removed.");
        } catch (Exception ex) {
            log.warn("The tmp files cannot be deleted.");
        }
    }

    private void saveResource(String path, Path targetPath) {
        targetPath.toFile().delete();

        try {
            var resource = resourceLoader.getResource("classpath:" + path);
            Files.copy(resource.getInputStream(), targetPath);
        } catch (IOException ex) {
            log.error("Cannot save the resource file({}) to {}.", path, targetPath);
        }
    }

    public Path loadDataset(UUID id) {
        var path = getTmpDatasetPath(id);
        path.toFile().mkdirs();

        // Check if it is already cached.
        if (path.resolve(".complete_" + id).toFile().exists()) {
            log.debug("The custom dataset with the ID {} is already cached. Skipping the download.", id);
            return path;
        }

        var getObjectRequest = GetObjectRequest.builder()
                .bucket(appProps.getS3().getBuckets().getDataset())
                .key(getS3DatasetKey(id))
                .build();

        var s3File = s3Client.getObject(getObjectRequest);
        try (
                var zis = new ZipInputStream(s3File)
        ) {
            // Decompress
            byte[] buffer = new byte[1024];

            var zipEntry = zis.getNextEntry();
            while (zipEntry != null) {
                File newFile = newFile(getTmpDatasetPath(id).toFile(), zipEntry);
                if (zipEntry.isDirectory()) {
                    if (!newFile.isDirectory() && !newFile.mkdirs()) {
                        throw new IOException("Failed to create directory " + newFile);
                    }
                } else {
                    // fix for Windows-created archives
                    File parent = newFile.getParentFile();
                    if (!parent.isDirectory() && !parent.mkdirs()) {
                        throw new IOException("Failed to create directory " + parent);
                    }

                    // write file content
                    FileOutputStream fos = new FileOutputStream(newFile);
                    int len;
                    while ((len = zis.read(buffer)) > 0) {
                        fos.write(buffer, 0, len);
                    }
                    fos.close();
                }
                zipEntry = zis.getNextEntry();
            }

            // Complete marker
            path.resolve(".complete_" + id)
                    .toFile()
                    .createNewFile();

            log.debug("The custom dataset with the ID {} is downloaded and cached.", id);
        } catch (Exception ex) {
            log.error("Cannot download the dataset:", ex);
            throw new RuntimeException("Cannot download the dataset.", ex);
        }

        return path;
    }

    private File newFile(File destinationDir, ZipEntry zipEntry) throws IOException {
        File destFile = new File(destinationDir, zipEntry.getName());

        String destDirPath = destinationDir.getCanonicalPath();
        String destFilePath = destFile.getCanonicalPath();

        if (!destFilePath.startsWith(destDirPath + File.separator)) {
            throw new IOException("The entry is outside of the target dir: " + zipEntry.getName());
        }

        return destFile;
    }
}
