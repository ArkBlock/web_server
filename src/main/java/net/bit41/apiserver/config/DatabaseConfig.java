package net.bit41.apiserver.config;

import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.bit41.apiserver.entity.ModelEntity;
import net.bit41.apiserver.entity.UserEntity;
import net.bit41.apiserver.repository.ModelRepository;
import net.bit41.apiserver.repository.UserRepository;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;
import org.springframework.security.crypto.password.PasswordEncoder;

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

    @PostConstruct
    public void initData() {
        initModelData();

        if (Arrays.stream(environment.getActiveProfiles()).toList().contains("dev")) {
            log.warn("The dev profile is enabled.");

            initDebugUserData();
        }
    }

    private void initModelData() {
        var model = ModelEntity.builder()
                .id(UUID.fromString("707d8647-7613-46f3-b93c-869244de94e0"))
                .name("MNIST 예시")
                .description("MNIST 예시 모델입니다.")
                .data("""
                        {"inputs":[{"id":1,"type":"mnist","options":{},"next_ids":[2]}],"layers":[{"id":2,"type":"dense","options":{"units":100,"activation":"relu"},"next_ids":[3]},{"id":3,"type":"dense","options":{"units":10,"activation":"softmax"},"next_ids":[]}],"metadata":{"name":"MNIST 예시","description":"MNIST 예시 모델입니다.","block_pos":[{"id":1,"pos":[406,146]},{"id":2,"pos":[406,235]},{"id":3,"pos":[406,419]}]}}
                        """.trim())
                .createdAt(OffsetDateTime.of(2025, 7, 17, 10, 33, 0, 0, ZoneOffset.ofHours(9)))
                .build();
        modelRepository.save(model);

        log.info("Default models is created.");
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
