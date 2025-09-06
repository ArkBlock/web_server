package net.bit41.apiserver.controller.v1;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.headers.Header;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.bit41.apiserver.dto.v1.user.CreateUserRequest;
import net.bit41.apiserver.dto.v1.user.PublicUserResponse;
import net.bit41.apiserver.dto.v1.user.UserResponse;
import net.bit41.apiserver.entity.UserEntity;
import net.bit41.apiserver.exception.ApiUserEmailUsedException;
import net.bit41.apiserver.exception.ApiUserNotFoundException;
import net.bit41.apiserver.exception.ApiUserUsernameUsedException;
import net.bit41.apiserver.repository.UserRepository;
import net.bit41.apiserver.security.user.ApiUserDetails;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.UUID;

@RestController
@RequestMapping("/v1/users")
@Tag(name = "users", description = "사용자 관련 API입니다.")
@Slf4j
@RequiredArgsConstructor
public class UserController {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @GetMapping(
            path = "/{id}",
            produces = "application/json"
    )
    @Operation(
            summary = "사용자를 아이디로 조회합니다.",
            description = "사용자를 아이디로 조회합니다.",
            tags = {"users"}
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "성공적인 응답입니다.", content = @Content(schema = @Schema(implementation = PublicUserResponse.class))),
            @ApiResponse(responseCode = "404", description = "사용자를 찾을 수 없습니다.", content = @Content)
    })
    public ResponseEntity<PublicUserResponse> getUser(@PathVariable UUID id) {
        var user = userRepository.findById(id)
                .orElseThrow(() -> new ApiUserNotFoundException(id));

        return ResponseEntity.ok(PublicUserResponse.fromEntity(user));
    }

    @PostMapping(
            path = "",
            produces = "application/json"
    )
    @Operation(
            summary = "사용자를 생성합니다.",
            description = "사용자를 생성합니다. 가입할 때 사용합니다.",
            tags = {"users"}
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "201",
                    description = "성공적인 응답입니다.",
                    headers = @Header(name = "Location", description = "새 사용자 정보를 구할 수 있는 주소입니다.", schema = @Schema(implementation = URI.class))
            ),
            @ApiResponse(responseCode = "400", description = "이미 사용된 이메일입니다. 또는 이미 사용된 사용자 이름입니다.", content = @Content)
    })
    public ResponseEntity<Void> createUser(
            @RequestBody @Valid CreateUserRequest body,
            HttpServletRequest request
    ) throws URISyntaxException {
        var userEmail = userRepository.findByEmail(body.email());
        if (userEmail.isPresent()) {
            throw new ApiUserEmailUsedException(body.email());
        }

        var userUsername = userRepository.findByUsername(body.username());
        if (userUsername.isPresent()) {
            throw new ApiUserUsernameUsedException(body.username());
        }

        var user = UserEntity.builder()
                .email(body.email().toLowerCase())
                .password(passwordEncoder.encode(body.password()))
                .username(body.username())
                .build();
        userRepository.save(user);

        var userUri = new URI(String.format("%s/%s", request.getRequestURI(), user.getId()));
        return ResponseEntity.created(userUri).build();
    }

    @GetMapping(
            path = "/me",
            produces = "application/json"
    )
    @Operation(
            summary = "현재 로그인된 사용자를 조회합니다.",
            description = "현재 로그인된 사용자를 조회합니다.",
            tags = {"users"},
            security = {@SecurityRequirement(name = "securityCookie")}
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "성공적인 응답입니다.", content = @Content(schema = @Schema(implementation = UserResponse.class))),
            @ApiResponse(responseCode = "401", description = "로그인이 필요합니다.", content = @Content)
    })
    public UserResponse getUserMe(@AuthenticationPrincipal ApiUserDetails user) {
        return UserResponse.fromEntity(user.getUser());
    }
}
