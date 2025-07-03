package net.bit41.apiserver.controller.v1;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.bit41.apiserver.auth.ApiUserDetails;
import net.bit41.apiserver.dto.v1.user.CreateUserRequest;
import net.bit41.apiserver.dto.v1.user.PublicUserResponse;
import net.bit41.apiserver.dto.v1.user.UserResponse;
import net.bit41.apiserver.entity.UserEntity;
import net.bit41.apiserver.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.UUID;

@RestController
@RequestMapping("/v1/users")
@Tag(name = "users", description = "사용자 및 인증 관련 API입니다.")
@Slf4j
@RequiredArgsConstructor
public class UserController {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @GetMapping("/{id}")
    @Operation(
            summary = "사용자를 아이디로 조회합니다.",
            description = "사용자를 아이디로 조회합니다.",
            tags = {"users"}
    )
    public ResponseEntity<PublicUserResponse> getUser(@PathVariable UUID id) {
        var user = userRepository.findById(id);
        if (user.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }

        return ResponseEntity.ok(PublicUserResponse.fromEntity(user.get()));
    }

    @PostMapping("")
    @Operation(
            summary = "사용자를 생성합니다.",
            description = "사용자를 생성합니다. 가입할 때 사용합니다.",
            tags = {"users"}
    )
    public ResponseEntity<String> createUser(@RequestBody CreateUserRequest body, HttpServletRequest request) throws URISyntaxException {
        var userEmail = userRepository.findByEmail(body.email());
        if (userEmail.isPresent()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(String.format("The user with email \"%s\" is already created.", body.email()));
        }

        var userUsername = userRepository.findByUsername(body.username());
        if (userUsername.isPresent()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(String.format("The user with username \"%s\" is already created.", body.username()));
        }

        var user = UserEntity.builder()
                .email(body.email())
                .password(passwordEncoder.encode(body.password()))
                .username(body.username())
                .build();
        userRepository.save(user);

        var userUri = new URI(String.format("%s/%s", request.getRequestURI(), user.getId()));
        return ResponseEntity.created(userUri).build();
    }

    @GetMapping("/me")
    @Operation(
            summary = "현재 로그인된 사용자를 조회합니다.",
            description = "현재 로그인된 사용자를 조회합니다.",
            tags = {"users"},
            security = { @SecurityRequirement(name = "securityCookie") }
    )
    public UserResponse getUserMe(@AuthenticationPrincipal ApiUserDetails user) {
        return UserResponse.fromEntity(user.getUser());
    }
}
