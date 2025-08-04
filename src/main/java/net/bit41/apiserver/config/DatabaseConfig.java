package net.bit41.apiserver.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.bit41.apiserver.dto.database.ModelEntityDto;
import net.bit41.apiserver.entity.ModelEntity;
import net.bit41.apiserver.entity.UserEntity;
import net.bit41.apiserver.manager.FileManager;
import net.bit41.apiserver.repository.ModelRepository;
import net.bit41.apiserver.repository.UserRepository;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.io.IOException;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Arrays;
import java.util.UUID;

@Slf4j
@Configuration
@RequiredArgsConstructor
public class DatabaseConfig {

    private final Environment environment;
    private final PasswordEncoder passwordEncoder;
    private final UserRepository userRepository;
    private final ModelRepository modelRepository;
    private final ObjectMapper jsonMapper;
    private final FileManager fileManager;

    @PostConstruct
    public void initData() {
        try {
            initModelData();
        } catch (IOException ex) {
            log.error("Cannot initialize the models database.", ex);
            throw new RuntimeException(ex);
        }

        if (Arrays.stream(environment.getActiveProfiles()).toList().contains("dev")) {
            log.warn("The dev profile is enabled.");

            initDebugUserData();
        }
    }

    private void initModelData() throws IOException {
        var models = jsonMapper.readValue(fileManager.getInitialDatabaseModels(), ModelEntityDto[].class);

        for (var model : models) {
            var entity = ModelEntity.builder()
                    .id(model.id())
                    .name(model.name())
                    .description(model.description())
                    .data(jsonMapper.writeValueAsString(model.data()))
                    .createdAt(model.createdAt())
                    .build();
            modelRepository.save(entity);
        }

        log.info("Default models are created.");
    }

    private void initDebugUserData() {
        if (!userRepository.existsByEmail("a@a.a")) {
            var user = UserEntity.builder()
                    .email("a@a.a")
                    .password(passwordEncoder.encode("aaaaaaaa"))
                    .username("AaA")
                    .build();
            userRepository.save(user);

            log.info("The test user with the email \"{}\" is created.", user.getEmail());
        }
    }
}
